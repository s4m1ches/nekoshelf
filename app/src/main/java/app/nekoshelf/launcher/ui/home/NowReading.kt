package app.nekoshelf.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nekoshelf.launcher.R
import app.nekoshelf.launcher.domain.Book
import app.nekoshelf.launcher.domain.formatLeft
import app.nekoshelf.launcher.ui.EinkImages
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import java.io.File
import kotlin.math.roundToInt

private val CoverShape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp)
private val CardShape10 = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
private val LabelShape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
private val ButtonShape = androidx.compose.foundation.shape.RoundedCornerShape(9.dp)
private val COVER_W = 50.dp
private val COVER_H = 72.dp
/** Room above the card for the drawn ears and the label riding on the card's top edge. */
private val CARD_TOP = 30.dp

/**
 * «Сейчас читаю»: the most recently read KOReader book — cover, title, «стр. 142 / 300 · ~3 ч»,
 * a progress bar with the percent, and «Продолжить чтение ▶». The label sits on the card's top
 * edge with drawn cat ears behind it. Tapping the card or the button opens the book. Empty:
 * «KOReader ещё не открывал книги»; before the first load, a plain frame.
 */
@Composable
fun NowReading(
    book: Book?,
    cover: File?,
    secondsLeft: Long?,
    pages: Pair<Int, Int>?,
    loaded: Boolean,
    onBook: (Book) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        Column(
            Modifier.fillMaxSize().padding(top = CARD_TOP).outlinedCard(CardShape10)
                .then(if (book != null) Modifier.noTapAfterSlop().clickable { onBook(book) } else Modifier)
                .padding(start = 10.dp, end = 10.dp, top = 16.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                !loaded -> Unit
                book == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.empty_koreader), style = serif(13f, color = Grey), textAlign = TextAlign.Center, maxLines = 3)
                }
                else -> {
                    val pct = ((book.percent ?: 0.0) * 100).roundToInt().coerceIn(0, 100)
                    Row(Modifier.weight(1f)) {
                        CoverImage(cover, book.title, COVER_W, COVER_H)
                        Column(Modifier.padding(start = 10.dp).fillMaxHeight()) {
                            Text(book.title, style = serif(13f, bold = true), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                progressLine(book, pages, secondsLeft, pct),
                                style = serif(10.5f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 3.dp),
                            )
                            Spacer(Modifier.weight(1f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ProgressBar((book.percent ?: 0.0).toFloat(), Modifier.weight(1f), height = 9.dp)
                                Text("$pct%", style = serif(12f, bold = true), modifier = Modifier.padding(start = 6.dp))
                            }
                        }
                    }
                    Box(
                        Modifier.fillMaxWidth().height(33.dp)
                            .drawBehindShadow()
                            .clickable(role = Role.Button) { onBook(book) },
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            Modifier.fillMaxWidth().height(30.dp).clip(ButtonShape).background(Color.White)
                                .border(2.5.dp, Color.Black, ButtonShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(stringResource(R.string.continue_reading), style = serif(12f, bold = true), maxLines = 1)
                        }
                    }
                }
            }
        }
        // The label on the card's top edge, ears peeking from behind its ends.
        Box(Modifier.align(Alignment.TopCenter)) {
            Text(
                stringResource(R.string.now_reading).uppercase(),
                style = serif(12f, bold = true).copy(letterSpacing = 1.sp),
                textAlign = TextAlign.Center, maxLines = 1,
                modifier = Modifier.padding(top = 19.dp).widthIn(min = 150.dp)
                    .clip(LabelShape).background(Color.White).border(2.5.dp, Color.Black, LabelShape)
                    .padding(horizontal = 14.dp, vertical = 2.dp),
            )
            Image(
                painterResource(R.drawable.ears_label), contentDescription = null,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 7.dp).size(27.dp, 22.dp),
            )
            Image(
                painterResource(R.drawable.ears_label), contentDescription = null,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 7.dp).size(27.dp, 22.dp).graphicsLayer { scaleX = -1f },
            )
        }
    }
}

/** A 3 dp black shadow under the button, like a pressed-in manga panel. */
private fun Modifier.drawBehindShadow(): Modifier = drawBehind {
    val r = 9.dp.toPx()
    drawRoundRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(0f, 3.dp.toPx()), size = androidx.compose.ui.geometry.Size(size.width, 30.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(r))
}

@Composable
private fun progressLine(book: Book, pages: Pair<Int, Int>?, secondsLeft: Long?, pct: Int): String = when {
    book.status == "complete" -> stringResource(R.string.book_done)
    pages != null && secondsLeft != null -> stringResource(R.string.book_pages_left, pages.first, pages.second, formatLeft(secondsLeft))
    pages != null -> stringResource(R.string.book_pages, pages.first, pages.second)
    secondsLeft != null -> stringResource(R.string.book_progress_left, pct, formatLeft(secondsLeft))
    else -> stringResource(R.string.book_progress, pct)
}

/**
 * A cover image cropped into [width]×[height] with a thin black edge; without an image file, a
 * text-only cover with the [title] (also shown when the file fails to decode).
 */
@Composable
internal fun CoverImage(file: File?, title: String, width: Dp, height: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val density = LocalDensity.current
    Box(modifier.size(width, height).clip(CoverShape).background(Color.White)) {
        TextCover(title)
        if (file != null) {
            val wPx = with(density) { width.roundToPx() }.coerceAtLeast(1)
            val hPx = with(density) { height.roundToPx() }.coerceAtLeast(1)
            val request = remember(file, wPx, hPx) {
                ImageRequest.Builder(context).data(file).size(wPx, hPx).build()
            }
            AsyncImage(
                model = request,
                contentDescription = title,
                imageLoader = EinkImages.loader(context),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(Modifier.fillMaxSize().border(1.dp, Color.Black, CoverShape))
    }
}

@Composable
private fun TextCover(title: String) {
    Box(Modifier.fillMaxSize().padding(4.dp), contentAlignment = Alignment.Center) {
        Text(
            title,
            style = serif(9.5f, bold = true),
            textAlign = TextAlign.Center,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
