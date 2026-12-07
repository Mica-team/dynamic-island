package com.mica.island

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mica.island.state.IslandRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val colors = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(this)
            } else {
                darkColorScheme()
            }
            MaterialTheme(colorScheme = colors) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SetupAndCalibrationScreen()
                }
            }
        }
    }
}

@Composable
fun SetupAndCalibrationScreen() {
    val context = LocalContext.current
    val state by IslandRepository.state.collectAsState()

    var offsetX by remember { mutableFloatStateOf(state.offsetX) }
    var offsetY by remember { mutableFloatStateOf(state.offsetY) }
    var width by remember { mutableFloatStateOf(state.pillWidth) }
    var height by remember { mutableFloatStateOf(state.pillHeight) }
    var cameraGap by remember { mutableFloatStateOf(state.cameraGapWidth) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Dynamic Island",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "100% Free • No Paywalls",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Button(
            onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("1. Enable Accessibility Service")
        }

        Button(
            onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("2. Enable Notification Access")
        }

        OutlinedButton(
            onClick = {
                IslandRepository.updateNotification(
                    pkg = "com.mica.island.test",
                    title = "Playing Music",
                    subtitle = "Tap to expand • Swipe left/right for gestures",
                    isMedia = true
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Test Island Alert")
        }

        HorizontalDivider()

        Text("Waterdrop Notch Calibration", fontWeight = FontWeight.SemiBold)

        Text("Camera Notch Gap: ${cameraGap.toInt()} dp")
        Slider(value = cameraGap, onValueChange = {
            cameraGap = it
            IslandRepository.updateCalibration(offsetX, offsetY, width, height, cameraGap)
        }, valueRange = 0f..90f)

        Text("Horizontal Offset (X): ${offsetX.toInt()} dp")
        Slider(value = offsetX, onValueChange = {
            offsetX = it
            IslandRepository.updateCalibration(offsetX, offsetY, width, height, cameraGap)
        }, valueRange = -150f..150f)

        Text("Vertical Offset (Y): ${offsetY.toInt()} dp")
        Slider(value = offsetY, onValueChange = {
            offsetY = it
            IslandRepository.updateCalibration(offsetX, offsetY, width, height, cameraGap)
        }, valueRange = 0f..80f)

        Text("Width: ${width.toInt()} dp")
        Slider(value = width, onValueChange = {
            width = it
            IslandRepository.updateCalibration(offsetX, offsetY, width, height, cameraGap)
        }, valueRange = 80f..260f)

        Text("Height: ${height.toInt()} dp")
        Slider(value = height, onValueChange = {
            height = it
            IslandRepository.updateCalibration(offsetX, offsetY, width, height, cameraGap)
        }, valueRange = 24f..60f)
    }
}
