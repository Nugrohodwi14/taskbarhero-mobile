package id.relneon.game

import org.junit.Assert.*
import org.junit.Test

class InventoryTest {
    @Test fun modulesReplaceAndDoNotHeal() {
        val p = Progress()
        val steel = Gear.STEEL.toggle(p)
        assertEquals(p.maxHp+15, steel.maxHp)
        assertEquals(p.hp, steel.hp)
        val shock = Gear.SHOCK.toggle(steel.copy(hp = steel.maxHp))
        assertEquals(p.hp, shock.hp)
        assertEquals(p.attack+2, shock.attack)
        assertEquals(p, Gear.SHOCK.toggle(shock))
    }

    @Test fun upgradePaysOnceAndRespectsCourierAndCap() {
        val p = Progress(coins = 300, wire = 15)
        var q = p
        repeat(5) { q = Gear.WEAPON.upgrade(q) }
        assertEquals(0L,q.coins)
        assertEquals(0,q.wire)
        assertEquals(5,q.kilatLv)
        assertEquals(0,Gear.WEAPON.rank(q.copy(courier = Courier.BARA)))
        val rich = q.copy(coins = 999, wire = 99)
        assertEquals(rich,Gear.WEAPON.upgrade(rich))
        for (gear in Gear.values()) {
            assertEquals(Progress(),gear.upgrade(Progress()))
            val funded = p.copy(loot = 2, fuse = 2, chip = 2)
            val paid = gear.upgrade(funded)
            assertEquals(280L,paid.coins)
            assertEquals(1,gear.rank(paid))
            val playing = funded.copy(playing = true)
            assertEquals(playing,gear.toggle(playing))
            assertEquals(playing,gear.upgrade(playing))
        }
    }

    @Test fun suppliesWaitForTheirTrigger() {
        fun tick(p: Progress) = Battle.advance(p.copy(playing = true, enemyHp = 500, stamp = 0),500).state
        val kit = Supply.KIT.select(Progress())
        assertEquals(2,tick(kit).medkit)
        val healed = tick(kit.copy(hp = 10))
        assertEquals(58,healed.hp)
        assertEquals(1,tick(healed).medkit)
        val spray = tick(Supply.SPRAY.select(Progress(hp = 30)))
        assertEquals(54,spray.hp)
        assertEquals(78,tick(spray.copy(turn = 0, wave = 2)).hp)
        assertEquals(1,tick(spray).spray)
        val smoke = tick(Supply.SMOKE.select(Progress(turn = 3)))
        assertEquals(160,smoke.hp)
        assertEquals(1,smoke.smoke)
        assertTrue(tick(smoke.copy(turn = 5)).hp < smoke.hp)
    }

    @Test fun timingMatchesOfflineAcrossSupplyChanges() {
        val start = Battle.toggle(Supply.DRINK.select(Gear.PACE.toggle(Progress())),1000)
        assertTrue(Battle.advance(start,1500).state.stepMillis < start.stepMillis)
        var live = start
        for (i in 1..600) live = Battle.advance(live,1000L+i*100).state
        assertEquals(live,Battle.advance(start,61000).state)
    }
}
