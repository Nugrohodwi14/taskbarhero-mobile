package id.relneon.game

import org.junit.Assert.*
import org.junit.Test

class MotionTest {
    @Test fun counterAndDefeatSettleInOrder() {
        val p = Progress(hp = 0)
        val hit = Hit(9, 5, false, false)
        assertEquals(listOf(Pose.WINDUP, Pose.STRIKE, Pose.HURT, Pose.FALL, Pose.DOWN),
            listOf(0L, 130L, 310L, 480L, 670L).map { Motion.courier(p, hit, it) })
        assertEquals(Pose.DOWN, Motion.courier(p, null, 0))
        assertEquals(Pose.READY, Motion.courier(Progress(playing = false), hit, 150))
    }

    @Test fun lastHitPreservesBossAcrossRegionChange() {
        val p = Progress(stage = 100, enemyHp = 1, playing = true, turn = 2, stamp = 1000L)
        val result = Battle.advance(p, 1500L)
        assertEquals(1, result.state.region)
        assertEquals(p, result.hit?.defeated)
        assertEquals(3, Motion.boss(result.hit, 215L, true))
    }

    @Test fun everyPoseHasPositiveBounds() = with(Frames) {
        val enemies = listOf(motionDepo, motionPort, motionTower, arenaManggarai, arenaPriok, arenaKuningan)
        for ((sheet, count) in enemies.map { it to 10 } +
            listOf(motionRun to 30, motionDown to 15, motionBoss to 12)) {
            assertEquals(count * 4, sheet.size)
            for (i in sheet.indices step 4) {
                assertTrue(sheet[i] >= 0 && sheet[i+1] >= 0)
                assertTrue(sheet[i+2] > sheet[i] && sheet[i+3] > sheet[i+1])
            }
        }
    }
}
