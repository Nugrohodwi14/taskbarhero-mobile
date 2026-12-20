package id.relneon.game

import org.junit.Assert.*
import org.junit.Test

class RouteTest {
    @Test fun lockedStagesAndNestedReplaysCannotStart() {
        val p = Progress(stage = 100)
        assertEquals(99,p.cleared)
        for (id in listOf(-1,0,100,101,301)) assertEquals(p,p.replay(id))
        val live = p.copy(playing = true)
        assertEquals(live,live.replay(1))
        val repeat = p.replay(99)
        assertEquals(repeat,repeat.replay(5))
        assertEquals(p,repeat.returnHome())
    }

    @Test fun interruptedFightSurvivesOfflineReplay() {
        val p = Progress(stage = 101, wave = 2, hp = 44, turn = 4, enemyHp = 34,
            charge = 3, activated = 1, slow = 2, xp = 6000)
        val replay = Battle.toggle(p.replay(1),1000)
        assertEquals(replay,replay.returnHome())
        val won = Battle.advance(replay,100000).state
        assertTrue(won.finished && !won.playing)
        assertEquals(3,won.kills)
        assertEquals(100,won.cleared)
        val home = won.returnHome()
        assertEquals(p.copy(coins = 27, xp = 6036, kills = 3, loot = 1,
            wire = 1, medkit = 3, stamp = won.stamp),home)
    }

    @Test fun finalBossCanBeReplayedAfterCompletion() {
        val p = Progress(stage = 300, finished = true, xp = 100000)
        val won = Battle.advance(Battle.toggle(p.replay(300),1000),60000).state
        assertEquals(1,won.kills)
        assertTrue(won.finished)
        assertTrue(won.returnHome().finished)
        assertEquals(300,won.returnHome().cleared)
    }
}
