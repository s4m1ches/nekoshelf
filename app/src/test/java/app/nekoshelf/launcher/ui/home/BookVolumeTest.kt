package app.nekoshelf.launcher.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BookVolumeTest {
    /** The fifth cover of a row, the one next to the bookcase's right post (inside ends at 467). */
    private val lastLeft = 56f + 4 * (52f + 35f)

    @Test fun lastBookStaysInsideTheBookcase() = assertTrue(bookExtent(lastLeft, 52f, series = false) <= 467f)

    @Test fun lastSeriesStackStaysInsideTheBookcase() = assertTrue(bookExtent(lastLeft, 52f, series = true) <= 467f)

    @Test fun aSeriesIsWiderThanABook() = assertTrue(bookExtent(56f, 52f, true) > bookExtent(56f, 52f, false))

    /** No shadows (the owner found them dirty): a book ends at its page block. */
    @Test fun extentIsTheCoverAndItsPageBlock() = assertEquals(56f + 52f + PAGE_EDGE, bookExtent(56f, 52f, false), 0.01f)
}
