package id.relneon.game

import android.content.Context
import android.media.*
import android.os.Handler
import android.os.Looper

internal object GameAudio {
    private val handler = Handler(Looper.getMainLooper())
    private val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(attributes)
        .setOnAudioFocusChangeListener({ change ->
            focused = change == AudioManager.AUDIOFOCUS_GAIN
            if (!focused) pool?.autoPause() else if (visible) {
                pool?.autoResume()
                playLoop()
            }
        }, handler).build()
    private var manager: AudioManager? = null
    private var pool: SoundPool? = null
    private val samples = mutableMapOf<Int, Int>()
    private val ready = mutableSetOf<Int>()
    private var stream = 0
    private var visible = false
    private var focused = false
    private var music = false
    private var sounds = true

    fun resume(context: Context) {
        manager = context.getSystemService(AudioManager::class.java)
        visible = true
        val prefs = context.getSharedPreferences("capsule", 0)
        configure(context, prefs.getBoolean("music",false), prefs.getBoolean("sounds",true))
    }

    fun configure(context: Context, loop: Boolean, effects: Boolean) {
        music = loop
        sounds = effects
        if (!visible) return
        if (!music && !sounds) {
            release()
            return
        }
        if (pool == null) {
            val player = SoundPool.Builder().setMaxStreams(5).setAudioAttributes(attributes).build()
            pool = player
            player.setOnLoadCompleteListener { source, id, status ->
                if (source === pool && status == 0) {
                    ready.add(id)
                    playLoop()
                }
            }
            for (id in listOf(R.raw.impact,R.raw.skill,R.raw.reward,R.raw.fallen,R.raw.touch))
                samples[id] = player.load(context,id,1)
        }
        if (music) {
            if (!samples.containsKey(R.raw.rails)) samples[R.raw.rails] = pool!!.load(context,R.raw.rails,1)
            if (!focused) focused = manager?.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            playLoop()
        } else if (focused || samples.containsKey(R.raw.rails)) {
            pool?.stop(stream)
            stream = 0
            manager?.abandonAudioFocusRequest(focus)
            focused = false
        }
    }

    private fun playLoop() {
        val id = samples[R.raw.rails] ?: return
        if (visible && focused && music && stream == 0 && id in ready)
            stream = pool?.play(id,.28f,.28f,10,-1,1f) ?: 0
    }

    fun cue(resource: Int) {
        val id = samples[resource] ?: return
        if (!visible || !sounds || (music && !focused) || id !in ready) return
        val volume = if (resource == R.raw.impact) .23f else .5f
        pool?.play(id,volume,volume,1,0,1f)
    }

    fun combat(hit: Hit, end: Progress) {
        val sound = when {
            end.hp == 0 -> R.raw.fallen
            hit.defeated != null && (hit.defeated.boss || hit.defeated.wave == 3) -> R.raw.reward
            hit.special || hit.critical -> R.raw.skill
            else -> R.raw.impact
        }
        handler.postDelayed({ cue(sound) }, Motion.IMPACT * end.stepMillis / Battle.STEP)
    }

    fun pause() {
        visible = false
        release()
    }

    private fun release() {
        handler.removeCallbacksAndMessages(null)
        pool?.release()
        pool = null
        samples.clear()
        ready.clear()
        stream = 0
        manager?.abandonAudioFocusRequest(focus)
        focused = false
    }
}
