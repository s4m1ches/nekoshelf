package app.nekoshelf.launcher.ui.home

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** FrameKind's pixel numbers index the texture as drawn: Android must not rescale it per density. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "mdpi")
class InkFrameDensityTest {
    @get:Rule val rule = createComposeRule()

    @Test fun texturesKeepTheirPixelsOnAnMdpiScreen() {
        var w = 0
        rule.setContent { w = ImageBitmap.imageResource(FrameKind.CARD.res).width }
        rule.waitForIdle()
        assertEquals(620, w)
    }
}
