package id.relneon.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

// Figma https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-77
@Composable
fun RouteScreen(p: Progress, close: () -> Unit) {
    var region by rememberSaveable { mutableIntStateOf(-1) }
    var selected by rememberSaveable { mutableIntStateOf(p.stage) }
    val back = { if (region < 0) close() else region = -1 }
    BackHandler(onBack = back)
    val type = MaterialTheme.typography
    val accent = Color(0xFF97400E)
    val pad = Modifier.padding(horizontal = 20.dp)
    Column(Modifier.safeDrawingPadding()) {
        Row(pad.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = back) { Text("Kembali") }
            Spacer(Modifier.weight(1f))
            Text("${p.coins} koin", style = type.labelLarge)
        }
        Text("JARINGAN KERETA    /    ${p.cleared} DARI 300", pad.padding(top = 8.dp),
            color = accent, style = type.labelMedium)
        Text(if (region < 0) "Pilih rute" else p.copy(stage = region*100+1).location,
            pad.padding(top = 4.dp, bottom = 16.dp), style = type.headlineLarge)
        if (region < 0) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                listOf(R.drawable.manggarai,R.drawable.arena_bg1,R.drawable.arena_bg2).forEachIndexed { i, art ->
                    val start = i*100+1
                    val open = p.stage >= start
                    val done = (p.cleared-start+1).coerceIn(0,100)
                    Column(Modifier.clickable(enabled = open) {
                        selected = minOf(p.stage,start+99)
                        region = i
                    }) {
                        Image(painterResource(art), null, Modifier.fillMaxWidth().height(104.dp),
                            contentScale = ContentScale.Crop, alpha = if (open) 1f else .55f)
                        Row(pad.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(p.copy(stage = start).location, style = type.titleMedium)
                                Text(if (open) "$done dari 100 tahap selesai" else "Selesaikan tahap ${start-1}",
                                    style = type.bodyMedium)
                            }
                            Text(if (!open) "Terkunci" else if (done == 100) "Ulang" else "Lihat",
                                color = if (open) accent else Color.DarkGray, style = type.labelLarge)
                        }
                    }
                }
            }
        } else {
            val target = p.copy(stage = selected, wave = 1)
            val replay = selected <= p.cleared
            val start = region*100+1
            val end = minOf(start+99,p.stage)
            Column(pad.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Tahap $selected", style = type.headlineMedium)
                Text(if (target.boss) "Bos   ·   ${target.opponent}" else "3 gelombang   ·   ${target.opponent}, ${target.copy(wave=2).opponent}, ${target.copy(wave=3).opponent}")
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(enabled = selected > start, onClick = { selected-- }) { Text("Sebelumnya") }
                    TextButton(enabled = selected < end, onClick = { selected++ }) { Text("Berikutnya") }
                }
                if (start < end) {
                    Slider(value = selected.toFloat(), onValueChange = { selected = (it+.5f).toInt().coerceIn(start,end) },
                        valueRange = start.toFloat()..end.toFloat(), steps = end-start-1)
                }
                Text("Tahap terbuka   ·   $start sampai $end")
                val bosses = (start+9..end step 10).toList()
                if (bosses.isNotEmpty()) {
                    Text("Langsung ke bos", style = type.titleMedium)
                    Row(Modifier.horizontalScroll(rememberScrollState())) {
                        bosses.forEach { stage ->
                            TextButton(onClick = { selected = stage }) { Text(stage.toString()) }
                        }
                    }
                }
                Text(if (replay) "Ulang satu tahap untuk mendapat hadiah. Bekal tetap terpakai. Duel utama tersimpan di tahap ${p.stage}."
                    else if (p.hp == 0) "Coba lagi dengan HP penuh."
                    else "Gelombang ${p.wave}   ·   ${p.courier.label}   ·   HP ${p.hp}/${p.maxHp}")
            }
            Button(onClick = { GameSession.route(selected); close() }, enabled = !GameSession.busy,
                modifier = pad.fillMaxWidth().padding(vertical = 14.dp).heightIn(min = 54.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF762E), contentColor = Color.Black)) {
                Text(if (replay) "Ulang tahap $selected" else "Mulai tahap $selected")
            }
        }
    }
}
