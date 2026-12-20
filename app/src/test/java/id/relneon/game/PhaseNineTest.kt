package id.relneon.game

import org.junit.Assert.*
import org.junit.Test

class PhaseNineTest {
    @Test fun noPollingWhilePausedAndDeadlinesFollowActualSpeed() {
        val paused = Progress(stamp = 1000)
        assertNull(nextDelay(paused, 1500, false))
        assertNull(nextDelay(paused.copy(finished = true), 1500, false))
        assertEquals(2000L, nextDelay(null, 1500, true))
        val p = Battle.toggle(paused,1000)
        assertEquals(500L, nextDelay(p,1000,false))
        assertEquals(125L, nextDelay(p,1375,false))
        assertEquals(1L, nextDelay(p,1700,false))
        val fast = p.copy(activated = Supply.DRINK.id)
        assertEquals(454L, nextDelay(fast,1000,false))
        assertSame(fast, Battle.advance(fast,1453).state)
        assertEquals(1, Battle.advance(fast,1454).state.turn)
        assertFalse(requiresSave(p,p,false,9000))
        assertTrue(requiresSave(p,paused,false,10))
        assertTrue(requiresSave(p,p.copy(kills = 1),false,10))
    }

    @Test fun campaignPaceAndRewards() {
        val durations = Courier.values().map { hero ->
            val start = Battle.toggle(Progress(courier = hero),1000)
            val end = Battle.advance(start,1000 + Battle.MAX_GAP).state
            val elapsed = end.stamp - start.stamp
            println("CAMPAIGN $hero elapsedMs=$elapsed xp=${end.xp} coins=${end.coins}")
            assertTrue(end.finished)
            assertEquals(840,end.kills)
            assertEquals(11670,end.xp)
            assertTrue(elapsed in 1800000L..2400000L)
            elapsed
        }
        assertTrue(durations.max() * 100 <= durations.min() * 116)
    }

    @Test fun variableSpeedReplayMatchesLiveThroughEveryRegion() {
        for (hero in Courier.values()) {
            val start = Battle.toggle(Progress(courier = hero, provision = Supply.DRINK.id,
                equipped = Gear.SHOES.bit or Gear.PACE.bit, shoesLv = 5, paceLv = 5),1000)
            var live = start
            while (live.playing && live.stamp < Battle.MAX_GAP)
                live = Battle.advance(live,live.stamp + live.stepMillis).state
            assertTrue(live.finished)
            assertEquals(live,Battle.advance(start,1000 + Battle.MAX_GAP).state)
        }
    }
}
