package app.nekoshelf.launcher.ui.home

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * On xhdpi a frame of H dp is 2H texture px tall; a corner wider than half of that (H px) gets
 * squeezed by cornerFor and resampled, which shows as chamfered ends. Each frame fits its smallest use.
 */
class InkFrameFitTest {
    @Test fun theButtonCornerFitsContinueReading() =
        assertTrue(FrameKind.BUTTON.cornerPx <= CONTINUE_H.value.toInt())

    @Test fun theLabelCornerFitsTheNowReadingLabel() =
        assertTrue(FrameKind.LABEL.cornerPx <= LABEL_H.value.toInt())
}
