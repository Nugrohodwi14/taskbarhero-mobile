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
    private var leftAt: Departure? = null
    var report by mutableStateOf<Report?>(null)
    var busy by mutableStateOf(false)
        private set

    fun init(context: Context) {
        if (::saves.isInitialized) return
        saves = Room.databaseBuilder(context.applicationContext, GameDatabase::class.java, "rel-neon.db")
            .addMigrations(battleMigration, bagMigration, routeMigration, reportMigration).build().saves()
    }

    fun activity(value: Boolean) {
        if (!value && foreground) leftAt = progress?.takeIf { it.playing }?.snapshot()
        foreground = value
        if (value && leftAt != null) scope.launch { sync() }
        schedule()
    }
    fun capsule(value: Boolean) { overlay = value; schedule() }

    private fun schedule() {
        if (!foreground && !overlay) {
            if (loop == null) return
            loop?.cancel()
            loop = null
            scope.launch { sync(force = true) }
            return
        }
        if (loop?.isActive == true) return
        loop = scope.launch(start = CoroutineStart.LAZY) {
            while (isActive) {
                val wait = nextDelay(progress, System.currentTimeMillis(), message.isNotEmpty()) ?: break
                if (wait > 0) delay(wait)
                if (progress?.playing != false || message.isNotEmpty()) sync()
            }
        }
        loop?.start()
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
            try { sync(true, change) } finally {
                busy = false
                if (foreground || overlay) {
                    loop?.cancel()
                    loop = null
                    schedule()
                }
            }
        }
    }

    private suspend fun sync(force: Boolean = false, change: ((Progress, Long) -> Progress)? = null) {
        lock.withLock {
            try {
                val old = progress ?: saves.load() ?: Progress()
                val now = System.currentTimeMillis()
                val result = if (old.playing && now - old.stamp > 5000L)
                    withContext(Dispatchers.Default) { Battle.advance(old, now) }
                else Battle.advance(old, now)
                val next = (change?.invoke(result.state, now) ?: result.state).recordDeparture(old)
                if (requiresSave(old, next, force, now - lastWrite)) {
                    saves.save(next)
                    lastWrite = now
                }
                if (foreground) {
                    if (progress != null && leftAt == null && report == null && change == null &&
                        now - old.stamp in 1..old.stepMillis*2) result.hit?.let { GameAudio.combat(it, next) }
                    val coldStart = if (progress == null && old.playing)
                        old.snapshot().copy(stamp = maxOf(old.stamp, now - Battle.MAX_GAP)) else null
                    val away = awayReport(leftAt ?: coldStart, result.state)
                    leftAt = null
                    if (away != null) report = away
                    else if (old.playing && !result.state.playing && change == null)
                        report = Report(next.departure ?: old.snapshot(), next)
                }
                if (old.stamp != next.stamp || change != null) hit = result.hit
                if (progress != next) {
                    progress = next
                    CapsuleService.update(next)
                }
                message = ""
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = "Gagal mengakses progres lokal. Coba lagi."
            }
        }
    }
}
