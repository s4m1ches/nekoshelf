package app.nekoshelf.launcher.ui.home

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import app.nekoshelf.launcher.ui.stats.heatTone
import app.nekoshelf.launcher.ui.stats.screentone

// All in the bookcase frame's dp (see Shelf.kt): a cover is 52×72 there.

/** Depth of a book's page block, seen going back to the upper right. */
internal const val PAGE_EDGE = 5f
/** How far a book's shadow falls on the back wall to the right of its page block. */
internal const val WALL_SHADOW = 2f
/** Offset of each volume behind a series' front cover. */
internal const val STACK_STEP = 2f
/** Volumes drawn behind a series' front cover. */
internal const val STACK_BOOKS = 2

/** The right edge of everything drawn for a book whose cover spans [left]..[left]+[width]. */
internal fun bookExtent(left: Float, width: Float, series: Boolean): Float =
    left + width + (if (series) STACK_BOOKS * STACK_STEP else 0f) + PAGE_EDGE + WALL_SHADOW

/**
 * Behind a cover at [cover] (px): its shadow on the back wall and at its foot, and its page
 * block (top and side faces) going back to the upper right, so it stands on the shelf rather than
 * lying flat on the wall. [unit] is px per frame dp. The cover itself is drawn on top by the caller.
 */
internal fun DrawScope.bookVolume(cover: Rect, unit: Float) {
    val e = PAGE_EDGE * unit
    val s = WALL_SHADOW * unit
    // Shadow on the wall to the right, and a darker one where the book meets the shelf.
    screentone(heatTone(2), Offset(cover.right, cover.top - e + s), Size(e + s, cover.height - s))
    screentone(heatTone(3), Offset(cover.right, cover.bottom - e), Size(e + s, e))
    val line = 0.6f * unit
    val side = Path().apply {
        moveTo(cover.right, cover.top); lineTo(cover.right + e, cover.top - e)
        lineTo(cover.right + e, cover.bottom - e); lineTo(cover.right, cover.bottom); close()
    }
    val top = Path().apply {
        moveTo(cover.left, cover.top); lineTo(cover.left + e, cover.top - e)
        lineTo(cover.right + e, cover.top - e); lineTo(cover.right, cover.top); close()
    }
    for (p in listOf(side, top)) {
        drawPath(p, Color.White)
        drawPath(p, Color.Black, style = Stroke(width = line))
    }
    // Page lines along the side face.
    for (i in 1..2) {
        val x = cover.right + e * i / 3f
        val y = e * i / 3f
        drawLine(Color.Black, Offset(x, cover.top - y + line), Offset(x, cover.bottom - y - line), strokeWidth = line * 0.5f)
    }
}

/** A series' volumes behind its front cover at [cover] (px), each with its own page block. */
internal fun DrawScope.seriesStack(cover: Rect, unit: Float) {
    for (i in STACK_BOOKS downTo 1) {
        val back = cover.translate(i * STACK_STEP * unit, -i * STACK_STEP * unit)
        bookVolume(back, unit)
        drawRect(Color.White, back.topLeft, back.size)
        drawRect(Color.Black, back.topLeft, back.size, style = Stroke(width = 0.75f * unit))
    }
}
