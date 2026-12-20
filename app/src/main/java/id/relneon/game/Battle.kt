package id.relneon.game

private val enemies = listOf(
    "Intai Karcis Kerucut Palang Peluit Baut Sinyal Jepit Troli Listrik",
    "Apung Kait Peti Cumi Karat Sirip Derek Tiram Ranjau Udang",
    "Piksel Radar Kabel Dengung Sorot Ketik Gaung Cip Kilau Putus"
).map { it.split(" ") }

val Progress.level get() = 1 + xp / 100
val Progress.maxHp get() = 160 + 9 * (level - 1) + Gear.VEST.bonus(this) + Gear.STEEL.bonus(this)
val Progress.region get() = ((stage - 1) / 100).coerceIn(0, 2)
val Progress.location get() = listOf("Depo Manggarai", "Pelabuhan Priok", "Menara Kuningan")[region]
val Progress.boss get() = stage % 10 == 0
val Progress.sprite get() = ((stage - 1) * 3 + wave - 1) % 10
val Progress.opponent get() = if (boss) listOf("Gardu Baja", "Capit Laut", "Raja Siar")[region] else enemies[region][sprite]
val Progress.enemyMax get() = (48 + stage * 4) * (if (boss) 5 else 1)
val Progress.limit get() = when (courier) {
    Courier.KILAT -> 5
    Courier.BARA, Courier.GEMA, Courier.PIJAR -> 4
    Courier.BIDIK -> 3
}
val Progress.defense get() = 3 + level + Gear.BATTERY.bonus(this) + if (courier == Courier.BARA) 6 else 0
val Progress.attack: Int get() {
    val base = 16 + level * 3
    val bonus = when (courier) {
        Courier.KILAT -> 0
        Courier.BIDIK -> 4
        Courier.BARA, Courier.GEMA -> base * 16 / 100
        Courier.PIJAR -> base * 12 / 100
    }
    return base + bonus + Gear.WEAPON.bonus(this) + Gear.SHOCK.bonus(this)
}

data class Hit(val dealt: Int, val received: Int, val critical: Boolean, val special: Boolean,
               val healed: Int = 0, val defeated: Progress? = null)
data class Result(val state: Progress, val hit: Hit? = null)

object Battle {
    const val STEP = 500L
    const val MAX_GAP = 8 * 60 * 60 * 1000L

    fun toggle(p: Progress, now: Long): Progress {
        if (p.finished) return p
        if (p.playing) return p.copy(playing = false, stamp = now)
        val start = if (p.hp == 0) p.copy(hp = p.maxHp, wave = 1, enemyHp = 0,
            turn = 0, slow = 0, charge = 0, activated = 0) else p
        return start.copy(playing = true, stamp = now, enemyHp = start.enemyHp.takeIf { it > 0 } ?: start.enemyMax)
    }

    // Replaying the same saved turns always produces the same drops and critical hits.
    fun advance(p: Progress, now: Long): Result {
        if (!p.playing || p.finished || now <= p.stamp) return Result(p)
        val gap = (now - p.stamp).coerceAtMost(MAX_GAP)
        if (gap < p.stepMillis) return Result(p)
        var state = p
        var event: Hit? = null
        var remaining = gap
        while (state.playing) {
            val step = state.stepMillis
            if (remaining < step) break
            remaining -= step
            val result = tick(state)
            state = result.state
            event = result.hit
        }
        return Result(state.copy(stamp = now - remaining), event)
    }

    private fun tick(input: Progress): Result {
        var p = Supply.DRINK.activate(input)
        if (p.hp * 5 < p.maxHp * 2 && p.activated == 0) {
            p = Supply.KIT.activate(p)
            if (p.activated == Supply.KIT.id) p = p.copy(hp = p.hp + p.maxHp*30/100)
        }
        if (p.turn == 0 && p.hp < p.maxHp) {
            p = Supply.SPRAY.activate(p)
            if (p.activated == Supply.SPRAY.id)
                p = p.copy(hp = minOf(p.maxHp, p.hp + p.maxHp*15/100))
        }
        val t = p.turn + 1
        if (t <= 2) return Result(p.copy(turn = t))
        val angry = p.boss && p.enemyHp * 2 < p.enemyMax
        val incoming = (t % 2 == 0 || angry) && !(p.slow > 0 && t % 4 == 0)
        val charge = p.charge + when (p.courier) {
            Courier.BARA -> if (incoming) 1 else 0
            Courier.KILAT -> 2
            else -> 1
        }
        val skill = charge >= p.limit
        val crit = (p.kills * 17 + t * 7 + p.stage) % 10 < 2
        val armor = if (skill && p.courier == Courier.BIDIK) 0 else p.stage / 3 + p.sprite % 4
        var damage = (p.attack - armor).coerceAtLeast(1) * (if (crit) 2 else 1)
        var hp = p.hp
        var slow = (p.slow - 1).coerceAtLeast(0)
        if (skill) when (p.courier) {
            Courier.PIJAR -> if (hp * 2 < p.maxHp) hp += p.maxHp * 15 / 100 else damage += 3 * p.attack
            Courier.GEMA -> { slow = 4; damage += p.attack }
            else -> damage += 2 * p.attack
        }
        val left = (p.enemyHp - damage).coerceAtLeast(0)
        var blocked = skill && p.courier == Courier.BARA
        if (incoming && !blocked && left > 0 && p.activated == 0) {
            p = Supply.SMOKE.activate(p)
            blocked = p.activated == Supply.SMOKE.id
        }
        val received = if (!incoming || blocked || left == 0) 0 else
            (12 + p.stage * 7 / 10 + p.sprite % 5 + (if (p.boss) 7 else 0) - p.defense).coerceAtLeast(2)
        val healed = hp - input.hp
        hp = (hp - received).coerceAtLeast(0)
        val hit = Hit(p.enemyHp - left, received, crit, skill, healed, if (left == 0) p else null)
        val updated = p.copy(turn = t, hp = hp, enemyHp = left, playing = hp > 0,
            charge = charge % p.limit, slow = slow)
        if (left > 0) return Result(updated, hit)

        val clear = p.boss || p.wave == 3
        val finished = clear && (p.stage == 300 || p.checkpoint != null)
        val next = updated.copy(
            activated = if (clear) 0 else p.activated,
            stage = if (clear && !finished) p.stage + 1 else p.stage,
            wave = if (clear) 1 else p.wave + 1,
            xp = p.xp + if (p.boss) 65 else 12,
            coins = p.coins + if (p.boss) 100L + p.stage else 8L + p.stage,
            loot = p.loot + when { p.boss -> 3; p.kills % 3 == 2 -> 1; else -> 0 },
            kills = p.kills + 1, turn = 0, slow = 0, playing = !finished, finished = finished
        ).restock()
        return Result(next.copy(enemyHp = if (finished) 0 else next.enemyMax,
            hp = if (clear) next.maxHp else hp), hit)
    }
}
