package app.nekoshelf.launcher.ui.home

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.dp
import app.nekoshelf.launcher.domain.Book
import app.nekoshelf.launcher.domain.BookItem
import app.nekoshelf.launcher.domain.SeriesGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SeriesSheetTest {
    @get:Rule val rule = createComposeRule()

    private fun book(title: String, i: Int) = BookItem(
        Book(file = File("/books/$i.epub"), title = title, authors = null, series = "S", seriesIndex = i.toDouble(),
            percent = null, status = null, lastOpened = null, addedAt = 0),
        asCover = true,
    )

    private fun show(vararg titles: String) = rule.setContent {
        SeriesSheet(SeriesGroup("S", titles.mapIndexed { i, t -> book(t, i + 1) }), emptyMap(), ShelfNav(), onBook = {}, onDismiss = {})
    }

    @Test fun everyVolumeShowsItsTitle() {
        show("Том первый", "Том второй", "Том третий")
        // Without a cover file the cover itself is a text cover with the title; the caption is the second.
        rule.onAllNodesWithText("Том второй", useUnmergedTree = true).assertCountEquals(2)
    }

    @Test fun aLongTitleTakesAtMostTwoLines() {
        val long = "Очень длинное название тома, которое никак не помещается под маленькой обложкой серии"
        show(long)
        val nodes = rule.onAllNodesWithText(long, useUnmergedTree = true)
        nodes.assertCountEquals(2)
        val h = nodes[1].getUnclippedBoundsInRoot().let { it.bottom - it.top }
        assertTrue("caption is $h high", h <= 36.dp)
    }

    @Test fun theCaptionDropsTheSeriesName() {
        assertEquals("Том 8", volumeCaption("Реинкарнация безработного. Том 8", "Реинкарнация безработного"))
        assertEquals("Том 2: Начало", volumeCaption("реинкарнация БЕЗРАБОТНОГО — Том 2: Начало", "Реинкарнация безработного"))
        assertEquals("Другая книга", volumeCaption("Другая книга", "Реинкарнация безработного"))
        // The series name must end at a word boundary: «Монстры 2» is not «Монстр» + «ы 2».
        assertEquals("Монстры 2", volumeCaption("Монстры 2", "Монстр"))
        // Nothing left after the series name: keep the whole title.
        assertEquals("Реинкарнация безработного", volumeCaption("Реинкарнация безработного", "Реинкарнация безработного"))
    }
}
