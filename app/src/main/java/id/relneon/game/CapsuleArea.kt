package id.relneon.game

import kotlin.math.roundToInt

class CapsuleArea(screenWidth: Int, screenHeight: Int, width: Int, height: Int, reserve: Int) {
    val maxX = (screenWidth - width).coerceAtLeast(0)
    val maxY = (screenHeight - height - reserve).coerceAtLeast(0)
    fun left(fraction: Float) = (maxX * fraction.coerceIn(0f, 1f)).roundToInt()
    fun top(fraction: Float) = (maxY * fraction.coerceIn(0f, 1f)).roundToInt()
}
