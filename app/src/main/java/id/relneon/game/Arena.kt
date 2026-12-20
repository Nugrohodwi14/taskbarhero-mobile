package id.relneon.game

import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.view.View
import android.util.LruCache
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

import kotlin.math.*

/** One renderer for the arena and the compact service window. No combat writes. */
class Arena(context: Context, private val mini: Boolean) : View(context) {
    private val prefs = context.getSharedPreferences("capsule", 0)
    private var saver = false
    private var effectsOn = true
    private var turnMillis = Battle.STEP
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val from = Rect()
    private val to = RectF()
    private val step = if (mini) 4 else 2
    // All sheets are nodpi. Cache by resource and sample size across panel rebuilds.
    private companion object {
        val sheets = object : LruCache<Long, Bitmap>(
            minOf(Runtime.getRuntime().maxMemory() / 12, 12L * 1024 * 1024).toInt()
        ) {
            override fun sizeOf(key: Long, value: Bitmap) = value.allocationByteCount
        }
    }

    private fun sheet(id: Int): Bitmap {
        val key = id.toLong() * 8 + step
        return sheets.get(key) ?: BitmapFactory.decodeResource(resources, id,
            BitmapFactory.Options().apply { inSampleSize = step }).also { sheets.put(key, it) }
    }

    private val run = sheet(R.drawable.motion_run)
    private val down by lazy { sheet(R.drawable.motion_down) }
    private val bosses by lazy { sheet(R.drawable.motion_boss) }
    private lateinit var idle: Bitmap
    private lateinit var attack: Bitmap
    private lateinit var idleBounds: IntArray
    private lateinit var attackBounds: IntArray
    private var sky: Bitmap? = null
    private var region = -1
    private var state = Progress()
    private var event: Hit? = null
    private var clock = 0L
    private var offset = 0f
    private var last = 0L
    private val amber = Color.rgb(255, 147, 42)
    private val jade = Color.rgb(102, 230, 179)
    private val coral = Color.rgb(255, 101, 61)
    private val flash = PorterDuffColorFilter(Color.argb(156,255,236,191), PorterDuff.Mode.SRC_ATOP)

    fun bind(p: Progress) {
        saver = prefs.getBoolean("saver",false)
        effectsOn = prefs.getBoolean("visual",true)
        turnMillis = p.stepMillis
        if (region < 0 || state.stamp != p.stamp || state.playing != p.playing) {
            clock = SystemClock.uptimeMillis() - (System.currentTimeMillis() - p.stamp).coerceIn(0, 1000)
            event = if (p.playing || p.hp == 0 || p.finished) GameSession.hit else null
        }
        state = p
        loadRegion(event?.defeated?.region ?: p.region)
        invalidate()
    }

    private fun loadRegion(next: Int) {
        if (next == region) return
        region = next
        idle = sheet(listOf(R.drawable.arena_manggarai, R.drawable.arena_priok, R.drawable.arena_kuningan)[next])
        idleBounds = listOf(Frames.arenaManggarai, Frames.arenaPriok, Frames.arenaKuningan)[next]
        attack = sheet(listOf(R.drawable.motion_depo, R.drawable.motion_port, R.drawable.motion_tower)[next])
        attackBounds = listOf(Frames.motionDepo, Frames.motionPort, Frames.motionTower)[next]
        if (!mini) sky = sheet(listOf(R.drawable.manggarai, R.drawable.arena_bg1, R.drawable.arena_bg2)[next])
    }

    private fun drawPose(c: Canvas, image: Bitmap, cells: IntArray, id: Int, x: Float, floor: Float,
                     scale: Float, lit: Boolean = false, opacity: Int = 255) {
        val i = id * 4
        from.set(cells[i]/step, cells[i+1]/step,
            min(image.width,(cells[i+2]+step-1)/step), min(image.height,(cells[i+3]+step-1)/step))
        val half = from.width() * scale * step / 2
        to.set(x-half, floor-from.height()*scale*step, x+half, floor)
        ink.colorFilter = if (lit && effectsOn) flash else null
        ink.alpha = opacity
        c.drawBitmap(image, from, to, ink)
        ink.alpha = 255
        ink.colorFilter = null
    }

