package app.nekoshelf.launcher.domain

import kotlin.math.roundToInt

/** The small label on a cover on the shelf. */
sealed interface CoverBadge {
    data class Percent(val n: Int) : CoverBadge
    data class Chapter(val read: Int, val total: Int) : CoverBadge
    data class Volume(val n: Int, val of: Int) : CoverBadge
    data class NewChapters(val n: Int) : CoverBadge
    data object NewBook : CoverBadge
    data object Done : CoverBadge
    data object CaughtUp : CoverBadge
}

private fun Book.isDone(): Boolean = status == "complete" || (percent ?: 0.0) >= 1.0

/**
 * Which volume of [group] its cover shows (index into [SeriesGroup.items]): the in-progress one
 * opened last, else the first one not finished, else the last.
 */
fun seriesFront(group: SeriesGroup): Int {
    val books = group.items.map { it.book }
    val reading = books.indices.filter { ShelfBuilder.isInProgress(books[it]) }
    if (reading.isNotEmpty()) return reading.maxBy { books[it].lastOpened ?: 0L }
    val unfinished = books.indexOfFirst { !it.isDone() }
    return if (unfinished >= 0) unfinished else books.lastIndex
}

/**
 * A book: «прочитано», its percent while in progress, «новое» if never opened, else nothing.
 * Manga: new chapters first, then caught up, then the chapter reached once read at all.
 * A series: the volume on its cover out of all.
 */
fun coverBadge(item: ShelfItem): CoverBadge? = when (item) {
    is BookItem -> {
        val b = item.book
        when {
            b.isDone() -> CoverBadge.Done
            ShelfBuilder.isInProgress(b) -> CoverBadge.Percent(((b.percent ?: 0.0) * 100).roundToInt().coerceIn(0, 99))
            b.lastOpened == null && b.percent == null && b.status == null -> CoverBadge.NewBook
            else -> null
        }
    }
    is MangaItem -> {
        val m = item.manga
        when {
            m.chaptersNew > 0 -> CoverBadge.NewChapters(m.chaptersNew)
            m.chaptersTotal > 0 && m.chaptersRead >= m.chaptersTotal -> CoverBadge.CaughtUp
            m.lastReadAt > 0 -> CoverBadge.Chapter(m.chaptersRead, m.chaptersTotal)
            else -> null
        }
    }
    is SeriesGroup -> if (item.items.isEmpty()) null else CoverBadge.Volume(seriesFront(item) + 1, item.items.size)
}
