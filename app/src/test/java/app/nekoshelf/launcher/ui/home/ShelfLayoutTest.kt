package app.nekoshelf.launcher.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import app.nekoshelf.launcher.domain.ShelfTab
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ShelfLayoutTest {
    @get:Rule val rule = createComposeRule()

    private fun show(height: Int, emptyText: String? = null) = rule.setContent {
        Box(Modifier.size(536.dp, height.dp)) {
            Shelf(
                items = emptyList(), bookCovers = emptyMap(), mangaCovers = emptyMap(), picture = null,
                nav = ShelfNav(), emptyText = emptyText, onBook = {}, onManga = {}, onSeries = {},
                onFullRefresh = {}, onPictureSettled = {}, tab = ShelfTab.BOOKS, onTab = {}, miniPose = 0,
            )
        }
    }

    /**
     * A shorter shelf (the storage prompt shown) shrinks and centres the bookcase: the tabs and the
     * mini mascot move with it and stay on its roof.
     */
    @Test fun tabsAndMascotStayOnTheRoofOfASmallerBookcase() {
        show(height = 290)
        val case = rule.onNodeWithTag(BOOKCASE_TAG).getUnclippedBoundsInRoot()
        assertTrue("bookcase not shrunk: ${case.right - case.left}", case.right - case.left < 500.dp)
        val first = rule.onNodeWithText("Книги").getUnclippedBoundsInRoot()
        val mini = rule.onNodeWithTag(MINI_TAG, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("tabs start at ${first.left}, bookcase at ${case.left}", first.left >= case.left + 30.dp)
        assertTrue("mascot ends at ${mini.right}, bookcase at ${case.right}", mini.right <= case.right - 20.dp)
    }

    /** Before the first load the empty shelf shows nothing, not a blank white box. */
    @Test fun noBoxBeforeTheFirstLoad() {
        show(height = 400, emptyText = "")
        rule.onAllNodesWithText("", substring = false).assertCountEquals(0)
    }
}
