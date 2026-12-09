package app.nekoshelf.launcher.ui.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import app.nekoshelf.launcher.data.HomeData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Without the old header, «Сегодня» is where the home screen says «Манга» is not there. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TodayCardTest {
    @get:Rule val rule = createComposeRule()

    private fun show(data: HomeData) = rule.setContent { TodayCard(data, onOpen = {}) }

    @Test fun saysWhenMangaDoesNotAnswer() {
        show(HomeData.empty().copy(loaded = true, mangaLoaded = true, mangaAvailable = true, mangaInstalled = true, mangaFailed = true))
        rule.onNodeWithText("манга не отвечает").assertExists()
    }

    @Test fun saysWhenMangaIsNotInstalled() {
        show(HomeData.empty().copy(loaded = true, mangaLoaded = true, mangaAvailable = false, mangaInstalled = false))
        rule.onNodeWithText("манга не установлена").assertExists()
    }

    @Test fun saysWhenMangaHasNoAccess() {
        show(HomeData.empty().copy(loaded = true, mangaLoaded = true, mangaAvailable = false, mangaInstalled = true))
        rule.onNodeWithText("манга: нет доступа").assertExists()
    }
}
