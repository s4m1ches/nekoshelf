package app.nekoshelf.launcher.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import app.nekoshelf.launcher.R
import app.nekoshelf.launcher.domain.Book
import app.nekoshelf.launcher.domain.BookItem
import app.nekoshelf.launcher.domain.CoverBadge
import app.nekoshelf.launcher.domain.Manga
import app.nekoshelf.launcher.domain.MangaItem
import app.nekoshelf.launcher.domain.SeriesGroup
import app.nekoshelf.launcher.domain.ShelfItem
import app.nekoshelf.launcher.domain.ShelfTab
import app.nekoshelf.launcher.domain.coverBadge
import app.nekoshelf.launcher.domain.coverPages
import app.nekoshelf.launcher.domain.seriesFront
import app.nekoshelf.launcher.ui.EinkImages
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Scale
import java.io.File

/** The shelf's page position, shared with the hardware-key handler. Paging is instant. */
@Stable
class ShelfNav {
    var page by mutableIntStateOf(0)
    var pageCount by mutableIntStateOf(1)
        internal set

    fun next(): Boolean = if (page < pageCount - 1) { page++; true } else false
    fun prev(): Boolean = if (page > 0) { page--; true } else false
}

// The bookcase drawing (res/drawable-xhdpi/shelf_frame.png) in its own dp: 512 × 257.
private const val FRAME_W = 512f
private const val FRAME_H = 257f
private const val INSIDE_L = 45f
internal const val INSIDE_R = 467f
/** The bookcase frame's test tag. */
internal const val BOOKCASE_TAG = "bookcase"
private const val INSIDE_T = 37f
private const val INSIDE_B = 219f
/**
 * Where each shelf's covers stand: on the plank's top face, a little behind its front edge
 * (planks: top 120 / front edge 134, top 219 / front edge 239.5), so they stand on the shelf
 * instead of hanging on the back wall. The covers are drawn over the frame for that.
 */
private val SHELF_BOTTOMS = listOf(130f, 233f)
internal const val BOOK_W = 52f
internal const val BOOK_H = 72f
internal const val ROW_L = 56f
internal const val COVER_GAP = 35f
/** White veil over the picture inside the bookcase, so covers and badges stay legible. */
private const val PICTURE_VEIL = 0.55f

private val TAB_W = 92.dp
private val TAB_H = 30.dp
private val TAB_GAP = 6.dp
/** Where the tabs start and the mini mascot ends on the roof, in frame dp. */
private const val TABS_START = 52f
private const val MINI_END = 44f
private val EARS_H = 17.dp
private val TABS_ROW = TAB_H + EARS_H
/** The mini mascot's test tag. */
internal const val MINI_TAG = "mini-mascot"
private val PAGER = 28.dp
private val BadgeShape = RoundedCornerShape(8.dp)

/**
 * «Книги / Манга / Всё» as wooden plaques (pictures, dark for the selected one) on the bookcase's
 * roof, drawn ears over the selected one, and the small mascot in [miniPose] (index in
 * [MINI_POSES]) on the roof at the right. Laid out over the bookcase's width; [scale] is the
 * bookcase's (dp per frame dp), so the tabs' start and the mascot follow it. Drawn above the
 * bookcase (zIndex) so the mascot overlaps its top edge.
 */
@Composable
fun ShelfTabs(tab: ShelfTab, onTab: (ShelfTab) -> Unit, miniPose: Int, scale: Float = 1f, modifier: Modifier = Modifier) {
    val start = (TABS_START * scale).dp
    val tabs = listOf(
        ShelfTab.BOOKS to R.string.tab_books,
        ShelfTab.MANGA to R.string.tab_manga,
        ShelfTab.ALL to R.string.tab_all,
    )
    Box(modifier.zIndex(1f).height(TABS_ROW)) {
        Row(Modifier.align(Alignment.BottomStart).padding(start = start), horizontalArrangement = Arrangement.spacedBy(TAB_GAP)) {
            tabs.forEach { (t, label) ->
                val selected = t == tab
                Box(
                    Modifier.size(TAB_W, TAB_H).noTapAfterSlop().clickable(role = Role.Tab) { if (!selected) onTab(t) },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(if (selected) R.drawable.tab_active else R.drawable.tab_idle), contentDescription = null,
                        contentScale = ContentScale.FillBounds, modifier = Modifier.matchParentSize(),
                    )
                    Text(stringResource(label), style = serif(14f, bold = true, color = if (selected) Color.White else Color.Black))
                }
            }
        }
        val index = tabs.indexOfFirst { it.first == tab }.coerceAtLeast(0)
        Image(
            painterResource(R.drawable.ears_tab), contentDescription = null,
            modifier = Modifier.offset(x = start + (TAB_W + TAB_GAP) * index + (TAB_W - 46.dp) / 2).size(46.dp, EARS_H),
        )
        val mini = MINI_POSES[miniPose.coerceIn(0, MINI_POSES.lastIndex)]
        Image(
            painterResource(mini.res), contentDescription = null,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = (MINI_END * scale).dp).offset(y = 5.dp + mini.sink)
                .size(mini.width, mini.height).testTag(MINI_TAG),
        )
    }
}

