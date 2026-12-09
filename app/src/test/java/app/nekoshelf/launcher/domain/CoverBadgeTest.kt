package app.nekoshelf.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class CoverBadgeTest {
    private fun book(
        n: Int,
        percent: Double? = null,
        status: String? = null,
        lastOpened: Long? = null,
    ) = Book(File("/s/$n.epub"), "Vol $n", null, "S", n.toDouble(), percent, status, lastOpened, 0)

    private fun group(vararg books: Book) = SeriesGroup("S", books.map { BookItem(it, ShelfBuilder.isInProgress(it)) })

    private fun manga(read: Int, total: Int, lastReadAt: Long = 1, new: Int = 0) =
        Manga(1, "M", lastReadAt, total, read, null, 0, 0, new)

    @Test fun seriesFrontIsLatestOpenedInProgress() {
        val g = group(
            book(1, status = "complete", lastOpened = 50),
            book(2, percent = 0.3, lastOpened = 100),
            book(3),
            book(4, percent = 0.6, lastOpened = 200),
            book(5),
        )
        assertEquals(3, seriesFront(g))
    }

    @Test fun seriesFrontIsFirstUnfinished() {
        val g = group(book(1, status = "complete"), book(2, percent = 1.0), book(3), book(4))
        assertEquals(2, seriesFront(g))
    }

    @Test fun seriesFrontNoneStartedIsFirst() {
        val g = group(book(1), book(2), book(3))
        assertEquals(0, seriesFront(g))
        assertEquals(CoverBadge.Volume(1, 3), coverBadge(g))
    }

    @Test fun seriesFrontAllDoneIsLast() {
        val g = group(book(1, status = "complete"), book(2, status = "complete"), book(3, status = "complete"))
        assertEquals(2, seriesFront(g))
    }

    @Test fun seriesBadge() {
        val vols = List(26) { i -> if (i < 5) book(i + 1, status = "complete") else book(i + 1) }
        assertEquals(CoverBadge.Volume(6, 26), coverBadge(group(*vols.toTypedArray())))
    }

    @Test fun bookBadges() {
        assertEquals(CoverBadge.Done, coverBadge(BookItem(book(1, status = "complete", lastOpened = 5), false)))
        assertEquals(CoverBadge.Done, coverBadge(BookItem(book(1, percent = 1.0, lastOpened = 5), false)))
        assertEquals(CoverBadge.Percent(47), coverBadge(BookItem(book(1, percent = 0.47, lastOpened = 5), true)))
        assertEquals(CoverBadge.NewBook, coverBadge(BookItem(book(1), false)))
        assertNull(coverBadge(BookItem(book(1, percent = 0.0, lastOpened = 5), false)))
    }

    @Test fun mangaBadges() {
        assertEquals(CoverBadge.NewChapters(3), coverBadge(MangaItem(manga(404, 404, new = 3), true)))
        assertEquals(CoverBadge.CaughtUp, coverBadge(MangaItem(manga(404, 404), true)))
        assertEquals(CoverBadge.Chapter(293, 404), coverBadge(MangaItem(manga(293, 404), true)))
        assertNull(coverBadge(MangaItem(manga(0, 20, lastReadAt = 0), false)))
    }
}
