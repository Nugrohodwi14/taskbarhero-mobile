package id.relneon.game

enum class Gear(val title: String, val stat: String, val amount: Int) {
    WEAPON("Senjata", "Serang", 3), VEST("Rompi", "HP", 20),
    SHOES("Sepatu", "Tempo %", 3), BATTERY("Baterai", "Tahan", 2),
    SHOCK("Modul kejut", "Serang", 2), STEEL("Modul baja", "HP", 15),
    PACE("Modul pacu", "Tempo %", 4);

    val bit get() = 1 shl ordinal
    fun worn(p: Progress) = p.equipped and bit != 0
    fun rank(p: Progress) = when (this) {
        WEAPON -> when (p.courier) {
            Courier.KILAT -> p.kilatLv
            Courier.BARA -> p.baraLv
            Courier.BIDIK -> p.bidikLv
            Courier.GEMA -> p.gemaLv
            Courier.PIJAR -> p.pijarLv
        }
        VEST -> p.vestLv
        SHOES -> p.shoesLv
        BATTERY -> p.batteryLv
        SHOCK -> p.shockLv
        STEEL -> p.steelLv
        PACE -> p.paceLv
    }
    fun bonus(p: Progress) = if (worn(p)) amount * (1 + rank(p)) else 0

    fun toggle(p: Progress): Progress {
        if (p.playing) return p
        val slots = if (ordinal >= SHOCK.ordinal && !worn(p))
            p.equipped and (SHOCK.bit or STEEL.bit or PACE.bit).inv() else p.equipped
        return p.copy(equipped = slots xor bit).clampHp()
    }

    fun costs(p: Progress): List<Cost> {
        val n = rank(p) + 1
        val materials = when (this) {
            WEAPON -> listOf(Cost("kawat", n, p.wire))
            VEST, SHOES -> listOf(Cost("pelat", n, p.loot))
            BATTERY -> listOf(Cost("kawat", n, p.wire), Cost("sekring", n, p.fuse))
            else -> listOf(Cost("cip", n, p.chip), Cost("sekring", n, p.fuse))
        }
        return materials + Cost("koin", 20*n, p.coins.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
    }

    fun upgrade(p: Progress): Progress {
        val n = rank(p)+1
        if (p.playing || n > 5 || costs(p).any { it.missing > 0 }) return p
        val paid = p.copy(coins = p.coins - 20*n)
        return when (this) {
            WEAPON -> with(paid.copy(wire = p.wire-n)) {
                when (courier) {
                    Courier.KILAT -> copy(kilatLv = n)
                    Courier.BARA -> copy(baraLv = n)
                    Courier.BIDIK -> copy(bidikLv = n)
                    Courier.GEMA -> copy(gemaLv = n)
                    Courier.PIJAR -> copy(pijarLv = n)
                }
            }
            VEST -> paid.copy(vestLv = n, loot = p.loot-n)
            SHOES -> paid.copy(shoesLv = n, loot = p.loot-n)
            BATTERY -> paid.copy(batteryLv = n, wire = p.wire-n, fuse = p.fuse-n)
            SHOCK -> paid.copy(shockLv = n, chip = p.chip-n, fuse = p.fuse-n)
            STEEL -> paid.copy(steelLv = n, chip = p.chip-n, fuse = p.fuse-n)
            PACE -> paid.copy(paceLv = n, chip = p.chip-n, fuse = p.fuse-n)
        }
    }
}

data class Cost(val name: String, val need: Int, val stock: Int) {
    val missing get() = (need-stock).coerceAtLeast(0)
}

private fun Progress.clampHp() = copy(hp = hp.coerceAtMost(maxHp))
val Progress.speed get() = Gear.SHOES.bonus(this) + Gear.PACE.bonus(this) +
    if (activated == Supply.DRINK.id) 10 else 0
val Progress.stepMillis get() = Battle.STEP * 100 / (100 + speed)

enum class Supply(val title: String, val effect: String) {
    KIT("P3K", "Pulihkan 30% HP saat HP di bawah 40%"),
    DRINK("Minuman", "Tempo +10% selama satu tahap"),
    SPRAY("Semprotan", "Pulihkan 15% HP di awal tiap gelombang"),
    SMOKE("Granat asap", "Hindari serangan pertama");

    val id get() = ordinal + 1
    fun stock(p: Progress) = when (this) {
        KIT -> p.medkit
        DRINK -> p.drink
        SPRAY -> p.spray
        SMOKE -> p.smoke
    }
    fun select(p: Progress): Progress {
        if (p.playing || p.activated != 0 || stock(p) == 0) return p
        return p.copy(provision = if (p.provision == id) 0 else id)
    }
    fun activate(p: Progress): Progress {
        if (p.provision != id || p.activated != 0 || stock(p) == 0) return p
        val used = p.copy(activated = id)
        return when (this) {
            KIT -> used.copy(medkit = p.medkit-1)
            DRINK -> used.copy(drink = p.drink-1)
            SPRAY -> used.copy(spray = p.spray-1)
            SMOKE -> used.copy(smoke = p.smoke-1)
        }
    }
}

fun Progress.restock() = copy(
    wire = wire + if (kills % 2 == 0) 1 else 0,
    chip = chip + if (kills % 5 == 0) 1 else 0,
    fuse = fuse + if (kills % 4 == 0) 1 else 0,
    medkit = medkit + if (kills % 12 == 3) 1 else 0,
    drink = drink + if (kills % 12 == 6) 1 else 0,
    spray = spray + if (kills % 12 == 9) 1 else 0,
    smoke = smoke + if (kills % 12 == 0) 1 else 0
)
