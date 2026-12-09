package app.nekoshelf.launcher.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import app.nekoshelf.launcher.domain.COVERS_PER_ROW
import org.junit.Test

class BookVolumeTest {
    /** The last cover of a row, the one next to the bookcase's right post: the shelf's own geometry. */
    private val lastLeft = ROW_L + (COVERS_PER_ROW - 1) * (BOOK_W + COVER_GAP)

    @Test fun lastBookStaysInsideTheBookcase() = assertTrue(bookExtent(lastLeft, BOOK_W, series = false) <= INSIDE_R)

    @Test fun lastSeriesStackStaysInsideTheBookcase() = assertTrue(bookExtent(lastLeft, BOOK_W, series = true) <= INSIDE_R)

    @Test fun aSeriesIsWiderThanABook() = assertTrue(bookExtent(ROW_L, BOOK_W, true) > bookExtent(ROW_L, BOOK_W, false))

    /** No shadows (the owner found them dirty): a book ends at its page block. */
    @Test fun extentIsTheCoverAndItsPageBlock() = assertEquals(56f + 52f + PAGE_EDGE, bookExtent(56f, 52f, false), 0.01f)
}
