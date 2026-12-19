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
    val coins: Long = 0,
    @ColumnInfo(defaultValue = "0") val xp: Int = 0,
    @ColumnInfo(defaultValue = "160") val hp: Int = 160,
    @ColumnInfo(defaultValue = "0") val enemyHp: Int = 0,
    @ColumnInfo(defaultValue = "1") val wave: Int = 1,
    @ColumnInfo(defaultValue = "0") val turn: Int = 0,
    @ColumnInfo(defaultValue = "0") val charge: Int = 0,
    @ColumnInfo(defaultValue = "0") val slow: Int = 0,
    @ColumnInfo(defaultValue = "0") val loot: Int = 0,
    @ColumnInfo(defaultValue = "0") val kills: Int = 0,
    @ColumnInfo(defaultValue = "0") val playing: Boolean = false,
    @ColumnInfo(defaultValue = "0") val finished: Boolean = false,
    @ColumnInfo(defaultValue = "0") val stamp: Long = 0L,
)

@Dao
interface Saves {
    @Query("SELECT * FROM Progress WHERE id = 1")
    suspend fun load(): Progress?

    @Upsert
    suspend fun save(progress: Progress)
}

val battleMigration = object : androidx.room.migration.Migration(1, 2) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        for (column in listOf("xp", "hp", "enemyHp", "wave", "turn", "charge", "slow", "loot", "kills", "playing", "finished", "stamp")) {
            val value = when (column) {
                "hp" -> 160
                "wave" -> 1
                else -> 0
            }
            db.execSQL("ALTER TABLE Progress ADD COLUMN $column INTEGER NOT NULL DEFAULT $value")
        }
    }
}

@Database(entities = [Progress::class], version = 2, exportSchema = false)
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
