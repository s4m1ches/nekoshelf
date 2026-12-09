package app.nekoshelf.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.nekoshelf.launcher.R
import app.nekoshelf.launcher.domain.Book
import app.nekoshelf.launcher.domain.BookItem
import app.nekoshelf.launcher.domain.COVERS_PER_ROW
import app.nekoshelf.launcher.domain.SeriesGroup
import app.nekoshelf.launcher.domain.coverPages
import java.io.File

private const val COVER_RATIO = 1.4f
private val ROW_GAP = 14.dp
private val HEADER = 48.dp
private val PAGER_H = 28.dp
/** Room under each cover for its title, two lines. */
private val TITLE_H = 36.dp

/**
 * All volumes of [group] as covers with their titles under them, [COVERS_PER_ROW] to a row, as many rows as fit, paged by
 * [nav] (swipes, ‹ ›, hardware keys). Tapping a volume opens it; Back, «Закрыть» or a swipe down
 * closes. No animation.
 */
@Composable
fun SeriesSheet(group: SeriesGroup, covers: Map<File, File>, nav: ShelfNav, onBook: (Book) -> Unit, onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    Column(
        Modifier.fillMaxSize().background(Color.White).pointerInput(Unit) { detectTapGestures { } }
            .padding(ScreenPadding)
            .swipes(onDown = onDismiss, onLeft = { nav.next() }, onRight = { nav.prev() }),
    ) {
        Row(Modifier.fillMaxWidth().height(HEADER), verticalAlignment = Alignment.CenterVertically) {
            Text(
                group.name, style = serif(20f, bold = true), maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(Modifier.inkFrame(FrameKind.BUTTON).clickable(role = Role.Button, onClick = onDismiss).padding(start = 14.dp, end = 16.dp, top = 6.dp, bottom = 9.dp)) {
                Text(stringResource(R.string.close), style = serif(15f, bold = true))
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp)) {
            val gap = 10.dp
            val coverW = (maxWidth - gap * (COVERS_PER_ROW - 1)) / COVERS_PER_ROW
            val coverH = coverW * COVER_RATIO
            val rows = ((maxHeight - PAGER_H + ROW_GAP) / (coverH + TITLE_H + ROW_GAP)).toInt().coerceAtLeast(1)
            val pages = remember(group, rows) { coverPages(group.items, COVERS_PER_ROW, rows) }
            SideEffect {
                nav.pageCount = pages.size.coerceAtLeast(1)
                if (nav.page >= nav.pageCount) nav.page = nav.pageCount - 1
            }
            val page = pages.getOrNull(nav.page.coerceIn(0, (pages.size - 1).coerceAtLeast(0))).orEmpty()
            Column(Modifier.fillMaxSize()) {
                page.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { item ->
                            Column(Modifier.width(coverW)) {
                                ShelfCover(item, coverW, coverH, covers, emptyMap(), onBook, onManga = {}, onSeries = {})
                                Text(
                                    volumeCaption((item as? BookItem)?.book?.title.orEmpty(), group.name), style = serif(10.5f), maxLines = 2, overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().height(TITLE_H).padding(top = 3.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(ROW_GAP))
                }
                Spacer(Modifier.weight(1f))
                Pager(nav, Modifier.height(PAGER_H))
            }
        }
    }
}

/** A volume's [title] without the leading [series] name (and the punctuation after it), if any is left. */
internal fun volumeCaption(title: String, series: String): String {
    if (series.isBlank() || !title.startsWith(series, ignoreCase = true)) return title
    // Only a whole word: «Монстры 2» does not start with the series «Монстр».
    if (title.getOrNull(series.length)?.isLetterOrDigit() == true) return title
    val rest = title.substring(series.length).trimStart { it.isWhitespace() || it in ".,:;-–—" }
    return rest.ifEmpty { title }
}
