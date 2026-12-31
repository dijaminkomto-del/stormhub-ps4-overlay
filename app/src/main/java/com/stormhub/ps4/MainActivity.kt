package com.stormhub.ps4

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StormHubHomeScreen(
                        hasOverlayPermission = { canDrawOverlays() },
                        onRequestPermission = { openOverlaySettings() },
                        onStartOverlay = { startOverlayService() },
                        onStopOverlay = { stopOverlayService() }
                    )
                }
            }
        }
    }

    private fun canDrawOverlays(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)

    private fun openOverlaySettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
    }

    private fun startOverlayService() {
        val intent = Intent(this, OverlayControllerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopOverlayService() {
        stopService(Intent(this, OverlayControllerService::class.java))
    }
}

@Composable
private fun StormHubHomeScreen(
    hasOverlayPermission: () -> Boolean,
    onRequestPermission: () -> Unit,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit
) {
    val context = LocalContext.current
    var alpha by remember { mutableFloatStateOf(ControllerPrefs.getAlpha(context)) }
    var scale by remember { mutableFloatStateOf(ControllerPrefs.getScale(context)) }
    var preset by remember { mutableStateOf(ControllerPrefs.getPreset(context)) }
    var permissionGranted by remember { mutableStateOf(hasOverlayPermission()) }

    val presets = listOf("PS4 Storm Default", "Pro Chakra", "Compact 32-bit")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("StormHub PS4 Overlay", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Target: Android 14 • 32-bit armeabi-v7a • Virtual Controller UI",
            style = MaterialTheme.typography.bodySmall
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Status Izin Overlay: ${if (permissionGranted) "Aktif" else "Belum Diizinkan"}")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        onRequestPermission()
                    }) {
                        Text("Buka Pengaturan")
                    }
                    Button(onClick = { permissionGranted = hasOverlayPermission() }) {
                        Text("Cek Ulang")
                    }
                }
            }
        }

        Text("Preset Layout", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { item ->
                FilterChip(
                    selected = preset == item,
                    onClick = {
                        preset = item
                        ControllerPrefs.setPreset(context, item)
                    },
                    label = { Text(item.substringBefore(" ")) }
                )
            }
        }

        Text("Transparansi Overlay: ${(alpha * 100).toInt()}%")
        Slider(
            value = alpha,
            onValueChange = {
                alpha = it
                ControllerPrefs.setAlpha(context, it)
            },
            valueRange = 0.25f..1f
        )

        Text("Ukuran Tombol: ${(scale * 100).toInt()}%")
        Slider(
            value = scale,
            onValueChange = {
                scale = it
                ControllerPrefs.setScale(context, it)
            },
            valueRange = 0.75f..1.35f
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                permissionGranted = hasOverlayPermission()
                if (permissionGranted) onStartOverlay() else onRequestPermission()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Aktifkan Overlay")
        }

        OutlinedButton(
            onClick = onStopOverlay,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Matikan Overlay")
        }
    }
}
