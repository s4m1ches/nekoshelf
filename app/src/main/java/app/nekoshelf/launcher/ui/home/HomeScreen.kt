package app.nekoshelf.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.nekoshelf.launcher.R
import app.nekoshelf.launcher.apps.AppEntry
import app.nekoshelf.launcher.backup.BackupStatus
import app.nekoshelf.launcher.backup.showFailureMark
import app.nekoshelf.launcher.data.HomeData
import app.nekoshelf.launcher.domain.Book
import app.nekoshelf.launcher.domain.Manga
import app.nekoshelf.launcher.domain.SeriesGroup
import app.nekoshelf.launcher.domain.ShelfBuilder
import app.nekoshelf.launcher.domain.ShelfTab
import app.nekoshelf.launcher.ui.AboutDialog
import app.nekoshelf.launcher.ui.apps.AllAppsScreen
import app.nekoshelf.launcher.ui.backup.BackupActions
import app.nekoshelf.launcher.ui.backup.BackupScreen
import app.nekoshelf.launcher.ui.backup.BackupUi
import app.nekoshelf.launcher.ui.backup.RestoreDialog
import app.nekoshelf.launcher.ui.backup.RestoreUi
import app.nekoshelf.launcher.ui.stats.StatsScreen
import java.io.File
import app.nekoshelf.launcher.domain.pickMood
import app.nekoshelf.launcher.domain.lastReadingDay
import app.nekoshelf.launcher.domain.StatsCalc
import app.nekoshelf.launcher.domain.MoodInput
import app.nekoshelf.launcher.domain.Mood
import java.time.ZoneId
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight

/** What covers the home screen, if anything. */
sealed interface Overlay {
    data object AllApps : Overlay
    data object Stats : Overlay
    data object About : Overlay
    data object Backup : Overlay
    data class DockPick(val index: Int) : Overlay
    data class Series(val group: SeriesGroup) : Overlay
}

/** Observable home-screen state, owned by the activity (which refreshes it in onStart). */
@Stable
class HomeState(initialTab: ShelfTab) {
    var data by mutableStateOf(HomeData.empty())
    var picture by mutableStateOf<File?>(null)
    /** Index in [MINI_POSES]; changes with [picture] (see MainActivity.refresh). */
    var miniPose by mutableIntStateOf(0)
    /** The time and battery the mascot reacts to; refreshed by the minute tick. */
    var now by mutableStateOf(LocalDateTime.now())
    var battery by mutableStateOf<BatteryState?>(null)
    var dock by mutableStateOf<List<AppEntry?>>(emptyList())
    var allApps by mutableStateOf<List<AppEntry>>(emptyList())
    var needsPermission by mutableStateOf(false)
    var tab by mutableStateOf(initialTab)
    var overlay by mutableStateOf<Overlay?>(null)
    val nav = ShelfNav()
    val appsNav = ShelfNav()
    /** Pages the open series' volumes. */
    val seriesNav = ShelfNav()
    /** Pages the stats screen's years (page 0 = the oldest year). */
    val statsNav = ShelfNav()
    /** The stored backup status; null until first read (then the backup screen draws blank). */
    var backup by mutableStateOf<BackupStatus?>(null)
    /** The backup failed ([showFailureMark] of [backup]): the mascot's bubble says so. */
    var backupFailing by mutableStateOf(false)
    var backupUi by mutableStateOf(BackupUi())
    /** The restore dialog over the backup screen, if open. */
    var restore by mutableStateOf<RestoreUi?>(null)
}

/** Everything the home screen asks the activity to do. */
interface HomeActions {
    fun openBook(book: Book)
    fun openManga(manga: Manga)
    fun openApp(app: AppEntry)
    fun appDetails(app: AppEntry)
    fun selectTab(tab: ShelfTab)
    fun fullRefresh()
    fun pictureSettled()
    fun requestStorage()
    fun showAllApps()
    fun showStats()
    fun showAbout()
    fun showBackup()
    fun showSeries(group: SeriesGroup)
    fun pickDock(index: Int)
    fun setDock(index: Int, app: AppEntry)
    fun closeOverlay()
    /** The minute tick (once a minute while started). */
    fun clockTick()
}

/**
 * The home screen, top to bottom: (storage prompt), the mascot with her bubble beside «Сегодня»
 * and «Сейчас читаю», the shelf tabs on the bookcase's top, the bookcase, the dock. Swipe up
 * anywhere opens all apps. No animations anywhere. While started, a minute tick refreshes the
 * time the mascot reacts to, and battery broadcasts its charge.
 */
