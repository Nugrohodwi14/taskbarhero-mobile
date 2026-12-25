package id.relneon.game

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.roundToInt

internal enum class DispatchAction { SETTINGS, ROUTE, BAG, SKILL, REPORT, TOGGLE, RETURN }

private val Platform = Color(0xFFF2EEE6)
private val Ticket = Color(0xFFFCF9F2)
private val Edge = Color(0xFFD9D1C4)
private val Graphite = Color(0xFF292D2B)
private val Secondary = Color(0xFF615C53)
private val Rail = Color(0xFF464A44)
private val OnRail = Color(0xFFFDF7EB)
private val MutedOnRail = Color(0xFFDED2BF)
private val Amber = Color(0xFFFFB45E)
private val Health = Color(0xFFF18A76)
private val PanelShape = RoundedCornerShape(16.dp)
private val ControlShape = RoundedCornerShape(12.dp)

@Composable
internal fun DispatchScreen(
    p: Progress,
    hit: Hit?,
    message: String,
    busy: Boolean,
    action: (DispatchAction) -> Unit,
    selectCourier: (Courier) -> Unit,
) {
    val atlas = ImageBitmap.imageResource(R.drawable.couriers)
    val type = MaterialTheme.typography
    val canPrepare = !p.playing && p.checkpoint == null
    val canReturn = !p.playing && p.checkpoint != null
    val primary = when {
        p.finished -> if (canReturn) R.string.dispatch_return else null
        p.playing -> R.string.dispatch_pause
        p.hp == 0 -> R.string.dispatch_retry
        p.stamp == 0L -> R.string.dispatch_start
        else -> R.string.dispatch_resume
    }
    Box(Modifier.fillMaxSize().background(Platform).safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.dispatch_title), Modifier.weight(1f).semantics { heading() },
                        color = Graphite, style = type.headlineMedium)
                    TextButton(onClick = { action(DispatchAction.SETTINGS) }, shape = ControlShape) {
                        Text(stringResource(R.string.dispatch_settings))
                    }
                }
                CourierHud(p, atlas)
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Shortcut(R.string.dispatch_route, Glyph.ROUTE, canPrepare, Modifier.weight(1f)) { action(DispatchAction.ROUTE) }
                    Shortcut(R.string.dispatch_bag, Glyph.BAG, canPrepare, Modifier.weight(1f)) { action(DispatchAction.BAG) }
                    Shortcut(R.string.dispatch_skill, Glyph.SKILL, true, Modifier.weight(1f)) { action(DispatchAction.SKILL) }
                    val reportLabel = if (p.departure?.let { p.region > (it.stage - 1) / 100 } == true)
                        R.string.dispatch_route_unlocked else R.string.dispatch_report
                    Shortcut(reportLabel, Glyph.REPORT, p.departure != null, Modifier.weight(1f)) { action(DispatchAction.REPORT) }
                }
                DispatchArena(p, hit, message)
                if (canReturn && !p.finished) {
                    OutlinedButton(onClick = { action(DispatchAction.RETURN) }, enabled = !busy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = ControlShape) {
                        Text(stringResource(R.string.dispatch_return))
                    }
                }
                CapsuleControls(p, detailed = true)
                if (canPrepare) CourierSelection(p, atlas, busy, selectCourier)
            }
            if (primary != null) {
                HorizontalDivider(color = Edge)
                Button(
                    onClick = { action(if (p.finished) DispatchAction.RETURN else DispatchAction.TOGGLE) },
                    enabled = !busy,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth().heightIn(min = 52.dp),
                    shape = ControlShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Graphite),
                ) { Text(stringResource(primary)) }
            }
        }
    }
}

