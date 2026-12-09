package app.nekoshelf.launcher.data

import android.content.Context
import android.os.Environment
import android.os.SystemClock
import android.util.Log
import app.nekoshelf.launcher.data.books.BookCovers
import app.nekoshelf.launcher.data.books.BookMetas
import app.nekoshelf.launcher.data.books.BookScanner
import app.nekoshelf.launcher.data.koreader.BookState
import app.nekoshelf.launcher.data.koreader.History
import app.nekoshelf.launcher.data.koreader.KoreaderPaths
import app.nekoshelf.launcher.data.koreader.KoreaderStats
import app.nekoshelf.launcher.data.koreader.Sidecar
import app.nekoshelf.launcher.data.manga.MangaBridge
import app.nekoshelf.launcher.data.manga.MangaCovers
import app.nekoshelf.launcher.domain.Book
import app.nekoshelf.launcher.domain.DayStat
import app.nekoshelf.launcher.domain.Manga
import app.nekoshelf.launcher.domain.ReadSpeed
import app.nekoshelf.launcher.domain.ShelfBuilder
import app.nekoshelf.launcher.domain.secondsLeft
import app.nekoshelf.launcher.domain.StatsCalc
import app.nekoshelf.launcher.domain.StatsSummary
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

/** Everything the home screen shows, loaded in one pass (books phase, then «Манга»). */
data class HomeData(
    val books: List<Book>,
    val manga: List<Manga>,
    val mangaAvailable: Boolean,
    /** «Манга» is installed; with ![mangaAvailable] that means the BRIDGE permission is missing. */
    val mangaInstalled: Boolean = mangaAvailable,
    /** null when KOReader has no statistics database. */
    val bookStats: StatsSummary?,
    /** null when «Манга» is not available. */
    val mangaStats: StatsSummary?,
    /** Monday..Sunday minutes, books + manga. */
    val week: List<Pair<LocalDate, Int>>,
    val today: LocalDate,
    val nowBook: Book?,
    val bookCovers: Map<File, File>,
    val mangaCovers: Map<Long, File>,
    /** Wall-clock ms the shelf rules are evaluated at. */
    val nowMs: Long,
    val loaded: Boolean,
    /**
     * The «Манга» fields hold a bridge read. False in the books phase of the first load: the
     * manga parts of the screen stay blank (no premature «не установлена»).
     */
    val mangaLoaded: Boolean = loaded,
    /** Per-day reading for the year heatmaps. */
    val bookDays: List<DayStat> = emptyList(),
    val mangaDays: List<DayStat> = emptyList(),
    /** Some «Манга» days come from the history import (seconds known, no pages). */
    val mangaBackfilled: Boolean = false,
    /**
     * «Манга» is available but its bridge did not answer and there is no earlier read to show:
     * the manga parts say so instead of looking like an empty library.
     */
    val mangaFailed: Boolean = false,
    /** Estimated time to finish [nowBook]; null without enough reading statistics. */
    val nowBookSecondsLeft: Long? = null,
    /** [nowBook]'s current page and page count from its sidecar; null when unknown. */
    val nowBookPages: Pair<Int, Int>? = null,
) {
    companion object {
        fun empty(): HomeData = HomeData(
            books = emptyList(), manga = emptyList(), mangaAvailable = false, bookStats = null,
            mangaStats = null, week = emptyList(), today = LocalDate.now(), nowBook = null,
            bookCovers = emptyMap(), mangaCovers = emptyMap(), nowMs = System.currentTimeMillis(), loaded = false,
            mangaLoaded = false,
        )
    }
}

/**
 * Reads KOReader's files, the book folder and the «Манга» bridge into a [HomeData]. Blocking:
 * call on Dispatchers.IO, once per refresh (the stats DB is copied when it changed). Each source
 * degrades to empty on its own: missing KOReader data never hides manga and vice versa.
 *
 * Loads are serialized process-wide: a cancelled refresh's load keeps running on IO while the
 * next one starts, and both would share the fixed stats-copy file in cacheDir (and the cover
 * cache files) — one could delete the other's copy mid-read and come back empty.
 */
