package id.relneon.game

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Figma https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-896
@Composable
fun CapsuleControls(saved: Progress) {
    val context = LocalContext.current
    val running = CapsuleService.running
    val prefs = remember { context.getSharedPreferences("capsule", 0) }
    var large by remember { mutableStateOf(prefs.getBoolean("large", false)) }
    var settings by remember { mutableStateOf(false) }
    var hint by remember { mutableStateOf("") }
    val service = Intent(context, CapsuleService::class.java)
    LaunchedEffect(saved, running) {
        if (running) CapsuleService.update(saved)
    }
    fun start() {
        if (!Settings.canDrawOverlays(context)) {
            hint = "Izin belum aktif. Game tetap bisa digunakan tanpa kapsul."
            return
        }
        hint = ""
        CapsuleService.update(saved)
        try {
            context.startForegroundService(service)
        } catch (_: RuntimeException) {
            hint = "Kapsul gagal dimulai. Coba lagi dari layar ini."
        }
    }
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        start()
    }
    val overlay = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        hint = if (Settings.canDrawOverlays(context)) "Izin aktif. Ketuk Aktifkan kapsul." else
            "Izin belum aktif. Pilih Rel Neon di pengaturan untuk memberi izin."
    }
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(onClick = {
            when {
                running -> context.stopService(service)
                !Settings.canDrawOverlays(context) -> settings = true
                Build.VERSION.SDK_INT >= 33 -> notifications.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                else -> start()
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF212526), contentColor = Color.White
        )) { Text(if (running) "Hentikan kapsul" else "Aktifkan kapsul") }
        if (running) {
            Text("Tekan Home untuk melihat " + saved.courier.label + ". Ketuk kapsul untuk membuka panel atau geser untuk memindahkannya.")
            Row {
                TextButton(onClick = {
                    large = !large
                    prefs.edit().putBoolean("large", large).apply()
                    CapsuleService.refresh()
                }) { Text(if (large) "Ukuran ringkas" else "Perbesar kapsul") }
                TextButton(onClick = {
                    prefs.edit().remove("x").remove("y").apply()
                    CapsuleService.refresh()
                }) { Text("Atur ulang posisi") }
            }
        }
        if (hint.isNotEmpty()) Text(hint)
        CapsuleService.error?.let { Text(it) }
    }
    if (settings) AlertDialog(
        onDismissRequest = { settings = false },
        title = { Text("Mode kapsul") },
        text = { Text("Izinkan Rel Neon tampil di atas aplikasi lain agar kurir tetap terlihat. Kamu bisa menghentikannya lewat panel atau notifikasi.") },
        confirmButton = {
            TextButton(onClick = {
                settings = false
                try {
                    overlay.launch(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + context.packageName)))
                } catch (_: android.content.ActivityNotFoundException) {
                    hint = "Cari izin Tampil di atas aplikasi lain di pengaturan perangkat."
                }
            }) { Text("Buka pengaturan") }
        },
        dismissButton = { TextButton(onClick = { settings = false }) { Text("Nanti") } }
    )
}
