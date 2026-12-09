package app.nekoshelf.launcher.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.nekoshelf.launcher.R
import kotlin.random.Random

/**
 * One pose of the small mascot: its picture at its own size (the character's scale is the same in
 * every pose), and how far below the roof line it reaches — legs or a tail hanging over the edge.
 */
data class MiniArt(@DrawableRes val res: Int, val width: Dp, val height: Dp, val sink: Dp)

/** The small mascot's poses on top of the bookcase (sizes from Maskot/prep.py). */
val MINI_POSES: List<MiniArt> = listOf(
    MiniArt(R.drawable.mascot_mini, 72.dp, 38.5.dp, 0.dp),
    MiniArt(R.drawable.mascot_mini_2, 31.dp, 43.dp, 15.dp),
    MiniArt(R.drawable.mascot_mini_3, 55.dp, 29.5.dp, 0.dp),
    MiniArt(R.drawable.mascot_mini_4, 58.5.dp, 37.dp, 10.5.dp),
)

/** A random pose index in 0 until [count], never [previous] again when there is another. */
fun nextMiniPose(previous: Int, count: Int, random: Random = Random.Default): Int {
    if (count <= 1) return 0
    val n = random.nextInt(count - 1)
    return if (n >= previous) n + 1 else n
}
