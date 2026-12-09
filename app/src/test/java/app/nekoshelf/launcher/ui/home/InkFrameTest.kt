package app.nekoshelf.launcher.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class InkFrameTest {
    @Test fun tilesCoverTheEdgeAndTheLastIsCut() =
        assertEquals(listOf(0 to 30, 30 to 30, 60 to 30, 90 to 10), tileSpans(100, 30))

    @Test fun noEdgeNoTiles() = assertEquals(emptyList<Pair<Int, Int>>(), tileSpans(0, 30))

    @Test fun shortEdgeIsOneCutTile() = assertEquals(listOf(0 to 12), tileSpans(12, 30))

    @Test fun cornersNeverOverlap() {
        assertEquals(32, cornerFor(200, 32))
        assertEquals(20, cornerFor(40, 32))
    }

    @Test fun xhdpiDrawsTexturePixelForPixel() {
        assertEquals(1f, frameScale(2f))
        assertEquals(1.5f, frameScale(3f))
    }
}
