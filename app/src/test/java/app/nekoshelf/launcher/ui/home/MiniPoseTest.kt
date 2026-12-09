package app.nekoshelf.launcher.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MiniPoseTest {
    @Test fun neverTheSamePoseTwiceInARow() {
        val r = Random(7)
        var p = 0
        repeat(200) {
            val n = nextMiniPose(p, 4, r)
            assertNotEquals(p, n)
            assertTrue(n in 0..3)
            p = n
        }
    }

    @Test fun onePoseIsAlwaysZero() = assertEquals(0, nextMiniPose(0, 1))

    @Test fun everyPoseComesUp() {
        val r = Random(1)
        var p = 0
        val seen = mutableSetOf<Int>()
        repeat(200) { p = nextMiniPose(p, 4, r); seen += p }
        assertEquals(setOf(0, 1, 2, 3), seen)
    }

    @Test fun allPosesExist() = assertEquals(4, MINI_POSES.map { it.res }.toSet().size)

    @Test fun everyPoseSitsOnTheRoof() = MINI_POSES.forEach { assertTrue(it.sink < it.height) }
}