/**
 * The bookcase: [picture] (veiled) inside, two shelves of [COVERS_PER_ROW] covers, paged (swipe,
 * ‹ ›, hardware keys via [nav]). Every item is a cover standing on its shelf (page block and
 * shadows, see BookVolume.kt) with a badge; a series is one cover — its [seriesFront] volume —
 * with two volumes behind it, and opens [onSeries]. A long press on the page
 * counter is a full e-ink refresh. [onPictureSettled] fires once the picture is drawn or failed.
 */
@Composable
fun Shelf(
    items: List<ShelfItem>,
    bookCovers: Map<File, File>,
    mangaCovers: Map<Long, File>,
    picture: File?,
    nav: ShelfNav,
    emptyText: String?,
    onBook: (Book) -> Unit,
    onManga: (Manga) -> Unit,
    onSeries: (SeriesGroup) -> Unit,
    onFullRefresh: () -> Unit,
    onPictureSettled: () -> Unit,
    modifier: Modifier = Modifier,
    tab: ShelfTab = ShelfTab.BOOKS,
    onTab: (ShelfTab) -> Unit = {},
    miniPose: Int = 0,
) {
    val pages = remember(items) { coverPages(items) }
    SideEffect {
        nav.pageCount = pages.size.coerceAtLeast(1)
        if (nav.page >= nav.pageCount) nav.page = nav.pageCount - 1
    }
    val page = pages.getOrNull(nav.page.coerceIn(0, (pages.size - 1).coerceAtLeast(0))).orEmpty()

    BoxWithConstraints(modifier.fillMaxWidth().swipes(onLeft = { nav.next() }, onRight = { nav.prev() })) {
        val k = minOf((maxWidth - ScreenPadding * 2) / FRAME_W.dp, (maxHeight - PAGER - TABS_ROW) / FRAME_H.dp)
        fun d(v: Float): Dp = (v * k).dp
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            // On the roof, placed in the frame's own units so they move with it when it shrinks.
            ShelfTabs(tab, onTab, miniPose, k, Modifier.width(d(FRAME_W)))
            Box(Modifier.size(d(FRAME_W), d(FRAME_H)).testTag(BOOKCASE_TAG)) {
                val insideMod = Modifier.offset(d(INSIDE_L), d(INSIDE_T)).size(d(INSIDE_R - INSIDE_L), d(INSIDE_B - INSIDE_T))
                if (picture != null) {
                    ShelfPicture(picture, d(INSIDE_R - INSIDE_L), d(INSIDE_B - INSIDE_T), onPictureSettled, insideMod)
                    Box(insideMod.background(Color.White.copy(alpha = PICTURE_VEIL)))
                }
                // The frame under the covers: they stand on its planks.
                Image(
                    painterResource(R.drawable.shelf_frame), contentDescription = null,
                    contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize(),
                )
                if (items.isEmpty()) {
                    // "" before the first load: nothing yet, not an empty white box.
                    if (emptyText != "") Box(insideMod, contentAlignment = Alignment.Center) {
                        Text(
                            emptyText ?: stringResource(R.string.shelf_empty),
                            style = serif(15f), textAlign = TextAlign.Center,
                            modifier = Modifier.background(Color.White).padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                } else {
                    page.forEachIndexed { r, row ->
                        val bottom = SHELF_BOTTOMS.getOrElse(r) { SHELF_BOTTOMS.last() }
                        Row(
                            Modifier.offset(d(ROW_L), d(bottom - BOOK_H)),
                            horizontalArrangement = Arrangement.spacedBy(d(COVER_GAP)),
                        ) {
                            row.forEach { item ->
                                ShelfCover(item, d(BOOK_W), d(BOOK_H), bookCovers, mangaCovers, onBook, onManga, onSeries, volumeK = k)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Pager(nav, Modifier.height(PAGER), onLongPress = onFullRefresh)
        }
    }
}

@Composable
private fun ShelfPicture(picture: File, width: Dp, height: Dp, onSettled: () -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val wPx = with(density) { width.roundToPx() }.coerceAtLeast(1)
    val hPx = with(density) { height.roundToPx() }.coerceAtLeast(1)
    // Explicit target size: a 9000×6000 JPEG is decoded subsampled to about the inside's size.
    val request = remember(picture, wPx, hPx) {
        ImageRequest.Builder(context).data(picture).size(wPx, hPx).scale(Scale.FILL).build()
    }
    AsyncImage(
        model = request,
        contentDescription = null,
        imageLoader = EinkImages.loader(context),
        contentScale = ContentScale.Crop,
        onSuccess = { onSettled() },
        onError = { onSettled() },
        modifier = modifier,
    )
}

/** One cover on the shelf (or in a series sheet) with its badge; a series shows two edges behind. */
@Composable
internal fun ShelfCover(
    item: ShelfItem,
    width: Dp,
    height: Dp,
    bookCovers: Map<File, File>,
    mangaCovers: Map<Long, File>,
    onBook: (Book) -> Unit,
    onManga: (Manga) -> Unit,
    onSeries: (SeriesGroup) -> Unit,
    /** dp per bookcase-frame dp; 0 draws a flat cover (the series sheet), else it stands with volume. */
    volumeK: Float = 0f,
) {
    val (file, title, onClick) = when (item) {
        is BookItem -> Triple(bookCovers[item.book.file], item.book.title) { onBook(item.book) }
        is MangaItem -> Triple(mangaCovers[item.manga.id], item.manga.title) { onManga(item.manga) }
        is SeriesGroup -> {
            val front = item.items.getOrNull(seriesFront(item))?.book
            Triple(front?.let { bookCovers[it.file] }, front?.title ?: item.name) { onSeries(item) }
        }
    }
    val volume = if (volumeK > 0f) {
        Modifier.drawBehind {
            val unit = volumeK * density
            val cover = Rect(Offset.Zero, size)
            if (item is SeriesGroup) seriesStack(cover, unit)
            bookVolume(cover, unit)
        }
    } else Modifier
    Box(Modifier.size(width, height).then(volume).noTapAfterSlop().clickable(onClick = onClick)) {
        if (item is SeriesGroup && volumeK <= 0f) {
            listOf(6.dp, 3.dp).forEach { o ->
                Box(Modifier.offset(o, -o).size(width, height).background(Color.White).border(1.5.dp, Color.Black, RoundedCornerShape(2.dp)))
            }
        }
        CoverImage(file, title, width, height)
        coverBadge(item)?.let { badge ->
            Text(
                badgeText(badge),
                style = serif(8.5f, bold = true), maxLines = 1, overflow = TextOverflow.Clip, softWrap = false,
                // A badge wider than the cover (a long chapter count) may stick out into the gap
                // between covers rather than lose digits.
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
                    .wrapContentWidth(unbounded = true)
                    .clip(BadgeShape).background(Color.White).border(1.5.dp, Color.Black, BadgeShape)
                    .padding(horizontal = 5.dp),
            )
        }
    }
}

@Composable
private fun badgeText(b: CoverBadge): String = when (b) {
    is CoverBadge.Percent -> stringResource(R.string.badge_percent, b.n)
    is CoverBadge.Chapter -> stringResource(R.string.badge_chapter, b.read, b.total)
    is CoverBadge.Volume -> stringResource(R.string.badge_volume, b.n, b.of)
    is CoverBadge.NewChapters -> stringResource(R.string.badge_new_chapters, b.n)
    CoverBadge.NewBook -> stringResource(R.string.badge_new)
    CoverBadge.Done -> stringResource(R.string.badge_done)
    CoverBadge.CaughtUp -> stringResource(R.string.badge_caught_up)
}

/** «‹ 1 / 3 ›»; a long press on the counter calls [onLongPress] if given. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Pager(nav: ShelfNav, modifier: Modifier = Modifier, onLongPress: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        PagerArrow("‹", nav.page > 0, stringResource(R.string.pager_prev)) { nav.prev() }
        Text(
            stringResource(R.string.pager, nav.page + 1, nav.pageCount),
            style = serif(14f, bold = true),
            modifier = Modifier
                .then(
                    if (onLongPress != null) {
                        Modifier.combinedClickable(
                            onClick = {}, onLongClickLabel = stringResource(R.string.toggle_refresh), onLongClick = onLongPress,
                        )
                    } else Modifier,
                )
                .padding(horizontal = 14.dp, vertical = 4.dp),
        )
        PagerArrow("›", nav.page < nav.pageCount - 1, stringResource(R.string.pager_next)) { nav.next() }
    }
}

@Composable
private fun PagerArrow(glyph: String, enabled: Boolean, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(width = 64.dp, height = PAGER).clickable(enabled = enabled, onClickLabel = label, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // Literata's guillemets sit low on the line: lift them to the counter's optical centre.
        Text(
            glyph,
            style = serif(24f, bold = true, color = if (enabled) Color.Black else Color(0xFFAAAAAA)),
            modifier = Modifier.offset(y = (-3).dp),
        )
    }
}