@Composable
private fun CourierHud(p: Progress, atlas: ImageBitmap) {
    val type = MaterialTheme.typography
    Surface(shape = PanelShape, color = Graphite, contentColor = OnRail, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(80.dp).background(Rail, ControlShape), contentAlignment = Alignment.Center) {
                    CourierSprite(atlas, p.courier, 76.dp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(p.courier.label, style = type.titleLarge)
                    Text(stringResource(R.string.dispatch_level, p.level), color = Amber, style = type.labelLarge)
                    Text(stringResource(R.string.dispatch_hp, p.hp, p.maxHp), style = type.labelMedium)
                    Gauge(p.hp.toFloat() / p.maxHp, Health, Rail)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Gauge((p.xp % 100) / 100f, Amber, Rail, Modifier.weight(1f))
                Text(stringResource(R.string.dispatch_xp, p.xp % 100), color = MutedOnRail, style = type.labelMedium)
            }
            HorizontalDivider(color = Rail)
            Text(stringResource(R.string.dispatch_attributes), color = MutedOnRail, style = type.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Attribute(R.string.dispatch_str, R.string.dispatch_strength, Modifier.weight(1f))
                Attribute(R.string.dispatch_agi, R.string.dispatch_agility, Modifier.weight(1f))
                Attribute(R.string.dispatch_int, R.string.dispatch_intelligence, Modifier.weight(1f))
                Attribute(R.string.dispatch_vit, R.string.dispatch_vitality, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Attribute(@StringRes label: Int, @StringRes meaning: Int, modifier: Modifier) {
    // Attribute categories are visible, but no values or rules exist for them yet.
    val description = stringResource(meaning)
    Text(stringResource(label), modifier.background(Rail, RoundedCornerShape(8.dp))
        .semantics { contentDescription = description }
        .padding(vertical = 4.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
}

@Composable
private fun Gauge(fraction: Float, color: Color, track: Color, modifier: Modifier = Modifier.fillMaxWidth()) {
    LinearProgressIndicator(progress = { fraction.coerceIn(0f, 1f) }, modifier = modifier.height(6.dp),
        color = color, trackColor = track)
}

@Composable
private fun DispatchArena(p: Progress, hit: Hit?, message: String) {
    val type = MaterialTheme.typography
    Surface(shape = PanelShape, color = Ticket, contentColor = Graphite, border = BorderStroke(1.dp, Edge),
        modifier = Modifier.fillMaxWidth()) {
        Column {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val ticket = p.checkpoint?.let { stringResource(R.string.dispatch_replay, p.stage, it.stage) }
                    ?: stringResource(R.string.dispatch_stage, p.stage)
                Text(ticket, color = Secondary, style = type.labelMedium)
                Text(p.location, Modifier.semantics { heading() }, style = type.titleLarge)
                if (!p.finished) {
                    val hp = if (p.stamp == 0L && p.enemyHp == 0) p.enemyMax else p.enemyHp
                    val target = if (p.boss) stringResource(R.string.dispatch_boss, p.opponent, hp, p.enemyMax)
                        else stringResource(R.string.dispatch_enemy, p.opponent, p.wave, hp, p.enemyMax)
                    Text(target, color = Secondary, style = type.bodySmall)
                    Gauge(hp.toFloat() / p.enemyMax, MaterialTheme.colorScheme.primary, Edge)
                }
            }
            AndroidView(factory = { Arena(it, false) }, update = { it.bind(p) },
                modifier = Modifier.fillMaxWidth().aspectRatio(1.5f))
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val status = when {
                    p.finished && p.checkpoint != null -> stringResource(R.string.dispatch_replay_finished)
                    p.finished -> stringResource(R.string.dispatch_finished)
                    p.hp == 0 -> stringResource(R.string.dispatch_defeat)
                    !p.playing && p.stamp == 0L -> stringResource(R.string.dispatch_ready)
                    !p.playing -> stringResource(R.string.dispatch_paused)
                    p.turn == 0 && p.kills > 0 -> stringResource(R.string.dispatch_target_down)
                    hit == null -> stringResource(R.string.dispatch_approach)
                    else -> {
                        val result = if (hit.critical) R.string.dispatch_critical_hit else R.string.dispatch_hit
                        val combat = stringResource(result, hit.dealt, hit.received)
                        if (hit.special) stringResource(R.string.dispatch_special, p.courier.move, combat) else combat
                    }
                }
                Text(status, style = type.titleSmall)
                Text(stringResource(R.string.dispatch_resources, p.coins, p.loot), color = Secondary, style = type.bodySmall)
                p.checkpoint?.let { home ->
                    Text(stringResource(R.string.dispatch_replay_rewards, p.coins - home.coins, p.xp - home.xp, p.loot - home.loot),
                        color = Secondary, style = type.bodySmall)
                }
                if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.error, style = type.bodySmall)
            }
        }
    }
}

@Composable
private fun CourierSelection(p: Progress, atlas: ImageBitmap, busy: Boolean, confirm: (Courier) -> Unit) {
    var hero by remember(p.courier) { mutableStateOf(p.courier) }
    val type = MaterialTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.dispatch_choose_courier), Modifier.semantics { heading() }, color = Graphite, style = type.titleLarge)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (item in Courier.entries) {
                val selected = item == hero
                Column(Modifier.width(72.dp).clip(ControlShape).background(Ticket)
                    .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else Edge, ControlShape)
                    .selectable(selected, enabled = !busy, role = Role.RadioButton) { hero = item }.padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    CourierSprite(atlas, item, 52.dp)
                    Text(item.label, color = Graphite, style = type.labelLarge)
                }
            }
        }
        Text(stringResource(R.string.dispatch_skill_name, hero.move), color = Secondary, style = type.bodyMedium)
        Text(stringResource(R.string.dispatch_active_courier, p.courier.label), color = Secondary, style = type.bodyMedium)
        OutlinedButton(onClick = { confirm(hero) }, enabled = !busy, shape = ControlShape,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.dispatch_choose, hero.label)) }
    }
}

