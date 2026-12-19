package id.relneon.game

internal enum class Pose { READY, STRIDE, LIFT, STEP, WINDUP, STRIKE, HURT, FALL, DOWN }

internal object Motion {
    const val IMPACT = 130L
    const val COUNTER = 310L
    const val EXIT = 450L

    fun courier(p: Progress, hit: Hit?, ms: Long): Pose = when {
        p.hp == 0 && (ms >= 670 || hit == null) -> Pose.DOWN
        p.hp == 0 && ms >= 480 -> Pose.FALL
        p.hp == 0 && ms >= COUNTER -> Pose.HURT
        !p.playing && p.hp > 0 && !p.finished -> Pose.READY
        hit != null && ms < IMPACT -> Pose.WINDUP
        hit != null && ms < COUNTER -> Pose.STRIKE
        hit != null && hit.received > 0 && ms < EXIT -> Pose.HURT
        p.finished -> Pose.READY
        hit != null -> Pose.READY
        p.turn < 2 -> when ((ms / 125) % 4) {
            0L -> Pose.STRIDE
            1L, 3L -> Pose.LIFT
            else -> Pose.STEP
        }
        else -> Pose.READY
    }

    fun boss(hit: Hit?, ms: Long, exposed: Boolean): Int = when {
        hit?.defeated != null && ms >= 210 -> 3
        hit != null && ms in IMPACT until 250 -> 2
        hit != null && hit.received > 0 && ms in 250 until EXIT -> 1
        exposed -> 2
        else -> 0
    }
}
