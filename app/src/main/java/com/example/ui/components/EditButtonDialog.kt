package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ButtonMode
import com.example.model.ControlButton

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditButtonDialog(
    button: ControlButton,
    onDismiss: () -> Unit,
    onSave: (ControlButton) -> Unit,
    onDelete: (String) -> Unit
) {
    var title by remember { mutableStateOf(button.title) }
    var commandPress by remember { mutableStateOf(button.commandPress) }
    var commandRelease by remember { mutableStateOf(button.commandRelease) }
    var mode by remember { mutableStateOf(button.mode) }
    var selectedColorHex by remember { mutableStateOf(button.colorHex) }
    var selectedIcon by remember { mutableStateOf(button.iconName) }
    var widthDp by remember { mutableFloatStateOf(button.widthDp.toFloat()) }
    var heightDp by remember { mutableFloatStateOf(button.heightDp.toFloat()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val colorOptions = listOf(
        "#00E5FF", // Neon Cyan
        "#00E676", // Emerald
        "#FF3D71", // Coral Red
        "#FFD600", // Amber Yellow
        "#E040FB", // Neon Magenta
        "#2979FF", // Electric Blue
        "#FF9100", // Vivid Orange
        "#FFFFFF"  // Clean White
    )

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete '${button.title}'?") },
            text = { Text("Are you sure you want to remove this button from the dashboard?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(button.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3D71)),
                    modifier = Modifier.testTag("confirm_delete_btn")
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            },
            containerColor = Color(0xFF161E30)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF111728),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243352)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF00E5FF).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = Color(0xFF00E5FF),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Edit Button",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Customize command, gesture & style",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Title input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Button Label / Title") },
                    placeholder = { Text("e.g. FORWARD, RELAY 1, LED ON") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color(0xFF263654),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF0D1220),
                        unfocusedContainerColor = Color(0xFF0D1220)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("button_title_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Mode Selector
                Text(
                    text = "ACTION BEHAVIOR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = Color(0xFF00E5FF)
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ButtonMode.values().forEach { m ->
                        val isSelected = mode == m
                        FilterChip(
                            selected = isSelected,
                            onClick = { mode = m },
                            label = {
                                Text(
                                    text = when (m) {
                                        ButtonMode.PULSE -> "Tap (Pulse)"
                                        ButtonMode.MOMENTARY -> "Hold (RC Car)"
                                        ButtonMode.TOGGLE -> "Switch (Toggle)"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF00E5FF),
                                selectedLabelColor = Color(0xFF00232B),
                                containerColor = Color(0xFF161F33),
                                labelColor = Color(0xFFCBD5E1)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) Color(0xFF00E5FF) else Color(0xFF263654)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Command Inputs
                OutlinedTextField(
                    value = commandPress,
                    onValueChange = { commandPress = it },
                    label = {
                        Text(
                            when (mode) {
                                ButtonMode.MOMENTARY -> "Command on Press (Touch Down)"
                                ButtonMode.TOGGLE -> "Command ON"
                                ButtonMode.PULSE -> "Serial Command"
                            }
                        )
                    },
                    placeholder = { Text("e.g. F, 1, RELAY_ON") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color(0xFF263654),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF0D1220),
                        unfocusedContainerColor = Color(0xFF0D1220)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("command_press_input")
                )

                if (mode == ButtonMode.MOMENTARY || mode == ButtonMode.TOGGLE) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = commandRelease,
                        onValueChange = { commandRelease = it },
                        label = {
                            Text(
                                if (mode == ButtonMode.MOMENTARY) "Command on Release (Touch Up, e.g. 'S' Stop)"
                                else "Command OFF (e.g. 'RELAY_OFF' or '0')"
                            )
                        },
                        placeholder = { Text("e.g. S, 0, RELAY_OFF") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00E5FF),
                            unfocusedBorderColor = Color(0xFF263654),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF0D1220),
                            unfocusedContainerColor = Color(0xFF0D1220)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("command_release_input")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Color Selection
                Text(
                    text = "NEON COLOR ACCENT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = Color(0xFF00E5FF)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    colorOptions.forEach { hex ->
                        val color = try { Color(AndroidColor.parseColor(hex)) } catch (_: Exception) { Color.Cyan }
                        val isSelected = selectedColorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = if (hex == "#FFFFFF" || hex == "#FFD600") Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Icon Selection
                Text(
                    text = "BUTTON ICON",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = Color(0xFF00E5FF)
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconHelper.AVAILABLE_ICONS.forEach { (iconKey, iconLabel) ->
                        val isSelected = selectedIcon == iconKey
                        val parsedColor = try { Color(AndroidColor.parseColor(selectedColorHex)) } catch (_: Exception) { Color(0xFF00E5FF) }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) parsedColor.copy(alpha = 0.25f) else Color(0xFF161F33),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) parsedColor else Color(0xFF263654)
                            ),
                            modifier = Modifier.clickable { selectedIcon = iconKey }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = IconHelper.getIcon(iconKey),
                                    contentDescription = iconLabel,
                                    tint = if (isSelected) parsedColor else Color(0xFFCBD5E1),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = iconLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = if (isSelected) Color.White else Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Size Slider Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "WIDTH: ${widthDp.toInt()} dp",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = Color(0xFFCBD5E1)
                    )
                    Text(
                        text = "HEIGHT: ${heightDp.toInt()} dp",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = Color(0xFFCBD5E1)
                    )
                }

                Slider(
                    value = widthDp,
                    onValueChange = { widthDp = it },
                    valueRange = 80f..180f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00E5FF),
                        activeTrackColor = Color(0xFF00E5FF),
                        inactiveTrackColor = Color(0xFF1E283F)
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Delete Button
                    Button(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B1522)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("delete_button_trigger")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFFF3D71))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete", color = Color(0xFFFF3D71), fontWeight = FontWeight.SemiBold)
                    }

                    // Save Button
                    Button(
                        onClick = {
                            val updated = button.copy(
                                title = title.ifBlank { "BUTTON" },
                                commandPress = commandPress,
                                commandRelease = commandRelease,
                                mode = mode,
                                colorHex = selectedColorHex,
                                iconName = selectedIcon,
                                widthDp = widthDp.toInt(),
                                heightDp = heightDp.toInt()
                            )
                            onSave(updated)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("save_button_btn")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = "Save", tint = Color(0xFF00232B))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Changes", color = Color(0xFF00232B), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
