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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.*

@Composable
internal fun ItemIcon(atlas: ImageBitmap, index: Int, side: Dp = 40.dp) {
    Canvas(Modifier.size(side)) {
        val cell = atlas.width / 4
        val px = size.width.toInt()
        drawImage(atlas, IntOffset(index%4*cell,index/4*cell), IntSize(cell,cell),
            IntOffset.Zero, IntSize(px,px))
    }
}

@Composable
fun BagScreen(p: Progress, close: () -> Unit) {
    BackHandler(onBack = close)
    val atlas = ImageBitmap.imageResource(R.drawable.items)
    val type = MaterialTheme.typography
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableStateOf<Gear?>(null) }
    Column(Modifier.safeDrawingPadding().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = close) { Text("Kembali") }
            Spacer(Modifier.weight(1f))
            ItemIcon(atlas,15,24.dp)
            Text("  ${p.coins} koin")
        }
        Text("Tas ${p.courier.label}", style = type.headlineLarge)
        Text("Serang ${p.attack}    HP ${p.maxHp}    Tahan ${p.defense}    Tempo +${p.speed}%",
            Modifier.padding(vertical = 12.dp), style = type.bodyMedium)
        TabRow(tab, containerColor = Color.Transparent) {
            listOf("Peralatan","Bekal","Bahan").forEachIndexed { i, label ->
                Tab(tab == i, onClick = { tab = i }, text = { Text(label) })
            }
        }
        if (GameSession.message.isNotEmpty()) Text(GameSession.message, color = MaterialTheme.colorScheme.error)
        key(tab) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 12.dp)) {
                when (tab) {
                    0 -> Gear.values().forEach { gear ->
                        if (gear == Gear.SHOCK) Text("Modul   ·   pilih satu", Modifier.padding(vertical = 12.dp), style = type.titleMedium)
                        Row(Modifier.fillMaxWidth().clickable { selected = gear }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            ItemIcon(atlas,8+gear.ordinal)
                            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                Text("${gear.title}  +${gear.rank(p)}", style = type.titleMedium)
                                Text("${gear.stat}  +${gear.amount*(1+gear.rank(p))}", style = type.bodyMedium)
                            }
                            Text(if (gear.worn(p)) "Terpasang" else "Atur", color = if (gear.worn(p)) Color(0xFF347466) else MaterialTheme.colorScheme.primary)
                        }
                        HorizontalDivider(color = Color(0xFFDADBD6))
                    }
                    1 -> {
                        Text("Pilih satu bekal. Pilihan berlaku tiap tahap selama stok tersedia.", style = type.bodyMedium)
                        Supply.values().forEach { item ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                ItemIcon(atlas,item.ordinal)
                                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                    Text("${item.title}  ×${item.stock(p)}", style = type.titleMedium)
                                    Text(item.effect, style = type.bodySmall)
                                }
                                TextButton(enabled = !GameSession.busy && p.activated == 0 && item.stock(p)>0,
                                    onClick = { GameSession.inventory(item::select) }) {
                                    Text(when (item.id) {
                                        p.activated -> "Terpakai"
                                        p.provision -> "Batal"
                                        else -> "Bawa"
                                    })
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                    else -> listOf("Pelat baja" to p.loot, "Kawat" to p.wire, "Cip" to p.chip, "Sekring" to p.fuse).forEachIndexed { i, pair ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            ItemIcon(atlas,4+i)
                            Text(pair.first, Modifier.weight(1f).padding(start = 14.dp), style = type.titleMedium)
                            Text("×${pair.second}")
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
    selected?.let { gear ->
        val next = gear.toggle(p)
        val costs = gear.costs(p)
        val maxed = gear.rank(p) >= 5
        AlertDialog(onDismissRequest = { selected = null }, containerColor = Color(0xFFFAFAF8),
            shape = RoundedCornerShape(16.dp),
            title = { Text("${gear.title}  +${gear.rank(p)}") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ItemIcon(atlas,8+gear.ordinal,64.dp)
                    Text(if (gear.worn(p)) "Jika dilepas" else "Jika dipasang", style = type.titleMedium)
                    for ((name, pair) in listOf("Serang" to (p.attack to next.attack), "HP maks." to (p.maxHp to next.maxHp),
                        "Tahan" to (p.defense to next.defense), "Tempo %" to (p.speed to next.speed))) {
                        if (pair.first != pair.second) Text("$name    ${pair.first} → ${pair.second}")
                    }
                    HorizontalDivider()
                    if (maxed) Text("Level maksimal") else {
                        Text("Peningkatan   ·   ${gear.stat} +${gear.amount}", style = type.titleMedium)
                        costs.forEach {
                            Text("${it.need} ${it.name}" + if (it.missing > 0) "   ·   kurang ${it.missing}" else "   ·   cukup")
                        }
                    }
                }
            },
            dismissButton = { TextButton(enabled = !GameSession.busy && !maxed && costs.all { it.missing == 0 },
                onClick = { GameSession.inventory(gear::upgrade) }) { Text("Tingkatkan") } },
            confirmButton = { Button(enabled = !GameSession.busy, onClick = {
                GameSession.inventory(gear::toggle)
                selected = null
            }) { Text(if (gear.worn(p)) "Lepas" else "Pasang") } })
    }
}
