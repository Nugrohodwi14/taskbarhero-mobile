package id.relneon.game

import android.app.*
import android.content.*
import android.content.res.Configuration
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.*
import android.widget.*
import androidx.compose.runtime.*

class CapsuleService : Service() {
    companion object {
        private var active: CapsuleService? = null
        private var visible = false
        private var progress = Progress()
        var running by mutableStateOf(false)
            private set
        var error by mutableStateOf<String?>(null)
            private set

        fun inGame(value: Boolean) {
            visible = value
            refresh()
        }
        fun update(saved: Progress) {
            progress = saved
            refresh()
        }
        fun refresh() { active?.render() }
    }

    private val wm by lazy { getSystemService(WindowManager::class.java) }
    private val prefs by lazy { getSharedPreferences("capsule", 0) }
    private val atlas by lazy { BitmapFactory.decodeResource(resources, R.drawable.couriers) }
    private var panel: LinearLayout? = null
    private var expanded = false
    private val open by lazy {
        Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }
    private fun dp(v: Int) = (resources.displayMetrics.density * v).toInt()
    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "stop") {
            stopSelf()
            return START_NOT_STICKY
        }
        error = null
        val channel = "courier"
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(channel, "Mode kapsul", NotificationManager.IMPORTANCE_LOW))
        val stop = PendingIntent.getService(this, 1,
            Intent(this, CapsuleService::class.java).setAction("stop"), PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(this, channel)
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle("Rel Neon · Mode kapsul")
            .setContentText("Kurir terlihat saat kamu meninggalkan game.")
            .setOngoing(true)
            .setContentIntent(PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_IMMUTABLE))
            .addAction(Notification.Action.Builder(null as android.graphics.drawable.Icon?, "Hentikan", stop).build())
            .build()
        try {
            startForeground(7, notification)
            active = this
            running = true
            render()
        } catch (_: SecurityException) {
            fail()
        }
        return START_NOT_STICKY
    }

    private fun fail() {
        error = "Kapsul tidak tersedia. Periksa izin tampil di atas aplikasi lain."
        stopSelf()
    }

    private fun clearPanel() {
        panel?.let { if (it.isAttachedToWindow) wm.removeViewImmediate(it) }
        panel = null
    }

    override fun onDestroy() {
        active = null
        running = false
        clearPanel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        render()
    }

    private fun render() {
        clearPanel()
        if (!Settings.canDrawOverlays(this)) return fail()
        if (visible) {
            expanded = false
            return
        }
        val large = prefs.getBoolean("large", false)
        val metrics = resources.displayMetrics
        val width = minOf(metrics.widthPixels - dp(12), dp(if (expanded) 328 else if (large) 234 else 180))
        val height = dp(if (expanded) 156 else if (large) 64 else 48)
        val params = WindowManager.LayoutParams(width, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            title = "Rel Neon Capsule"
        }
        val area = CapsuleArea(metrics.widthPixels, metrics.heightPixels, width, height, dp(54))
        params.x = area.left(prefs.getFloat("x", .5f))
        params.y = area.top(prefs.getFloat("y", 0f))
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                setColor(Color.rgb(28,31,30))
                cornerRadius = dp(if (expanded) 22 else 34).toFloat()
            }
            clipToOutline = true
        }
        val preview = object : View(this) {
            val paint = Paint(Paint.FILTER_BITMAP_FLAG)
            val source = Rect()
            val target = RectF()
            override fun onDraw(canvas: Canvas) {
                val width = this.width
                val height = this.height
                val phase = (android.os.SystemClock.uptimeMillis() % 1600) / 1600f
                val side = height * .91f
                fun sprite(index: Int, left: Float, top: Float) {
                    val w = atlas.width / 4
                    val h = atlas.height / 4
                    val x = index % 4 * w
                    val y = index / 4 * h
                    source.set(x, y, x+w, y+h)
                    target.set(left,top,left+side,top+side)
                    canvas.drawBitmap(atlas, source, target, paint)
                }
                sprite(progress.courier.ordinal, width*.07f, height*.03f)
                sprite(5, width*.93f-side, height*.04f + height*.06f*kotlin.math.sin(phase*6.283f))
                paint.color = Color.rgb(255,140,58)
                canvas.drawCircle(width*(.34f+.32f*phase), height*.52f, dp(3).toFloat(), paint)
                if (isShown && display?.state == Display.STATE_ON) postInvalidateDelayed(83)
            }

            override fun onWindowVisibilityChanged(visibility: Int) {
                super.onWindowVisibilityChanged(visibility)
                if (visibility == VISIBLE) invalidate()
            }
        }
        preview.contentDescription = if (expanded) "Ciutkan kapsul" else "Buka kapsul"
        preview.setOnClickListener { expanded = !expanded; render() }
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        var dx = 0f
        var dy = 0f
        var x0 = 0
        var y0 = 0
        var dragged = false
        preview.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dx = event.rawX
                    dy = event.rawY
                    x0 = params.x
                    y0 = params.y
                    dragged = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val x = (event.rawX-dx).toInt()
                    val y = (event.rawY-dy).toInt()
                    if (kotlin.math.abs(x)>slop || kotlin.math.abs(y)>slop) dragged = true
                    if (dragged) {
                        params.x = (x0+x).coerceIn(0, area.maxX)
                        params.y = (y0+y).coerceIn(0, area.maxY)
                        wm.updateViewLayout(root, params)
                    }
                }
                MotionEvent.ACTION_UP -> if (dragged) {
                    prefs.edit().putFloat("x", params.x.toFloat()/area.maxX.coerceAtLeast(1))
                        .putFloat("y", params.y.toFloat()/area.maxY.coerceAtLeast(1)).apply()
                } else v.performClick()
            }
            true
        }
        root.addView(preview, LinearLayout.LayoutParams(-1,0,1f))
        if (expanded) {
            root.addView(TextView(this).apply {
                text = progress.courier.label + "   ·   Tahap " + progress.stage + "   ·   " + progress.coins + " koin"
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                textSize = 14f
            }, -1, dp(28))
            val actions = LinearLayout(this)
            fun action(label: String, color: Int, block: () -> Unit) {
                actions.addView(TextView(this).apply {
                    text = label
                    gravity = Gravity.CENTER
                    setTextColor(color)
                    textSize = 15f
                    setOnClickListener { block() }
                }, LinearLayout.LayoutParams(0,-1,1f))
            }
            action("Buka game", Color.rgb(255,147,78)) { startActivity(open) }
            action("Hentikan", Color.WHITE) { stopSelf() }
            root.addView(actions, -1, dp(52))
        }
        try {
            wm.addView(root, params)
            panel = root
        } catch (_: WindowManager.BadTokenException) { fail() }
          catch (_: SecurityException) { fail() }
    }
}
