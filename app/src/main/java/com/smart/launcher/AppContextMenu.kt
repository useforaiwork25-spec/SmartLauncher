package com.smart.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun AppContextMenuDialog(
    app: AppItem,
    displayLabel: String,
    context: Context,
    onDismiss: () -> Unit,
    onAddToHome: (AppItem) -> Unit,
    onRenameApp: (AppItem, String) -> Unit,
    onHideApp: (AppItem) -> Unit
) {
    var showRenameInput by remember { mutableStateOf(false) }
    var newLabel by remember { mutableStateOf(displayLabel) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(260.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1E1E1E))
                .padding(vertical = 8.dp)
        ) {
            if (showRenameInput) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Rename app",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newLabel,
                        onValueChange = { newLabel = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { onDismiss() }) {
                            Text("Cancel", color = Color.LightGray)
                        }
                        TextButton(onClick = {
                            onRenameApp(app, newLabel)
                            onDismiss()
                        }) {
                            Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Text(
                    text = displayLabel,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                ContextMenuItem(
                    icon = Icons.Default.AddToHomeScreen,
                    label = "Add to home",
                    onClick = {
                        onAddToHome(app)
                        onDismiss()
                    }
                )
                ContextMenuItem(
                    icon = Icons.Default.Edit,
                    label = "Rename label",
                    onClick = { showRenameInput = true }
                )
                ContextMenuItem(
                    icon = Icons.Default.Info,
                    label = "App info",
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${app.packageName}")
                        }
                        context.startActivity(intent)
                        onDismiss()
                    }
                )
                ContextMenuItem(
                    icon = Icons.Default.VisibilityOff,
                    label = "Hide",
                    onClick = {
                        onHideApp(app)
                        onDismiss()
                    }
                )
                ContextMenuItem(
                    icon = Icons.Default.DeleteOutline,
                    label = "Uninstall",
                    tint = Color(0xFFFF5252),
                    onClick = {
                        val intent = Intent(Intent.ACTION_DELETE).apply {
                            data = Uri.parse("package:${app.packageName}")
                        }
                        context.startActivity(intent)
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 15.sp
        )
    }
}
