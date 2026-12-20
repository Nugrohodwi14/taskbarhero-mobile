package id.relneon.game

internal fun frameDelay(mini: Boolean, saver: Boolean, active: Boolean): Long = when {
    saver && mini -> 150L
    saver -> 90L
    mini -> 65L
    active -> 32L
    else -> 100L
}