@Composable
private fun CourierSprite(atlas: ImageBitmap, courier: Courier, side: Dp) {
    Canvas(Modifier.size(side)) {
        val w = atlas.width / 4
        val h = atlas.height / 4
        val px = size.width.roundToInt()
        drawImage(atlas, srcOffset = IntOffset(courier.ordinal % 4 * w, courier.ordinal / 4 * h),
            srcSize = IntSize(w, h), dstSize = IntSize(px, px))
    }
}

@Composable
internal fun CourierSkillDialog(p: Progress, close: () -> Unit) {
    val description = when (p.courier) {
        Courier.KILAT -> R.string.dispatch_skill_kilat
        Courier.BARA -> R.string.dispatch_skill_bara
        Courier.BIDIK -> R.string.dispatch_skill_bidik
        Courier.GEMA -> R.string.dispatch_skill_gema
        Courier.PIJAR -> R.string.dispatch_skill_pijar
    }
    AlertDialog(onDismissRequest = close, title = { Text(p.courier.move) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.dispatch_skill_name, p.courier.label))
            Text(stringResource(description))
            Text(stringResource(R.string.dispatch_skill_charge, p.charge, p.limit))
            Gauge(p.charge.toFloat() / p.limit, MaterialTheme.colorScheme.primary, Edge)
            Text(stringResource(R.string.dispatch_combat_stats, p.attack, p.defense))
        }
    }, confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.dispatch_close)) } })
}

private enum class Glyph(val svg: String) {
    ROUTE("M7 2v20M17 2v20M4 6h16M4 12h16M4 18h16"),
    BAG("M9 7V5a3 3 0 0 1 6 0v2M7 7h10a2 2 0 0 1 2 2v11H5V9a2 2 0 0 1 2-2ZM8 12h8v5H8z"),
    SKILL("M13 2 5 13h6l-1 9 9-12h-7z"),
    REPORT("M6 3h8l4 4v14H6zM14 3v5h4M9 12h6m-6 4h6"),
}

@Composable
private fun Shortcut(@StringRes label: Int, glyph: Glyph, enabled: Boolean, modifier: Modifier, click: () -> Unit) {
    val color = if (enabled) Graphite else Secondary
    Surface(onClick = click, modifier = modifier.fillMaxHeight().heightIn(min = 64.dp), enabled = enabled, shape = ControlShape,
        color = if (enabled) Ticket else Platform, contentColor = color, border = BorderStroke(1.dp, Edge)) {
        Column(Modifier.padding(horizontal = 2.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally) {
            val path = remember(glyph) { PathParser().parsePathString(glyph.svg).toPath() }
            Canvas(Modifier.size(20.dp)) {
                scale(size.width / 24f, size.height / 24f, Offset.Zero) {
                    drawPath(path, color, style = Stroke(1.7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            Text(stringResource(label), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
        }
    }
}
