package id.relneon.game

import org.junit.Assert.assertEquals
import org.junit.Test

class CapsuleAreaTest {
    @Test fun centeredAndClamped() {
        val area = CapsuleArea(390,820,180,48,54)
        assertEquals(105, area.left(.5f))
        assertEquals(0, area.top(-1f))
        assertEquals(718, area.top(2f))
        assertEquals(210, area.left(1.5f))
    }

    @Test fun expandedAndRotated() {
        assertEquals(31, CapsuleArea(390,820,328,156,54).left(.5f))
        assertEquals(246, CapsuleArea(820,390,328,156,54).left(.5f))
        assertEquals(0, CapsuleArea(300,180,328,156,54).top(1f))
    }
}
