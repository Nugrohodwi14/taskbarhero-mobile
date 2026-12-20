package id.relneon.game

import org.junit.Assert.*
import org.junit.Test

class ReportTest {
    @Test fun offlineDeltasMatchSavedDropsAndDoNotCreditTwice() {
        val p = Progress(coins = 90, loot = 17, wire = 6, stamp = 1000)
        val live = Battle.toggle(p,1000).recordDeparture(p)
        val end = Battle.advance(live,61000).state.recordDeparture(live)
        val report = awayReport(live.snapshot(), end)!!
        assertEquals(60L,report.seconds)
        assertEquals(end.coins-90,report.coins)
        assertEquals(end.loot-17,report.materials[0])
        assertEquals(end.wire-6,report.materials[1])
        assertTrue(report.kills > 0)
        assertEquals(end, Battle.advance(report.end,61000).state)
        assertNull(awayReport(end.snapshot(),end))
    }

    @Test fun unlocksBelongOnlyToCampaign() {
        val p = Progress(stage = 100)
        val end = p.copy(stage = 201)
        val report = Report(p.snapshot(),end)
        assertEquals(listOf(101,201), report.unlocked)
        assertEquals(101,report.stages)
        val repeat = end.replay(100)
        val result = Report(repeat.snapshot(), repeat.copy(finished = true))
        assertTrue(result.unlocked.isEmpty())
        assertEquals(1,result.stages)
    }

    @Test fun pauseFreezesAndRestartResetsBaseline() {
        val p = Progress(playing = true, stamp = 1000, coins = 12)
        val paused = p.copy(playing = false, stamp = 13000, coins = 90).recordDeparture(p)
        assertEquals(78L,Report(paused.departure!!,paused).coins)
        assertNull(paused.copy(coins = 70).recordDeparture(paused).departure)
        val resumed = Battle.toggle(paused,30000).recordDeparture(paused)
        assertEquals(resumed.snapshot(),resumed.departure)
        assertEquals("Kurir tumbang", Report(p.snapshot(),paused.copy(hp = 0)).title)
    }
}
