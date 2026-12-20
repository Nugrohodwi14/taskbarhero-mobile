package id.relneon.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.roundToInt

@Composable
private fun Option(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp)
        .toggleable(checked, role = Role.Switch, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onCheckedChange = null)
    }
    HorizontalDivider(color = Color(0xFFDADBD6))
}

@Composable
fun SettingsScreen(saved: Progress, close: () -> Unit) {
    BackHandler(onBack = close)
    val context = LocalContext.current
    var privacy by remember { mutableStateOf(false) }
    if (privacy) {
        val policy = remember { context.resources.openRawResource(R.raw.privacy).bufferedReader().use { it.readText() } }
        AlertDialog(onDismissRequest = { privacy = false },
            text = { Text(policy, Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = { privacy = false }) { Text("Tutup") } })
    }
    val prefs = remember { context.getSharedPreferences("capsule",0) }
    var music by remember { mutableStateOf(prefs.getBoolean("music",false)) }
    var sounds by remember { mutableStateOf(prefs.getBoolean("sounds",true)) }
    var visual by remember { mutableStateOf(prefs.getBoolean("visual",true)) }
    var saver by remember { mutableStateOf(prefs.getBoolean("saver",false)) }
    var large by remember { mutableStateOf(prefs.getBoolean("large",false)) }
    var y by remember { mutableFloatStateOf(prefs.getFloat("y",0f)) }
    var x by remember { mutableFloatStateOf(prefs.getFloat("x",.5f)) }
    fun audio() {
        prefs.edit().putBoolean("music",music).putBoolean("sounds",sounds).apply()
        GameAudio.configure(context,music,sounds)
        GameAudio.cue(R.raw.touch)
    }
    fun display() {
        prefs.edit().putBoolean("visual",visual).putBoolean("saver",saver)
            .putBoolean("large",large).putFloat("x",x).putFloat("y",y).apply()
        CapsuleService.refresh()
    }
    val type = MaterialTheme.typography
    Column(Modifier.safeDrawingPadding().padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = close) { Text("Kembali") }
            Spacer(Modifier.weight(1f))
            Text("Tersimpan otomatis",style = type.bodySmall, color = Color(0xFF347466))
        }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Text("Pengaturan",style = type.headlineLarge)
            Text("Audio hanya diputar saat game dibuka.",Modifier.padding(vertical = 8.dp),style = type.bodyMedium)
            Option("Musik",music) { music = it; audio() }
            Option("Efek suara",sounds) { sounds = it; audio() }
            Option("Efek visual",visual) { visual = it; display() }
            Option("Hemat baterai",saver) { saver = it; display() }
            if (saver) Text("Animasi lebih jarang diperbarui. Tempo duel tetap sama.",
                Modifier.padding(top = 8.dp),style = type.bodySmall)
            Text("Mode kapsul",Modifier.padding(top = 20.dp),style = type.titleLarge)
            Text("Tampilkan duel di atas aplikasi lain tanpa suara.",Modifier.padding(vertical = 8.dp),style = type.bodyMedium)
            CapsuleControls(saved, detailed = true)
            Option("Kapsul besar",large) { large = it; display() }
            Row(Modifier.padding(vertical = 10.dp),verticalAlignment = Alignment.CenterVertically) {
                Text("Jarak dari atas",Modifier.weight(1f))
                Text("${(y*100).roundToInt()}%")
            }
            val height = if (large) 56.dp else 44.dp
            BoxWithConstraints(Modifier.fillMaxWidth().height(128.dp).background(Color(0xFFEDEEEA)).padding(8.dp)) {
                val width = minOf(maxWidth, if (large) 208.dp else 164.dp)
                AndroidView(factory = { Arena(it,true) }, update = { it.bind(saved) },
                    modifier = Modifier.offset((maxWidth-width)*x,(maxHeight-height)*y)
                        .size(width,height).clip(RoundedCornerShape(50)).background(Color(0xFF212526)))
            }
            Slider(value = y,onValueChange = { y = it },onValueChangeFinished = { display() })
            TextButton(onClick = { x = .5f; y = 0f; display() }) { Text("Atur ulang posisi") }
            HorizontalDivider()
            TextButton(onClick = { privacy = true }) { Text("Kebijakan privasi") }
        }
    }
}
