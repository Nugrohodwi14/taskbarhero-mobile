package id.relneon.game

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GameStoreTest {
    private val saves = object : Saves {
        var data: Progress? = null
        override suspend fun load() = data
        override suspend fun save(progress: Progress) { data = progress }
    }

    @Test fun firstLaunch() = runBlocking {
        assertEquals(Progress(), GameStore(saves).load())
    }

    @Test fun changeCourierKeepsProgressAfterReload() = runBlocking {
        saves.save(Progress(stage = 8, coins = 320))
        for (hero in Courier.values()) {
            GameStore(saves).select(hero)
            assertEquals(Progress(courier = hero, stage = 8, coins = 320), GameStore(saves).load())
        }
    }
}
