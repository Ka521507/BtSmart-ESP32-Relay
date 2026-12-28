package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun PresetSelectionDialog(
    activePreset: String,
    onSelectPreset: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF101729),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                Color(0xFF233252)
            ),
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Preset Dashboards",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )

                        Text(
                            text = "Choose ready-made layout for your project",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // HOME AUTOMATION - FIRST PRESET
                PresetItem(
                    title = "Home Automation (8-Relay)",
                    description = "8 Relay Control, 4 Step Modes, Extra Relay 4-8",
                    icon = Icons.Filled.Home,
                    accentColor = Color(0xFF00E676),
                    isActive = activePreset == "Home Automation",
                    onClick = {
                        onSelectPreset("Home Automation")
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // ROBOT CAR
                PresetItem(
                    title = "Robot Car (RC Controller)",
                    description = "Forward, Backward, Steer Left/Right, Stop, Lights toggle, Horn",
                    icon = Icons.Filled.DirectionsCar,
                    accentColor = Color(0xFF00E5FF),
                    isActive = activePreset == "Robot Car",
                    onClick = {
                        onSelectPreset("Robot Car")
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // SENSOR MONITOR
                PresetItem(
                    title = "Sensor Monitor & Telemetry",
                    description = "Query Temperature (DHT), Ultrasonic distance, Stream data, Buzzer",
                    icon = Icons.Filled.Sensors,
                    accentColor = Color(0xFFFF9100),
                    isActive = activePreset == "Sensor Monitor",
                    onClick = {
                        onSelectPreset("Sensor Monitor")
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // BLANK CANVAS
                PresetItem(
                    title = "Blank Canvas",
                    description = "Clean empty board to design completely custom controls from scratch",
                    icon = Icons.Filled.Widgets,
                    accentColor = Color(0xFFE040FB),
                    isActive = activePreset == "Blank",
                    onClick = {
                        onSelectPreset("Blank")
                    }
                )
            }
        }
    }
}

@Composable
fun PresetItem(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) {
            accentColor.copy(alpha = 0.15f)
        } else {
            Color(0xFF141D30)
        },
        border = androidx.compose.foundation.BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) accentColor else Color(0xFF22304C)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("preset_$title")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp
                    ),
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}