@Composable
fun HomeScreen(state: HomeState, actions: HomeActions, backup: BackupActions) {
    val data = state.data
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val stopBattery = watchBattery(context) { state.battery = it }
            try {
                while (true) {
                    state.now = LocalDateTime.now()
                    state.battery = readBattery(context)
                    actions.clockTick()
                    // Wake just after the next minute boundary. Not an animation: one check a minute.
                    delay(60_000L - System.currentTimeMillis() % 60_000L + 200L)
                }
            } finally {
                stopBattery()
            }
        }
    }
    val streak = remember(data.bookDays, data.mangaDays, data.today) {
        StatsCalc.overview(data.bookDays, data.mangaDays, data.today.year, data.today).currentStreak
    }
    val lastDay = remember(data.bookDays, data.mangaDays) { lastReadingDay(data.bookDays, data.mangaDays) }
    val battery = state.battery
    val mood = pickMood(
        MoodInput(
            hour = state.now.hour,
            batteryPercent = battery?.percent,
            charging = battery?.charging ?: false,
            nowBook = data.nowBook,
            nowMs = state.now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            streak = streak,
            lastReadingDay = lastDay,
            today = data.today,
            // Before the «Манга» phase its days are missing; an available-but-absent bridge has none.
            allDays = data.mangaLoaded,
        ),
    )
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.fillMaxSize().swipes(onUp = actions::showAllApps)) {
            if (state.needsPermission) {
                PermissionCard(actions::requestStorage, Modifier.padding(top = 6.dp))
            }
            Row(Modifier.fillMaxWidth().padding(start = ScreenPadding, end = ScreenPadding, top = 8.dp).height(TOP_ROW)) {
                MascotPanel(
                    mood = mood,
                    streak = streak,
                    secondsLeft = data.nowBookSecondsLeft,
                    batteryPercent = battery?.percent,
                    backupFailing = state.backupFailing,
                    onTap = actions::showStats,
                    onLongPress = actions::showAbout,
                    modifier = Modifier.width(MASCOT_W).fillMaxHeight(),
                )
                Column(Modifier.padding(start = 12.dp).weight(1f).fillMaxHeight()) {
                    TodayCard(data, actions::showStats, Modifier.fillMaxWidth().height(TODAY_H))
                    NowReading(
                        book = data.nowBook,
                        cover = data.nowBook?.let { data.bookCovers[it.file] },
                        secondsLeft = data.nowBookSecondsLeft,
                        pages = data.nowBookPages,
                        loaded = data.loaded,
                        onBook = actions::openBook,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                }
            }
            val items = remember(data, state.tab) { ShelfBuilder.build(data.books, data.manga, state.tab, data.nowMs) }
            Shelf(
                items = items,
                bookCovers = data.bookCovers,
                mangaCovers = data.mangaCovers,
                picture = state.picture,
                nav = state.nav,
                emptyText = when {
                    !data.loaded -> ""
                    state.tab == ShelfTab.MANGA && !data.mangaLoaded -> ""
                    state.tab == ShelfTab.MANGA && data.mangaFailed -> stringResource(R.string.manga_not_responding)
                    state.tab == ShelfTab.MANGA && !data.mangaAvailable -> stringResource(mangaUnavailableText(data.mangaInstalled))
                    else -> null
                },
                onBook = actions::openBook,
                onManga = actions::openManga,
                onSeries = actions::showSeries,
                onFullRefresh = actions::fullRefresh,
                onPictureSettled = actions::pictureSettled,
                modifier = Modifier.weight(1f).padding(top = 6.dp),
                tab = state.tab,
                onTab = actions::selectTab,
                miniPose = state.miniPose,
            )
            Dock(state.dock, actions::openApp, actions::pickDock)
        }
        when (val o = state.overlay) {
            null -> Unit
            Overlay.AllApps -> AllAppsScreen(
                apps = state.allApps,
                nav = state.appsNav,
                onOpen = actions::openApp,
                onDetails = actions::appDetails,
                onDismiss = actions::closeOverlay,
                onBackup = actions::showBackup,
            )
            Overlay.Stats -> StatsScreen(
                data = data,
                nav = state.statsNav,
                mood = mood,
                streak = streak,
                onDismiss = actions::closeOverlay,
            )
            Overlay.About -> AboutDialog(onDismiss = actions::closeOverlay)
            Overlay.Backup -> {
                val status = state.backup
                if (status == null) {
                    // Blank until the status is read; it still covers the home screen's taps.
                    Box(Modifier.fillMaxSize().background(Color.White).pointerInput(Unit) { detectTapGestures { } })
                } else {
                    BackupScreen(
                        status = status,
                        onSignIn = backup::signIn,
                        onBackupNow = backup::backupNow,
                        onRestore = backup::openRestore,
                        onDismiss = actions::closeOverlay,
                        ui = state.backupUi,
                        onDeclineOffer = backup::declineRestoreOffer,
                        onInboxToggle = backup::setInboxEnabled,
                        onCheckInbox = backup::checkInboxNow,
                    )
                }
                state.restore?.let { r ->
                    RestoreDialog(
                        plan = r.plan,
                        mangaAvailable = r.mangaAvailable,
                        onConfirm = backup::confirmRestore,
                        onSaveManga = backup::saveMangaBackup,
                        onDismiss = backup::closeRestore,
                        message = r.message,
                        busy = state.backupUi.busy,
                    )
                }
            }
            is Overlay.Series -> SeriesSheet(
                group = o.group,
                covers = data.bookCovers,
                nav = state.seriesNav,
                onBook = actions::openBook,
                onDismiss = actions::closeOverlay,
            )
            is Overlay.DockPick -> AppPicker(
                title = stringResource(R.string.dock_pick),
                apps = state.allApps,
                onPick = { actions.setDock(o.index, it) },
                onDismiss = actions::closeOverlay,
            )
        }
    }
}

private val TOP_ROW = 266.dp
private val MASCOT_W = 232.dp
private val TODAY_H = 96.dp

/** Ruling R6: one line + a button; the button re-requests (or opens app settings if denied for good). */
@Composable
private fun PermissionCard(onGrant: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = ScreenPadding).outlinedCard().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.perm_needed), style = serif(13f, bold = true),
            maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
        )
        Box(
            Modifier.padding(start = 8.dp).background(Color.Black, CardShape)
                .clickable(role = Role.Button, onClick = onGrant).padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Text(stringResource(R.string.perm_button), style = serif(14f, bold = true, color = Color.White))
        }
    }
}
