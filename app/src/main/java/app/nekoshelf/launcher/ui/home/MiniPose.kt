package app.nekoshelf.launcher.ui.home

import app.nekoshelf.launcher.R
import kotlin.random.Random

/** The small mascot's poses on top of the bookcase. */
val MINI_POSES: List<Int> = listOf(R.drawable.mascot_mini)

/** A random pose index in 0 until [count], never [previous] again when there is another. */
fun nextMiniPose(previous: Int, count: Int, random: Random = Random.Default): Int {
    if (count <= 1) return 0
    val n = random.nextInt(count - 1)
    return if (n >= previous) n + 1 else n
}
