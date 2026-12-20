package id.relneon.game

import android.content.Context
import androidx.compose.runtime.*
import androidx.room.Room
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// One owner for Room, elapsed time and combat in both Android surfaces.
object GameSession {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val lock = Mutex()
    private lateinit var saves: Saves
    private var foreground = false
    private var overlay = false
    private var loop: Job? = null
    private var lastWrite = 0L
    var progress by mutableStateOf<Progress?>(null)
        private set
    var hit by mutableStateOf<Hit?>(null)
        private set
    var message by mutableStateOf("")
        private set
    var summary by mutableStateOf("")
    var busy by mutableStateOf(false)
        private set

    fun init(context: Context) {
        if (::saves.isInitialized) return
        saves = Room.databaseBuilder(context.applicationContext, GameDatabase::class.java, "rel-neon.db")
            .addMigrations(battleMigration, bagMigration, routeMigration).build().saves()
    }

    fun activity(value: Boolean) { foreground = value; schedule() }
    fun capsule(value: Boolean) { overlay = value; schedule() }

    private fun schedule() {
        if (foreground || overlay) {
            if (loop == null) loop = scope.launch {
                while (isActive) {
                    if (progress == null || progress?.playing == true) sync()
                    delay(250)
                }
            }
        } else {
            loop?.cancel()
            loop = null
            scope.launch { sync(force = true) }
        }
    }

    fun persist(hero: Courier? = null) = command { p, _ ->
        if (p.checkpoint != null || hero == null || hero == p.courier) p else p.copy(courier = hero, charge = 0)
    }

    fun inventory(change: (Progress) -> Progress) = command { p, _ ->
        if (p.playing || p.checkpoint != null) p else change(p)
    }

    fun route(target: Int?) = command { p, now ->
        if (target == null) p.returnHome()
        else if (target == p.stage && !p.finished && !p.playing && p.checkpoint == null) Battle.toggle(p, now)
        else {
            val replay = p.replay(target)
            if (replay == p) p else Battle.toggle(replay, now)
        }
    }

    fun toggle() = command { p, now -> Battle.toggle(p, now) }

    private fun command(change: (Progress, Long) -> Progress) {
        if (busy) return
        busy = true
        scope.launch {
            try { sync(true, change) } finally { busy = false }
        }
    }

    private suspend fun sync(force: Boolean = false, change: ((Progress, Long) -> Progress)? = null) {
        lock.withLock {
            try {
                val old = progress ?: saves.load() ?: Progress()
                val now = System.currentTimeMillis()
                val result = Battle.advance(old, now)
                val next = change?.invoke(result.state, now) ?: result.state
                if (force || now - lastWrite >= 5000 || next.kills != old.kills || next.playing != old.playing) {
                    saves.save(next)
                    lastWrite = now
                }
                if (old.checkpoint != next.checkpoint) summary = ""
                else if (old.playing && now - old.stamp >= 10000) {
                    summary = "Selama pergi · " + (next.kills-old.kills) + " musuh   +" +
                        (next.coins-old.coins) + " koin   +" + (next.xp-old.xp) + " XP   +" +
                        (next.loot-old.loot) + " pelat"
                }
                if (old.stamp != next.stamp || change != null) hit = result.hit
                progress = next
                message = ""
                CapsuleService.update(next)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = "Gagal mengakses progres lokal. Coba lagi."
            }
        }
    }
}
