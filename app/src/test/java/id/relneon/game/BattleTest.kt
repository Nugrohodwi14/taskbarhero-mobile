package id.relneon.game

import org.junit.Assert.*
import org.junit.Test

class BattleTest {
    @Test fun eachCourierCanCompleteTheCampaignWithoutGear() {
        for (hero in Courier.values()) {
            val initial = start(Progress(courier = hero))
            val end = Battle.advance(initial, 1000L + Battle.MAX_GAP).state
            assertTrue("$hero stuck at ${end.stage}", end.finished)
            assertEquals(300, end.stage)
            assertEquals(840, end.kills)
            assertEquals(end, Battle.advance(end, Long.MAX_VALUE).state)
        }
    }

    private fun start(p: Progress = Progress()) = Battle.toggle(p, 1000)

    @Test fun replayMatchesLiveForEveryCourier() {
        for (hero in Courier.values()) {
            val initial = start(Progress(courier = hero))
            var live = initial
            for (n in 1..120) live = Battle.advance(live, 1000L + n * Battle.STEP).state
            val offline = Battle.advance(initial, 61000).state
            assertEquals(live, offline)
            assertTrue(offline.kills > 3 && offline.coins > 0 && offline.loot > 0 && offline.level > 1)
            assertEquals(offline, Battle.advance(offline,61000).state)
        }
    }

    @Test fun noTimeTravelOrPausedRewards() {
        val p = start()
        assertEquals(p,Battle.advance(p,500).state)
        val paused = Battle.toggle(p,1500)
        assertEquals(paused,Battle.advance(paused,9999999).state)
        assertEquals(p.copy(stamp = 9000), Battle.toggle(paused,9000))
    }

    @Test fun bossDropsAndUnlocks() {
        for (stage in listOf(10,100,200,300)) {
            val p = start(Progress(stage = stage, enemyHp = 1, turn = 2))
            val next = Battle.advance(p,1500).state
            assertTrue(p.boss)
            assertEquals(3,next.loot)
            assertEquals(stage == 300,next.finished)
            assertEquals((stage+1).coerceAtMost(300),next.stage)
            assertEquals(65,next.xp)
        }
    }

    @Test fun defeatAndRetry() {
        val lost = Battle.advance(start(Progress(stage = 20, hp = 1, turn = 3, coins = 42)),1500).state
        assertFalse(lost.playing)
        assertEquals(0,lost.hp)
        val retry = Battle.toggle(lost,2000)
        assertEquals(retry.maxHp,retry.hp)
        assertEquals(42L,retry.coins)
        assertTrue(retry.playing)
    }

    @Test fun skillsAndCritical() {
        for (hero in Courier.values()) {
            val p = start(Progress(courier = hero, stage = 10, turn = 3, hp = 50))
            val result = Battle.advance(p.copy(charge = p.limit - 1),1500)
            val hit = requireNotNull(result.hit)
            assertTrue(hit.special)
            if (hero == Courier.BARA) assertEquals(0,hit.received)
            if (hero == Courier.GEMA) assertEquals(4,result.state.slow)
            if (hero == Courier.PIJAR) assertEquals(50 + p.maxHp * 15 / 100 - hit.received, result.state.hp)
        }
        assertTrue(Battle.advance(start(Progress(stage = 10, turn = 2)),1500).hit!!.critical)
    }
}
