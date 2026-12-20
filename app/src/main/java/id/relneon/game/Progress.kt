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
    @Embedded(prefix = "run_") val departure: Departure? = null,
    @Embedded(prefix = "main_") val checkpoint: Checkpoint? = null,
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
    @ColumnInfo(defaultValue = "0") val wire: Int = 0,
    @ColumnInfo(defaultValue = "0") val chip: Int = 0,
    @ColumnInfo(defaultValue = "0") val fuse: Int = 0,
    @ColumnInfo(defaultValue = "2") val medkit: Int = 2,
    @ColumnInfo(defaultValue = "2") val drink: Int = 2,
    @ColumnInfo(defaultValue = "2") val spray: Int = 2,
    @ColumnInfo(defaultValue = "2") val smoke: Int = 2,
    @ColumnInfo(defaultValue = "0") val provision: Int = 0,
    @ColumnInfo(defaultValue = "0") val activated: Int = 0,
    @ColumnInfo(defaultValue = "0") val equipped: Int = 0,
    @ColumnInfo(defaultValue = "0") val kilatLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val baraLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val bidikLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val gemaLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val pijarLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val vestLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val shoesLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val batteryLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val shockLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val steelLv: Int = 0,
    @ColumnInfo(defaultValue = "0") val paceLv: Int = 0,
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

val bagMigration = object : androidx.room.migration.Migration(2, 3) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        val columns = "wire chip fuse medkit drink spray smoke provision activated equipped kilatLv baraLv bidikLv gemaLv pijarLv vestLv shoesLv batteryLv shockLv steelLv paceLv"
        for (name in columns.split(' ')) {
            val stock = if (name in listOf("medkit", "drink", "spray", "smoke")) 2 else 0
            db.execSQL("ALTER TABLE Progress ADD COLUMN $name INTEGER NOT NULL DEFAULT $stock")
        }
    }
}

val routeMigration = object : androidx.room.migration.Migration(3, 4) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        for (name in "stage wave turn hp enemyHp charge slow activated finished coins xp loot".split(' ')) {
            db.execSQL("ALTER TABLE Progress ADD COLUMN main_$name INTEGER")
        }
    }
}

val reportMigration = object : androidx.room.migration.Migration(4, 5) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        for (name in "stage kills coins xp loot wire chip fuse stamp medkit drink spray smoke".split(' ')) {
            db.execSQL("ALTER TABLE Progress ADD COLUMN run_$name INTEGER")
        }
    }
}

@Database(entities = [Progress::class], version = 5, exportSchema = false)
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