    private fun background(c: Canvas, w: Float, h: Float, elapsed: Float) {
        val image = sky ?: return
        if (state.playing && !saver && effectsOn) offset += elapsed
        val x = w * (.05f + .045f * sin(offset*.33f))
        to.set(-x,0f,w*1.1f-x,h)
        c.drawBitmap(image,null,to,ink)
        ink.color = Color.rgb(71,69,64)
        c.drawRect(0f,h*.944f,w,h,ink)
        val interval = w*.24f
        ink.color = Color.rgb(140,131,114)
        for (i in 0..5) {
            val mark = i*interval - (offset*w*.13f)%interval
            c.drawRect(mark,h*.955f,mark+w*.097f,h*.97f,ink)
        }
    }

    override fun onDraw(canvas: Canvas) {
        if (region < 0) return
        val now = SystemClock.uptimeMillis()
        val ms = (now-clock).coerceAtLeast(0) * Battle.STEP / turnMillis
        val hit = event
        val dead = hit?.defeated
        val p = dead ?: state
        val w = width.toFloat()
        val h = height.toFloat()
        val unit = if (mini) min(h*.70f,w*.21f) else w*.17f
        val floor = h*(if (mini) .90f else .875f)
        val pulse = if (saver || !effectsOn) 0f else sin(now*.005f)
        background(canvas,w,h,min(64L,now-last)/1000f)
        last = now
        val pose = Motion.courier(state,hit,ms)
        val air = if (p.boss) region == 2 else when (region) {
            0 -> p.sprite == 0 || p.sprite == 4
            1 -> p.sprite == 0 || p.sprite == 1
            else -> p.sprite == 3 || p.sprite == 6 || p.sprite == 8
        }
        val size = if (p.boss) unit * (if (mini) 1.11f else 1.85f) else unit
        val recoil = hit != null && ms in Motion.IMPACT until 245
        val firing = hit != null && (hit.received > 0 || hit.special && p.courier == Courier.BARA) && ms in 250 until 450
        val ex = w*.93f-size*.5f + when { recoil -> unit*.1f; firing -> -unit*.14f; else -> 0f }
        val ey = floor - if (air && (dead == null || ms < 210)) unit*(if (mini) .08f else .24f) + unit*.05f*pulse else 0f
        val close = p.courier == Courier.KILAT || p.courier == Courier.BARA
        val approach = if (hit != null || state.finished) 1f else
            ((p.turn + if (state.playing) ms.coerceAtMost(500)/500f else 0f)/2f).coerceAtMost(1f)
        val origin = w*.16f
        val reach = if (close) w*.93f-size-unit*.74f else w*.29f
        val hx = origin + (reach-origin)*approach + when (pose) {
            Pose.STRIKE -> if (close) unit*.32f else .02f*unit
            Pose.HURT -> -.13f*unit
            Pose.WINDUP -> -.08f*unit
            else -> 0f
        }
        val lift = when (pose) {
            Pose.LIFT -> .083f
            Pose.READY -> if (mini && !p.playing) 0f else .017f*(1+pulse)
            else -> 0f
        }
        if (!mini) {
            ink.color = 0x50301F16
            canvas.drawOval(hx-unit*.45f,floor-unit*.04f,hx+unit*.45f,floor+unit*.06f,ink)
            if (!state.finished && (dead == null || ms < Motion.EXIT)) canvas.drawOval(ex-size*.45f,floor-unit*.04f,ex+size*.45f,floor+unit*.06f,ink)
        }
        val gone = dead != null && ms >= Motion.EXIT && !state.finished
        if (!gone && !(state.finished && dead == null)) {
            if (p.boss) {
                val col = Motion.boss(hit,ms,p.enemyHp*2 < p.enemyMax)
                drawPose(canvas,bosses,Frames.motionBoss,region*4+col,ex,ey,size/326f,recoil)
            } else {
                val cells = if (firing) attackBounds else idleBounds
                val idx = p.sprite*4
                val span = max(cells[idx+2]-cells[idx],cells[idx+3]-cells[idx+1])
                val fade = if (dead != null) ((450-ms)*255/240).toInt().coerceIn(0,255) else 255
                drawPose(canvas,if (firing) attack else idle,cells,p.sprite,ex,ey,size/span,recoil,fade)
            }
        }
        if (pose.ordinal < 6) {
            drawPose(canvas,run,Frames.motionRun,p.courier.ordinal*6+pose.ordinal,hx,floor-lift*unit,unit/174f)
        } else {
            drawPose(canvas,down,Frames.motionDown,p.courier.ordinal*3+pose.ordinal-6,hx,floor,unit/250f,pose==Pose.HURT)
        }
        if (effectsOn && hit != null && ms < 500) effects(canvas,p,hit,ms,hx,ex,floor,ey-size*.47f,unit)
        if (mini) {
            ink.color = jade
            canvas.drawRect(w*.29f,h*.08f,w*(.29f+.17f*state.hp/state.maxHp),h*.14f,ink)
            ink.color = coral
            canvas.drawRect(w*.54f,h*.08f,w*(.54f+.17f*state.enemyHp/state.enemyMax),h*.14f,ink)
        }
        if (isShown && (state.playing || (hit != null && ms < 750) || (!saver && effectsOn && !mini && state.stamp == 0L)))
            postInvalidateDelayed(frameDelay(mini, saver, state.playing || ms < 750))
    }

