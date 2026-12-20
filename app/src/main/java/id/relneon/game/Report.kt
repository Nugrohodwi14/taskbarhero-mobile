package id.relneon.game

data class Departure(
    val stage: Int, val kills: Int, val coins: Long, val xp: Int, val loot: Int,
    val wire: Int, val chip: Int, val fuse: Int, val stamp: Long,
    val medkit: Int, val drink: Int, val spray: Int, val smoke: Int
)

fun Progress.snapshot() = Departure(stage, kills, coins, xp, loot, wire, chip, fuse, stamp,
    medkit, drink, spray, smoke)

// Statistics only. Combat has already credited every drop.
data class Report(val start: Departure, val end: Progress, val away: Boolean = false) {
    val seconds = (end.stamp - start.stamp).coerceAtLeast(0) / 1000
    val kills = end.kills - start.kills
    val coins = end.coins - start.coins
    val xp = end.xp - start.xp
    val stages = end.stage - start.stage + if (end.finished) 1 else 0
    val unlocked = if (end.checkpoint != null) emptyList() else
        listOf(101,201).filter { start.stage < it && end.stage >= it }
    val materials = listOf(end.loot-start.loot, end.wire-start.wire, end.chip-start.chip, end.fuse-start.fuse)
    val supplies = listOf(end.medkit-start.medkit, end.drink-start.drink, end.spray-start.spray, end.smoke-start.smoke)
    val title get() = when {
        end.hp == 0 -> "Kurir tumbang"
        end.finished && end.checkpoint == null -> "Semua rute selesai"
        end.finished -> "Tahap ulang selesai"
        unlocked.isNotEmpty() -> "Rute terbuka"
        away -> "Selamat datang kembali"
        stages > 0 -> "Paket terkirim"
        else -> "Hasil pengiriman"
    }
}

fun Progress.recordDeparture(old: Progress): Progress {
    val start = when {
        checkpoint != old.checkpoint && checkpoint == null -> null
        playing && !old.playing -> snapshot()
        old.playing -> old.departure ?: old.snapshot()
        !playing && (coins != old.coins || courier != old.courier) -> null
        else -> departure
    }
    return copy(departure = start)
}

fun awayReport(start: Departure?, end: Progress): Report? {
    if (start == null || end.stamp - start.stamp < 10_000) return null
    return Report(start, end, true)
}
