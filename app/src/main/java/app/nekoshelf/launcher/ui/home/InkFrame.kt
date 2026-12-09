package app.nekoshelf.launcher.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import app.nekoshelf.launcher.R
import kotlin.math.roundToInt

/**
 * A hand-drawn ink frame: a square PNG (transparent outside, white inside) cut into nine parts.
 * [cornerPx] — the corner square taken as is; [tilePx] — the piece of each side (starting at
 * [tiles]) repeated along the side (never stretched); [innerRadius] — the clip of the content inside the line.
 * Pixel values are of the texture, drawn 1:1 on xhdpi (see [frameScale]). The textures live in
 * drawable-nodpi, so Android never rescales them and these numbers hold on every screen.
 */
enum class FrameKind(
    @DrawableRes val res: Int,
    val cornerPx: Int,
    val tilePx: Int,
    /** Where each side's repeated piece starts in the texture: top, bottom (x), left, right (y). */
    val tiles: List<Int>,
    val innerRadius: Dp,
) {
    // Numbers measured by Maskot/prep.py (frames_round2d), which also straightens each side's line
    // between the corners and eases each corner into it (the hand-drawn part lives in the
    // corners), so the repeated pieces join without seams or steps.
    CARD(R.drawable.frame_card, 26, 24, listOf(298, 298, 298, 298), 9.dp),
    /** With its drop shadow (bottom right) in the texture. */
    BUTTON(R.drawable.frame_button, 34, 24, listOf(127, 127, 127, 127), 10.dp),
    /** The card's frame drawn smaller, for the 18 dp «Сейчас читаю» label. */
    LABEL(R.drawable.frame_label, 18, 24, listOf(220, 220, 220, 220), 7.dp),
    /** The speech bubble; its tail is a separate picture, `bubble_tail`. */
    BUBBLE(R.drawable.bubble, 40, 24, listOf(269, 269, 269, 269), 14.dp),
}

/** (offset, width) of the tiles along a side of [length] px, [tile] px each, the last one cut. */
internal fun tileSpans(length: Int, tile: Int): List<Pair<Int, Int>> {
    if (length <= 0 || tile <= 0) return emptyList()
    return (0 until length step tile).map { it to minOf(tile, length - it) }
}

/** A corner no bigger than half of the side, so the two corners of a small frame never overlap. */
internal fun cornerFor(sizePx: Int, cornerPx: Int): Int = minOf(cornerPx, sizePx / 2)

/** The textures are drawn for xhdpi (density 2): 1 texture px = 0.5 dp everywhere. */
internal fun frameScale(density: Float): Float = density / 2f

/**
 * The [kind] ink frame with a white inside, drawn under the content, which is clipped to
 * [FrameKind.innerRadius]. The texture's corners and sides are opaque white inside the line, so
 * the frame goes behind: drawn over, it would whiten a band of the content along every side.
 * The frame is assembled once per size into one bitmap (drawWithCache), not piece by piece on
 * every draw. Adds no padding: the caller keeps its content clear of the line.
 */
fun Modifier.inkFrame(kind: FrameKind = FrameKind.CARD): Modifier = composed {
    val image = ImageBitmap.imageResource(kind.res)
    val shape = RoundedCornerShape(kind.innerRadius)
    drawWithCache {
        val w = size.width.roundToInt()
        val h = size.height.roundToInt()
        val frame = if (w > 0 && h > 0) {
            ImageBitmap(w, h).also { bitmap ->
                CanvasDrawScope().draw(this, layoutDirection, Canvas(bitmap), size) {
                    drawNineSlice(image, kind.cornerPx, kind.tilePx, kind.tiles, frameScale(density))
                }
            }
        } else null
        onDrawBehind { frame?.let { drawImage(it) } }
    }.clip(shape)
}

private fun DrawScope.drawNineSlice(image: ImageBitmap, cornerPx: Int, tilePx: Int, tiles: List<Int>, scale: Float) {
    val w = size.width.roundToInt()
    val h = size.height.roundToInt()
    val iw = image.width
    val ih = image.height
    val c = cornerPx.coerceAtMost(minOf(iw, ih) / 2)
    val dc = cornerFor(minOf(w, h), (c * scale).roundToInt())
    if (dc <= 0) return
    // White inside: only within the corners and sides, which carry their own white up to the
    // line, so nothing white sticks out past the ink (it would show over a picture or wood).
    drawRect(Color.White, Offset(dc.toFloat(), dc.toFloat()), Size((w - 2 * dc).toFloat(), (h - 2 * dc).toFloat()))
    fun part(sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int) {
        if (sw <= 0 || sh <= 0 || dw <= 0 || dh <= 0) return
        drawImage(
            image, IntOffset(sx, sy), IntSize(sw, sh), IntOffset(dx, dy), IntSize(dw, dh),
            filterQuality = FilterQuality.Low,
        )
    }
    // Corners.
    part(0, 0, c, c, 0, 0, dc, dc)
    part(iw - c, 0, c, c, w - dc, 0, dc, dc)
    part(0, ih - c, c, c, 0, h - dc, dc, dc)
    part(iw - c, ih - c, c, c, w - dc, h - dc, dc, dc)
    // Sides: each side's [tilePx] piece, repeated.
    val dt = (tilePx * scale).roundToInt().coerceAtLeast(1)
    val (top, bottom, left, right) = tiles
    for ((off, len) in tileSpans(w - 2 * dc, dt)) {
        val sw = (len / scale).roundToInt().coerceIn(1, tilePx)
        part(top, 0, sw, c, dc + off, 0, len, dc)
        part(bottom, ih - c, sw, c, dc + off, h - dc, len, dc)
    }
    for ((off, len) in tileSpans(h - 2 * dc, dt)) {
        val sh = (len / scale).roundToInt().coerceIn(1, tilePx)
        part(0, left, c, sh, 0, dc + off, dc, len)
        part(iw - c, right, c, sh, w - dc, dc + off, dc, len)
    }
}