    private fun effects(c: Canvas, p: Progress, hit: Hit, ms: Long, hx: Float, ex: Float,
                        floor: Float, ey: Float, u: Float) {
        val y = floor-u*.52f
        val t = ((ms-Motion.IMPACT)/320f).coerceIn(0f,1f)
        ink.strokeWidth = max(2f,u*.036f)
        ink.color = if (hit.special) jade else amber
        if (ms in 85L..265L) {
            ink.style = Paint.Style.STROKE
            if (!hit.special) c.drawLine(hx+u*.21f,y,ex,ey,ink)
            else when (p.courier) {
                Courier.KILAT -> for (i in -1..1)
                    c.drawLine(hx-u*.62f,y+u*.14f*i,ex+u*.35f,ey-u*.24f+u*.09f*i,ink)
                Courier.BARA -> {
                    c.drawArc(hx-u*.54f,y-u*.52f,hx+u*.54f,y+u*.52f,-75f,150f,false,ink)
                    val r = u*(.25f+t)
                    c.drawOval(ex-r,floor-u*.18f,ex+r,floor,ink)
                }
                Courier.BIDIK -> {
                    ink.color = amber
                    c.drawLine(hx,y,ex+u*.5f,ey,ink)
                    c.drawCircle(ex,ey,u*.24f,ink)
                }
                Courier.GEMA -> for (i in 0..2) {
                    val x = hx+(ex-hx)*(.2f+i*.25f+t*.5f)
                    c.drawArc(x-u*.3f,y-u*.48f,x+u*.3f,y+u*.48f,-70f,140f,false,ink)
                }
                Courier.PIJAR -> if (hit.healed > 0) {
                    c.drawLine(hx,y-u*.72f,hx,y-u*.4f,ink)
                    c.drawLine(hx-u*.16f,y-u*.56f,hx+u*.16f,y-u*.56f,ink)
                } else for (i in 0..2) c.drawLine(hx,y-u*.28f*i,ex,ey,ink)
            }
            ink.style = Paint.Style.FILL
        }
        if (ms < Motion.IMPACT) return
        ink.color = amber
        ink.alpha = (255*(1-t)).toInt()
        val count = if (mini) 4 else if (hit.defeated != null) 12 else 6
        for (i in 0 until count) {
            val a = i*2.4f
            val r = u*(.16f+t*(.55f+i%3*.16f))
            c.drawCircle(ex+cos(a)*r,ey+sin(a)*r+u*t*t*.3f,u*.048f,ink)
        }
        ink.alpha = 255
        if (hit.received > 0 && ms in 255L..355L) {
            ink.color = coral
            c.drawLine(ex,ey,hx,y,ink)
        }
        if (mini) return
        ink.textAlign = Paint.Align.CENTER
        ink.isFakeBoldText = true
        ink.textSize = u*(if (hit.critical) .32f else .26f)
        fun label(value: String, x: Float, top: Float, color: Int) {
            val baseline = max(ink.textSize*1.15f,top)
            ink.color = Color.BLACK
            ink.style = Paint.Style.STROKE
            c.drawText(value,x,baseline,ink)
            ink.style = Paint.Style.FILL
            ink.color = color
            c.drawText(value,x,baseline,ink)
        }
        label(if (hit.critical) "${hit.dealt}!" else hit.dealt.toString(),ex,ey-u*(.58f+t*.45f),if (hit.critical) amber else Color.WHITE)
        if (hit.healed > 0) label("+${hit.healed}",hx,y-u*(.85f+t*.4f),jade)
        if (hit.received > 0 && ms >= Motion.COUNTER) label("-${hit.received}",hx,y-u*(.36f+t*.28f),coral)
    }
}

