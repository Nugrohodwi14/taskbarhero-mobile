package id.relneon.game

import org.junit.Assert.*
import org.junit.Test

class DisplayOptionsTest {
    @Test fun saverReducesRedrawsWithoutSkippingAnEntireTurn() {
        for (mini in listOf(false,true)) {
            val interval = frameDelay(mini,true,true)
            assertTrue(interval > frameDelay(mini,false,true))
            assertTrue(interval < Battle.STEP/2)
        }
    }
}
