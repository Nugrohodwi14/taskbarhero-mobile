package id.relneon.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private fun duration(seconds: Long) = when {
    seconds >= 3600 -> "${seconds/3600} jam ${seconds/60%60} menit"
    seconds >= 60 -> "${seconds/60} menit ${seconds%60} detik"
    else -> "$seconds detik"
}

// Figma 07-hasil and 09-kapsul. Keep this snapshot stable while the duel continues.
@Composable
fun ReportScreen(report: Report, close: () -> Unit, retry: () -> Unit) {
    BackHandler(onBack = close)
    val p = report.end
    val type = MaterialTheme.typography
    val atlas = ImageBitmap.imageResource(R.drawable.items)
    val pad = Modifier.padding(horizontal = 20.dp)
    Column(Modifier.safeDrawingPadding()) {
        Row(pad.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = close) { Text("Kembali") }
            Spacer(Modifier.weight(1f))
            ItemIcon(atlas,15,24.dp)
            Text("  ${p.coins} koin")
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            val label = if (report.away) "SELAMA PERGI" else "PENGIRIMAN"
            Text("$label    /    TAHAP ${report.start.stage} – ${p.stage}", pad.padding(top = 12.dp),
                style = type.labelMedium, color = Color(0xFF904016))
            Text(report.title, pad.padding(top = 4.dp, bottom = 16.dp), style = type.headlineLarge)
            AndroidView(factory = { Arena(it,false) }, update = { it.bind(p.copy(playing = false)) },
                modifier = Modifier.fillMaxWidth().aspectRatio(2.15f))
            Column(pad.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(duration(report.seconds) + "   ·   ${report.kills} musuh   ·   ${report.stages} tahap selesai",
                    style = type.titleMedium)
                for (stage in report.unlocked) {
                    val boss = p.copy(stage = stage + 9)
                    Text("${boss.location} terbuka", color = Color(0xFF347466), style = type.titleMedium)
                    Text("Bos berikutnya   ·   ${boss.opponent} di tahap ${boss.stage}")
                }
                if (p.hp == 0) {
                    Text("${p.opponent} tersisa ${p.enemyHp} dari ${p.enemyMax} HP")
                    LinearProgressIndicator(progress = { p.enemyHp.toFloat()/p.enemyMax },
                        modifier = Modifier.fillMaxWidth(), color = Color(0xFFB84C28))
                    Text("Coba lagi dari awal tahap ${p.stage} dengan HP penuh.")
                }
                Text("Hadiah sudah tersimpan.", style = type.bodyMedium)
                RewardLine(atlas,15,"Koin",report.coins)
                RewardLine(atlas,null,"Pengalaman",report.xp.toLong())
                report.materials.forEachIndexed { i, count ->
                    if (count > 0) RewardLine(atlas,4+i,listOf("Pelat baja","Kawat","Cip","Sekring")[i],count.toLong())
                }
                if (report.supplies.any { it != 0 }) {
                    Text("Perubahan stok bekal", style = type.titleMedium)
                    report.supplies.forEachIndexed { i, count ->
                        if (count != 0) RewardLine(atlas,i,Supply.values()[i].title,count.toLong())
                    }
                }
            }
        }
        Button(onClick = if (p.hp == 0) retry else close, enabled = !GameSession.busy,
            modifier = pad.fillMaxWidth().padding(vertical = 12.dp).heightIn(min = 54.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF762E), contentColor = Color.Black)) {
            Text(when {
                p.hp == 0 -> "Coba lagi"
                p.playing -> "Kembali ke duel"
                else -> "Tutup laporan"
            })
        }
    }
}

@Composable
private fun RewardLine(atlas: ImageBitmap, icon: Int?, label: String, value: Long) {
    HorizontalDivider(color = Color(0xFFDADBD6))
    Row(Modifier.fillMaxWidth().heightIn(min = 38.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) ItemIcon(atlas,icon,32.dp)
        Text(label,Modifier.weight(1f).padding(start = if (icon == null) 0.dp else 12.dp))
        Text(if (value > 0) "+$value" else value.toString(),style = MaterialTheme.typography.titleMedium)
    }
}