@Composable
fun BattleScreen(p: Progress) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(p.location + "  ·  Tahap " + p.stage, style = MaterialTheme.typography.titleLarge)
        Text(p.courier.label + "  Lv. " + p.level + "  ·  HP " + p.hp + "/" + p.maxHp)
        LinearProgressIndicator(progress = { p.hp.toFloat()/p.maxHp }, modifier = Modifier.fillMaxWidth())
        if (!p.finished) {
            val remaining = if (p.stamp == 0L && p.enemyHp == 0) p.enemyMax else p.enemyHp
            Text(p.opponent + (if (p.boss) "  ·  Bos" else "  ·  Gelombang " + p.wave + "/3") +
                "  ·  " + remaining + "/" + p.enemyMax)
            LinearProgressIndicator(progress = { remaining.toFloat()/p.enemyMax }, modifier = Modifier.fillMaxWidth())
        }
    }
    AndroidView(factory = { Arena(it,false) }, update = { it.bind(p) },
        modifier = Modifier.fillMaxWidth().aspectRatio(1.5f))
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        val hit = GameSession.hit
        Text(when {
            p.finished && p.checkpoint != null -> "Tahap ulang selesai · Hadiah tersimpan"
            p.finished -> "Semua rute selesai!"
            p.hp == 0 -> "Kurir tumbang. Hadiah tetap tersimpan."
            !p.playing -> if (p.stamp == 0L) "Siap berangkat" else "Dijeda"
            p.turn == 0 && p.kills > 0 -> "Target dikalahkan · Hadiah tersimpan"
            hit == null -> "Mendekati target…"
            else -> (if (hit.special) p.courier.move + " · " else "") +
                (if (hit.critical) "Kritis! " else "") + hit.dealt + " damage  /  −" + hit.received + " HP"
        }, style = MaterialTheme.typography.titleMedium)
        Text(p.courier.move + " " + p.charge + "/" + p.limit + "  ·  ATK " + p.attack + "  ·  DEF " + p.defense)
        Text("XP " + p.xp % 100 + "/100   ·   " + p.coins + " koin   ·   " + p.loot + " pelat")
        if (GameSession.message.isNotEmpty()) Text(GameSession.message)
    }
}
