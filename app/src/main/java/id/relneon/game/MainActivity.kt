package id.relneon.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        GameAudio.resume(this)
    }

    override fun onPause() {
        GameAudio.pause()
        super.onPause()
    }

    override fun onStart() {
        super.onStart()
        GameSession.init(this)
        GameSession.activity(true)
        CapsuleService.inGame(true)
    }

    override fun onStop() {
        CapsuleService.inGame(false)
        GameSession.activity(false)
        super.onStop()
    }

    private val model = GameSession
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFFAC4000))) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFFFAFAF8)) {
                    CourierScreen(model)
                }
            }
        }
    }
}

// Figma: https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=2-16
@Composable
private fun Sprite(hero: Courier, width: Dp) {
    val atlas = ImageBitmap.imageResource(R.drawable.couriers)
    Canvas(Modifier.size(width)) {
        val w = atlas.width / 4
        val h = atlas.height / 4
        val side = size.width.roundToInt()
        drawImage(atlas, srcOffset = IntOffset(hero.ordinal % 4 * w, hero.ordinal / 4 * h),
            srcSize = IntSize(w, h), dstSize = IntSize(side, side))
    }
}

// Figma: https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-19
@Composable
private fun CourierScreen(model: GameSession) {
    val saved = model.progress
    if (saved == null) {
        Column(Modifier.safeDrawingPadding(), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (model.busy) CircularProgressIndicator() else {
                Text(model.message)
                Button(onClick = { model.persist() }) { Text("Coba lagi") }
            }
        }
        return
    }
    var settings by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    if (settings) {
        SettingsScreen(saved) { settings = false }
        return
    }
    model.report?.let { report ->
        ReportScreen(report, close = { model.report = null }, retry = {
            model.report = null
            if (saved.hp == 0) model.toggle()
        })
        return
    }
    var routes by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    if (routes && !saved.playing && saved.checkpoint == null) {
        RouteScreen(saved) { routes = false }
        return
    }
    var bag by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    if (bag && !saved.playing) {
        BagScreen(saved) { bag = false }
        return
    }
    var hero by remember(saved.courier) { mutableStateOf(saved.courier) }
    Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { settings = true }) { Text("Pengaturan") }
            Spacer(Modifier.weight(1f))
            saved.departure?.let { start ->
                TextButton(onClick = { model.report = Report(start, saved) }) {
                    Text(if (saved.region > (start.stage-1)/100) "Rute terbuka" else "Lihat hasil")
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(when { saved.playing -> "Pengiriman"; saved.stamp > 0 && saved.hp > 0 && !saved.finished -> "Jeda"; else -> "Rel Neon" }, Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
            if (!saved.playing && saved.checkpoint == null) {
                TextButton(onClick = { routes = true }) { Text("Rute") }
                TextButton(onClick = { bag = true }) { Text("Buka tas") }
            }
        }
        saved.checkpoint?.let { home ->
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text("Ulang tahap ${saved.stage}   ·   Rute utama ${home.stage}", style = MaterialTheme.typography.titleMedium)
                Text("+${saved.coins-home.coins} koin   +${saved.xp-home.xp} XP   +${saved.loot-home.loot} pelat")
                if (!saved.playing) OutlinedButton(onClick = { model.route(null) }, enabled = !model.busy,
                    modifier = Modifier.fillMaxWidth()) { Text("Kembali ke rute utama") }
            }
        }
        CapsuleControls(saved)
        if (!saved.finished) Button(
            onClick = { model.toggle() }, enabled = !model.busy,
            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF762E), contentColor = Color.Black)
        ) {
            Text(when {
                saved.playing -> "Jeda"
                saved.hp == 0 -> "Coba lagi"
                saved.stamp == 0L -> "Mulai pengiriman"
                else -> "Lanjutkan"
            })
        }
        if (!saved.playing && saved.stamp > 0 && !saved.finished && saved.hp > 0)
            Text("Duel dan progres offline dijeda.", Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.bodyMedium)
        BattleScreen(saved)
        if (saved.playing || saved.checkpoint != null) return@Column
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
            Courier.values().forEach { item ->
                Column(Modifier.width(70.dp).clickable(enabled = !model.busy) { hero = item },
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Sprite(item, 58.dp)
                    Text(item.label)
                    Spacer(Modifier.padding(top = 6.dp).height(3.dp).width(46.dp)
                        .background(if (item == hero) Color(0xFFEF681E) else Color.Transparent))
                }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(hero.label, style = MaterialTheme.typography.headlineMedium)
            Text("Skill otomatis · " + hero.move)
            HorizontalDivider()
            Text("Kurir aktif · " + saved.courier.label)
            Button(onClick = { model.persist(hero) }, enabled = !model.busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF762E), contentColor = Color.Black)) {
                Text("Pilih " + hero.label)
            }
        }
    }
}
