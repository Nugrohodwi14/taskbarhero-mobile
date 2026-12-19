package id.relneon.game

import androidx.room.*

enum class Courier(val label: String, val move: String) {
    KILAT("Kilat", "Terjang"),
    BARA("Bara", "Benteng"),
    BIDIK("Bidik", "Tembus baja"),
    GEMA("Gema", "Bas berat"),
    PIJAR("Pijar", "Alih daya")
}

@Entity
data class Progress(
    @PrimaryKey val id: Int = 1,
    val courier: Courier = Courier.KILAT,
    val stage: Int = 1,
    val coins: Long = 0
)

@Dao
interface Saves {
    @Query("SELECT * FROM Progress WHERE id = 1")
    suspend fun load(): Progress?

    @Upsert
    suspend fun save(progress: Progress)
}

@Database(entities = [Progress::class], version = 1, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun saves(): Saves
}

class GameStore(private val saves: Saves) {
    suspend fun load() = saves.load() ?: Progress()
    suspend fun select(courier: Courier): Progress {
        val updated = load().copy(courier = courier)
        saves.save(updated)
        return updated
    }
}
