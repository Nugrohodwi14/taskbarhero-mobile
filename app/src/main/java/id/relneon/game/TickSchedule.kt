package id.relneon.game

internal fun nextDelay(p: Progress?, now: Long, failed: Boolean): Long? = when {
    failed -> 2000L
    p == null -> 0L
    !p.playing || p.finished -> null
    else -> (p.stepMillis - (now - p.stamp)).coerceIn(1L, p.stepMillis)
}

internal fun requiresSave(old: Progress, next: Progress, force: Boolean, sinceWrite: Long) =
    force || old.playing != next.playing || old.stage != next.stage ||
        old.kills != next.kills || (old != next && sinceWrite >= 5000L)
