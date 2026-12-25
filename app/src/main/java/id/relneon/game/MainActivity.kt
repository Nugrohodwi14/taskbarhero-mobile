package id.relneon.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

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

private enum class DispatchPage { HOME, SETTINGS, ROUTES, BAG, SKILL }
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
    var page by rememberSaveable { mutableStateOf(DispatchPage.HOME) }
    val goHome = { page = DispatchPage.HOME }
    if (page == DispatchPage.SETTINGS) {
        SettingsScreen(saved, goHome)
        return
    }
    model.report?.let { report ->
        ReportScreen(report, close = { model.report = null }, retry = {
            model.report = null
            if (saved.hp == 0) model.toggle()
        })
        return
    }
    if (page == DispatchPage.ROUTES && !saved.playing && saved.checkpoint == null) {
        RouteScreen(saved, goHome)
        return
    }
    if (page == DispatchPage.BAG && !saved.playing) {
        BagScreen(saved, goHome)
        return
    }
    DispatchScreen(saved, model.hit, model.message, model.busy, action = { action ->
        when (action) {
            DispatchAction.SETTINGS -> page = DispatchPage.SETTINGS
            DispatchAction.ROUTE -> page = DispatchPage.ROUTES
            DispatchAction.BAG -> page = DispatchPage.BAG
            DispatchAction.SKILL -> page = DispatchPage.SKILL
            DispatchAction.REPORT -> saved.departure?.let { model.report = Report(it, saved) }
            DispatchAction.TOGGLE -> model.toggle()
            DispatchAction.RETURN -> model.route(null)
        }
    }, selectCourier = { model.persist(it) })
    if (page == DispatchPage.SKILL) CourierSkillDialog(saved, goHome)
}
