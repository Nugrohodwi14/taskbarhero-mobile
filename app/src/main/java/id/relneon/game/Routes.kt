package id.relneon.game

// Only the interrupted fight is restored. Drops, upgrades and supplies stay shared.
data class Checkpoint(
    val stage: Int, val wave: Int, val turn: Int, val hp: Int, val enemyHp: Int,
    val charge: Int, val slow: Int, val activated: Int, val finished: Boolean,
    val coins: Long, val xp: Int, val loot: Int
)

val Progress.cleared get() = (checkpoint?.stage ?: stage) -
    if (checkpoint?.finished ?: finished) 0 else 1

fun Progress.replay(target: Int): Progress {
    if (playing || checkpoint != null || target !in 1..cleared) return this
    val home = Checkpoint(stage, wave, turn, hp, enemyHp, charge, slow, activated, finished, coins, xp, loot)
    val fresh = copy(stage = target, wave = 1, turn = 0, hp = maxHp, charge = 0, slow = 0,
        activated = 0, finished = false, checkpoint = home)
    return fresh.copy(enemyHp = fresh.enemyMax)
}

fun Progress.returnHome(): Progress {
    val home = checkpoint ?: return this
    if (playing) return this
    return copy(stage = home.stage, wave = home.wave, turn = home.turn,
        hp = minOf(home.hp, maxHp), enemyHp = home.enemyHp, charge = home.charge,
        slow = home.slow, activated = home.activated, finished = home.finished, checkpoint = null)
}