class HomeLoader(
    context: Context,
    private val koreaderRoot: File = File(Environment.getExternalStorageDirectory(), "koreader"),
    /** KOReader per-book reading speeds; replaceable in tests. */
    private val readSpeeds: (db: File, cacheDir: File) -> Map<String, ReadSpeed> = KoreaderStats::speeds,
    /** KOReader stats reader; replaceable in tests. */
    private val readStats: (db: File, zone: ZoneId, cacheDir: File) -> List<DayStat> = KoreaderStats::daily,
) {
    private val appContext = context.applicationContext ?: context
    private val cacheDir = appContext.cacheDir
    val bridge = MangaBridge(appContext)
    private val bookCovers = BookCovers(File(cacheDir, "covers"), COVER_PX)
    private val bookMetas = BookMetas(File(cacheDir, "book_meta.json"))
    private val mangaCovers = MangaCovers(cacheDir) { bridge.cover(it) }
    /** Last KOReader stats read, keyed on the DB files' size + mtime (and the zone). Under [LOCK]. */
    private var statsMemo: Pair<List<Any>, List<DayStat>>? = null
    /** Last per-book speeds read, same key as [statsMemo]. Under [LOCK]. */
    private var speedsMemo: Pair<List<Any>, Map<String, ReadSpeed>>? = null

    /** The last manga phase, shown again in the next books phase until the new one lands. Under [LOCK]. */
    private var lastManga: MangaPart? = null

    /**
     * Loads everything, in two phases under one lock (loads never overlap). The books phase
     * (KOReader: books, stats, covers) is handed to [onBooks] as soon as it is read — with the
     * previous load's manga data, or none yet ([HomeData.mangaLoaded] false) on the first load —
     * so a slow «Манга» provider (seconds on its cold start) never holds the books back. Then the
     * manga phase is read from the bridge and handed to [onManga], and only then are the covers of
     * the remaining books extracted; the result with every cover is returned. [onBooks] runs on the
     * calling thread, inside the lock: keep it short.
     */
    fun load(onBooks: (HomeData) -> Unit = {}, onManga: (HomeData) -> Unit = {}): HomeData = synchronized(LOCK) {
        val t0 = SystemClock.elapsedRealtime()
        val books = readBooks()
        val t1 = SystemClock.elapsedRealtime()
        onBooks(merge(books, lastManga))
        // A bridge that didn't answer keeps the last good read rather than blanking the shelf.
        val manga = readManga(books.today).let { m ->
            if (m.failed) lastManga?.takeIf { it.available && !it.failed } ?: m else m
        }
        lastManga = manga
        val t2 = SystemClock.elapsedRealtime()
        // «Манга» is shown before the covers are extracted: a first start can take a while there.
        onManga(merge(books, manga))
        // Every book is a cover on the shelf: extract the ones not cached yet (slow only the first time).
        val all = books.copy(covers = allCovers(books))
        val t3 = SystemClock.elapsedRealtime()
        Log.i(TAG, "load: books=${books.books.size} manga=${manga.manga.size}${if (manga.failed) " (bridge failed)" else ""} koreader=${t1 - t0}ms manga=${t2 - t1}ms covers=${t3 - t2}ms")
        merge(all, manga)
    }

    /** What the KOReader side contributes. */
    internal data class BooksPart(
        val books: List<Book>,
        val bookDays: List<DayStat>,
        val hasStatsDb: Boolean,
        val nowBook: Book?,
        val covers: Map<File, File>,
        val today: LocalDate,
        val nowMs: Long,
        val nowBookSecondsLeft: Long? = null,
        val nowBookPages: Pair<Int, Int>? = null,
    )

    /** What the «Манга» bridge contributes. */
    internal data class MangaPart(
        val installed: Boolean,
        val available: Boolean,
        val manga: List<Manga>,
        val days: List<DayStat>,
        val stats: StatsSummary?,
        val backfilled: Boolean,
        val covers: Map<Long, File>,
        /** Available, but the library query failed. */
        val failed: Boolean = false,
    )

    private fun readBooks(): BooksPart {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val nowMs = System.currentTimeMillis()
        val homeDir = KoreaderPaths(koreaderRoot).homeDir()
        val opened = History.read(koreaderRoot).associate { it.file.absolutePath to it.time }
        val found = BookScanner.scan(homeDir).map { it to Sidecar.read(it.file) }
        // Until KOReader opens a book its sidecar has no title: read the one inside the file.
        val metas = bookMetas.resolve(found.filter { (_, state) -> state?.title.isNullOrBlank() }.map { it.first.file })
        val books = found.map { (bf, state) -> Book.from(bf, state, opened[bf.file.absolutePath], metas[bf.file]) }
        val bookDb = File(koreaderRoot, "settings/statistics.sqlite3")
        val bookDays = bookDays(bookDb, zone)
        val nowBook = ShelfBuilder.nowReadingBook(books)
        // Books phase: covers already cached, plus the ones read now (extracted at once); the rest
        // are extracted after the manga phase ([allCovers]), so a first start isn't held up.
        val covers = HashMap<File, File>()
        books.forEach { b -> bookCovers.cachedOnly(b.file)?.let { covers[b.file] = it } }
        (books.filter { ShelfBuilder.isInProgress(it) } + listOfNotNull(nowBook)).distinct().forEach { b ->
            if (b.file !in covers) bookCovers.cover(b.file)?.let { covers[b.file] = it }
        }
        // The now-reading book's sidecar, as read above: not again for its pages and time left.
        val nowState = nowBook?.let { b -> found.firstOrNull { it.first.file == b.file }?.second }
        return BooksPart(books, bookDays, bookDb.isFile, nowBook, covers, today, nowMs, nowBookSecondsLeft(nowBook, nowState, bookDb), nowBookPages(nowState))
    }

    /** [b]'s covers plus every other book's, extracting what isn't cached. */
    private fun allCovers(b: BooksPart): Map<File, File> {
        val out = HashMap(b.covers)
        b.books.forEach { book -> if (book.file !in out) bookCovers.cover(book.file)?.let { out[book.file] = it } }
        return out
    }

    private fun nowBookPages(state: BookState?): Pair<Int, Int>? {
        state ?: return null
        val pages = state.pages?.takeIf { it > 0 } ?: return null
        val percent = state.percent ?: return null
        return (pages * percent.coerceIn(0.0, 1.0)).roundToInt() to pages
    }

    private fun nowBookSecondsLeft(nowBook: Book?, state: BookState?, db: File): Long? {
        if (nowBook == null || nowBook.status == "complete") return null
        state ?: return null
        val speeds = bookSpeeds(db)
        return secondsLeft(state.pages, state.percent, state.md5?.let { speeds[it] }, speeds.values)
    }

    private fun readManga(today: LocalDate): MangaPart {
        // available() first: without «Манга» every bridge call would cost a 300 ms retry.
        val installed = bridge.installed()
        val available = installed && bridge.available()
        if (!available) return MangaPart(installed, false, emptyList(), emptyList(), null, false, emptyMap())
        val manga = bridge.libraryOrNull()
            ?: return MangaPart(installed, true, emptyList(), emptyList(), null, false, emptyMap(), failed = true)
        val days = bridge.daily()
        val backfilled = bridge.hasBackfilledDays()
        val (pages, seconds) = bridge.totals()
        val s = StatsCalc.summary(days, today)
        val stats = if (pages > 0 || seconds > 0) s.copy(pagesTotal = pages, secondsTotal = seconds) else s
        val covers = HashMap<Long, File>()
        manga.forEach { m ->
            mangaCovers.cover(m.id, m.coverVersion)?.let { covers[m.id] = it }
        }
        return MangaPart(installed, true, manga, days, stats, backfilled, covers)
    }

    /** The home data for [b] plus [m]; a null [m] means the manga phase hasn't been read yet. */
    internal fun merge(b: BooksPart, m: MangaPart?): HomeData = HomeData(
        books = b.books,
        manga = m?.manga.orEmpty(),
        mangaAvailable = m?.available ?: false,
        mangaInstalled = m?.installed ?: false,
        bookStats = if (b.hasStatsDb) StatsCalc.summary(b.bookDays, b.today) else null,
        mangaStats = m?.stats,
        week = StatsCalc.week(b.bookDays, m?.days.orEmpty(), b.today),
        today = b.today,
        nowBook = b.nowBook,
        bookCovers = b.covers,
        mangaCovers = m?.covers.orEmpty(),
        nowMs = b.nowMs,
        loaded = true,
        mangaLoaded = m != null,
        bookDays = b.bookDays,
        mangaDays = m?.days.orEmpty(),
        mangaBackfilled = m?.backfilled ?: false,
        mangaFailed = m?.failed ?: false,
        nowBookSecondsLeft = b.nowBookSecondsLeft,
        nowBookPages = b.nowBookPages,
    )

    /**
     * KOReader's daily stats, re-read (DB copied and queried) only when statistics.sqlite3 or its
     * -wal changed since the last load: most returns to home follow no reading at all.
     */
    private fun bookDays(db: File, zone: ZoneId): List<DayStat> {
        val key = statsKey(db, zone)
        statsMemo?.let { (k, days) -> if (k == key) return days }
        // An empty read of an existing DB may be a transient failure: don't keep it.
        return readStats(db, zone, cacheDir).also { if (it.isNotEmpty() || !db.isFile) statsMemo = key to it }
    }

    private fun statsKey(db: File, zone: ZoneId?): List<Any> =
        listOfNotNull<Any>(zone) + listOf("", "-wal").flatMap { File(db.path + it).let { f -> listOf(f.length(), f.lastModified()) } }

    /** Per-book speeds, re-read only when the stats DB changed (like [bookDays]). */
    private fun bookSpeeds(db: File): Map<String, ReadSpeed> {
        val key = statsKey(db, null)
        speedsMemo?.let { (k, v) -> if (k == key) return v }
        return readSpeeds(db, cacheDir).also { if (it.isNotEmpty() || !db.isFile) speedsMemo = key to it }
    }

    companion object {
        private const val TAG = "HomeLoader"
        private val LOCK = Any()
        /** Cover extraction height in px: about the «Сейчас читаю» cover at density 2; shelf covers are smaller. */
        const val COVER_PX = 240
    }
}
