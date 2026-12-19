package id.relneon.game

import android.content.Context
import android.graphics.*
import android.view.View
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

class Arena(context: Context, private val mini: Boolean) : View(context) {
    private val brush = Paint(Paint.FILTER_BITMAP_FLAG)
    private val src = Rect()
    private val dst = RectF()
    private fun decode(id: Int) = BitmapFactory.decodeResource(resources, id,
        BitmapFactory.Options().apply { inSampleSize = if (mini) 4 else 2 })
    private val people = decode(R.drawable.couriers)
    private var sky: Bitmap? = null
    private var foes: Bitmap? = null
    private var region = -1
    private var state = Progress()

    fun bind(p: Progress) {
        if (p.region != region) {
            region = p.region
            foes = decode(listOf(R.drawable.arena_manggarai, R.drawable.arena_priok, R.drawable.arena_kuningan)[region])
            if (!mini) sky = decode(listOf(R.drawable.manggarai, R.drawable.arena_bg1, R.drawable.arena_bg2)[region])
        }
        state = p
        invalidate()
    }

    private fun drawCell(canvas: Canvas, sheet: Bitmap, index: Int, columns: Int, rows: Int,
                         x: Float, base: Float, side: Float) {
        val w = sheet.width / columns
        val h = sheet.height / rows
        val left = index % columns * w
        val top = index / columns * h
        src.set(left, top, left+w, top+h)
        dst.set(x, base-side, x+side, base)
        canvas.drawBitmap(sheet, src, dst, brush)
    }

    override fun onDraw(canvas: Canvas) {
        val p = state
        val w = width.toFloat()
        val h = height.toFloat()
        dst.set(0f,0f,w,h)
        sky?.let { canvas.drawBitmap(it, null, dst, brush) }
        val side = if (mini) h*.83f else w*.21f
        val base = h*.93f
        val fraction = if (p.playing) ((System.currentTimeMillis()-p.stamp)/500f).coerceIn(0f,1f) else 0f
        val reach = if (p.courier == Courier.KILAT || p.courier == Courier.BARA) .32f else .09f
        val travel = ((p.turn + fraction)/2f).coerceAtMost(1f)
        val strike = if (p.turn >= 2) kotlin.math.sin(fraction*3.14159f) else 0f
        val heroX = w*(.06f + reach*travel + .04f*strike)
        val size = if (p.boss && !mini) w*.37f else side
        val foeX = w*.94f - size
        drawCell(canvas, people, p.courier.ordinal, 4,4,heroX,base,side)
        if (p.finished) return
        if (p.boss) drawCell(canvas,people,8+region,4,4,foeX,base,size)
        else foes?.let { drawCell(canvas,it,p.sprite,5,2,foeX,base,size) }
        if (p.playing && p.turn >= 2) {
            brush.color = if (GameSession.hit?.special == true) Color.WHITE else Color.rgb(255,116,24)
            val x = heroX + side*.8f
            canvas.drawCircle(x + (foeX-x)*fraction,base-side*.5f,side*.065f,brush)
        }
        if (mini) {
            brush.color = Color.rgb(134,207,172)
            canvas.drawRect(w*.3f, h*.1f,w*(.3f+.16f*p.hp/p.maxHp),h*.16f,brush)
            brush.color = Color.rgb(255,132,75)
            canvas.drawRect(w*.54f,h*.1f,w*(.54f+.16f*p.enemyHp/p.enemyMax),h*.16f,brush)
        }
        if (p.playing && isShown) postInvalidateDelayed(if (mini) 83 else 41)
    }
}

@Composable
fun BattleScreen(p: Progress) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(p.location + "  ·  Tahap " + p.stage, style = MaterialTheme.typography.titleLarge)
        Text(p.courier.label + "  Lv. " + p.level + "  ·  HP " + p.hp + "/" + p.maxHp)
        LinearProgressIndicator(progress = { p.hp.toFloat()/p.maxHp }, modifier = Modifier.fillMaxWidth())
        if (!p.finished) {
            Text(p.opponent + (if (p.boss) "  ·  Bos" else "  ·  Gelombang " + p.wave + "/3") +
                "  ·  " + p.enemyHp + "/" + p.enemyMax)
            LinearProgressIndicator(progress = { p.enemyHp.toFloat()/p.enemyMax }, modifier = Modifier.fillMaxWidth())
        }
    }
    AndroidView(factory = { Arena(it,false) }, update = { it.bind(p) },
        modifier = Modifier.fillMaxWidth().aspectRatio(1.5f))
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        val hit = GameSession.hit
        Text(when {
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
        if (GameSession.summary.isNotEmpty()) {
            Text(GameSession.summary)
            TextButton(onClick = { GameSession.summary = "" }) { Text("Tutup ringkasan") }
        }
        if (GameSession.message.isNotEmpty()) Text(GameSession.message)
        if (!p.finished) Button(onClick = { GameSession.toggle() }, enabled = !GameSession.busy,
            modifier = Modifier.fillMaxWidth()) {
            Text(when {
                p.playing -> "Jeda"
                p.hp == 0 -> "Coba lagi"
                p.stamp == 0L -> "Mulai pengiriman"
                else -> "Lanjutkan"
            })
        }
    }
}
