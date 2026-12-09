package app.nekoshelf.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ShelfPagingTest {
    private fun book(n: Int) = BookItem(
        Book(File("/b/$n.epub"), "B$n", null, null, null, null, null, null, n.toLong()),
        inProgress = false,
    )

    @Test
    fun twelveItemsMakeTwoPages() {
        val items = List(12) { book(it) }
        val pages = coverPages(items)
        assertEquals(2, pages.size)
        assertEquals(listOf(items.subList(0, 5), items.subList(5, 10)), pages[0])
        assertEquals(listOf(items.subList(10, 12)), pages[1])
    }

    @Test
    fun seriesTakesOneCover() {
        val group = SeriesGroup("S", List(26) { book(it) })
        val pages = coverPages(listOf(book(100), group, book(101)))
        assertEquals(1, pages.size)
        assertEquals(listOf(listOf(book(100), group, book(101))), pages[0])
    }

    @Test
    fun emptyGivesNoPages() {
        assertTrue(coverPages(emptyList()).isEmpty())
    }

    @Test
    fun rowAndPageSizesFollowTheArguments() {
        val pages = coverPages(List(7) { book(it) }, perRow = 3, rows = 1)
        assertEquals(listOf(3, 3, 1), pages.map { it.single().size })
    }
}
