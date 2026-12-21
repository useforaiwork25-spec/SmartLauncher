package com.smart.launcher

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun QuickTogglePills(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val notificationManager = remember { context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager }

    var ringerMode by remember { mutableIntStateOf(audioManager.ringerMode) }
    var isDndOn by remember {
        mutableStateOf(
            notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        )
    }
    var isHighBrightness by remember { mutableStateOf(false) }

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // 1. Moon / DND Toggle
        TogglePillIcon(
            icon = if (isDndOn) Icons.Default.Bedtime else Icons.Default.BedtimeOff,
            isActive = isDndOn,
            onClick = {
                if (notificationManager.isNotificationPolicyAccessGranted) {
                    isDndOn = !isDndOn
                    notificationManager.setInterruptionFilter(
                        if (isDndOn) NotificationManager.INTERRUPTION_FILTER_PRIORITY
                        else NotificationManager.INTERRUPTION_FILTER_ALL
                    )
                } else {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                }
            }
        )

        // 2. Sound / Vibrate Toggle
        TogglePillIcon(
            icon = Icons.Default.VolumeUp,
            isActive = ringerMode == AudioManager.RINGER_MODE_NORMAL,
            onClick = {
                audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                ringerMode = AudioManager.RINGER_MODE_NORMAL
            }
        )

        // 3. Mute Toggle
        TogglePillIcon(
            icon = Icons.Default.VolumeOff,
            isActive = ringerMode == AudioManager.RINGER_MODE_SILENT || ringerMode == AudioManager.RINGER_MODE_VIBRATE,
            onClick = {
                val nextMode = if (ringerMode == AudioManager.RINGER_MODE_NORMAL) {
                    AudioManager.RINGER_MODE_VIBRATE
                } else {
                    AudioManager.RINGER_MODE_NORMAL
                }
                audioManager.ringerMode = nextMode
                ringerMode = nextMode
            }
        )

        // 4. Brightness Toggle
        TogglePillIcon(
            icon = if (isHighBrightness) Icons.Default.BrightnessHigh else Icons.Default.BrightnessLow,
            isActive = isHighBrightness,
            onClick = {
                if (Settings.System.canWrite(context)) {
                    isHighBrightness = !isHighBrightness
                    Settings.System.putInt(
                        context.contentResolver,
                        Settings.System.SCREEN_BRIGHTNESS,
                        if (isHighBrightness) 230 else 80
                    )
                } else {
                    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                }
            }
        )
    }
}

@Composable
private fun TogglePillIcon(
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (isActive) Color.White else Color(0xFF1F1F1F))
            .clickable { onClick() }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive) Color.Black else Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}
