package app.nekoshelf.launcher.ui.home

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.nekoshelf.launcher.domain.ShelfTab
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ShelfTabsTest {
    @get:Rule val rule = createComposeRule()

    private val tabRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    @Test fun tappingAnotherTabSelectsIt() {
        var clicked: ShelfTab? = null
        rule.setContent { ShelfTabs(ShelfTab.MANGA, onTab = { clicked = it }, miniPose = 0) }
        rule.onNodeWithText("Книги").assert(tabRole).performClick()
        assertEquals(ShelfTab.BOOKS, clicked)
    }

    @Test fun tappingTheActiveTabDoesNothing() {
        var clicked: ShelfTab? = null
        rule.setContent { ShelfTabs(ShelfTab.MANGA, onTab = { clicked = it }, miniPose = 0) }
        rule.onNodeWithText("Манга").assert(tabRole).performClick()
        assertEquals(null, clicked)
    }
}
