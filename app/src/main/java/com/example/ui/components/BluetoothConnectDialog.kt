package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.getValue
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
import com.example.model.BluetoothDeviceModel
import com.example.model.ConnectionState
import com.example.model.DeviceType

@Composable
fun BluetoothConnectDialog(
    connectionState: ConnectionState,
    pairedDevices: List<BluetoothDeviceModel>,
    scannedDevices: List<BluetoothDeviceModel>,
    isScanning: Boolean,
    bleDevices: List<BluetoothDeviceModel>,
    isBleScanning: Boolean,
    currentLineEnding: String,
    onConnectDevice: (BluetoothDeviceModel) -> Unit,
    onConnectWifi: (String) -> Unit,
    onConnectBleDevice: (BluetoothDeviceModel) -> Unit,
    onStartBleScan: () -> Unit,
    onDisconnect: () -> Unit,
    onStartScan: () -> Unit,
    onRefreshPaired: () -> Unit,
    onLineEndingChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val screenHeight = LocalConfiguration.current.screenHeightDp.dp
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = screenHeight * 0.90f)
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0F1526),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243352)),
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF00E5FF).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (connectionState is ConnectionState.Connected) Icons.Filled.BluetoothConnected else Icons.Filled.Bluetooth,
                                contentDescription = null,
                                tint = if (connectionState is ConnectionState.Connected) Color(0xFF00E676) else Color(0xFF00E5FF),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Bluetooth Link",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "HC-05 • HC-06 • ESP32 Serial",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Current Connection Status Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when (connectionState) {
                        is ConnectionState.Connected -> Color(0xFF00E676).copy(alpha = 0.12f)
                        is ConnectionState.Connecting -> Color(0xFFFFD600).copy(alpha = 0.12f)
                        is ConnectionState.Error -> Color(0xFFFF3D71).copy(alpha = 0.12f)
                        is ConnectionState.Disconnected -> Color(0xFF161F33)
                    },
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = when (connectionState) {
                            is ConnectionState.Connected -> Color(0xFF00E676)
                            is ConnectionState.Connecting -> Color(0xFFFFD600)
                            is ConnectionState.Error -> Color(0xFFFF3D71)
                            is ConnectionState.Disconnected -> Color(0xFF263654)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (connectionState) {
                                            is ConnectionState.Connected -> Color(0xFF00E676)
                                            is ConnectionState.Connecting -> Color(0xFFFFD600)
                                            is ConnectionState.Error -> Color(0xFFFF3D71)
                                            is ConnectionState.Disconnected -> Color(0xFF64748B)
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = when (connectionState) {
                                        is ConnectionState.Connected -> "Connected: ${connectionState.deviceName}"
                                        is ConnectionState.Connecting -> "Connecting to ${connectionState.deviceName}..."
                                        is ConnectionState.Error -> connectionState.message
                                        is ConnectionState.Disconnected -> "Status: Disconnected"
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    maxLines = 2
                                )
                                if (connectionState is ConnectionState.Connected) {
                                    Text(
                                        text = "${connectionState.address} ${if (connectionState.isDemo) "• [SIMULATED NODE]" else "• [SPP RFCOMM]"}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp),
                                        color = if (connectionState.isDemo) Color(0xFFFFD600) else Color(0xFF00E676)
                                    )
                                }
                            }
                        }

                        if (connectionState is ConnectionState.Connected) {
                            Button(
                                onClick = onDisconnect,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3D71)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("disconnect_btn")
                            ) {
                                Text("Disconnect", fontSize = 11.sp, color = Color.White)
                            }
                        } else if (connectionState is ConnectionState.Connecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color(0xFFFFD600),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ESP32 Wi-Fi Access Point connection
                var esp32Ip by remember { mutableStateOf("192.168.4.1") }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF141C2E),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF24506A))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("ESP32 WI-FI HOTSPOT", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                        Text("Mobile ko ESP32_8Relay Wi-Fi se connect karke IP enter karein.", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = esp32Ip,
                            onValueChange = { esp32Ip = it },
                            label = { Text("ESP32 IP address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onConnectWifi(esp32Ip) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A6A6))
                        ) { Text("CONNECT OVER WI-FI", color = Color.White) }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // BLE GATT scan/connect for ESP32_8Relay
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF141C2E),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF24506A))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("BLUETOOTH LOW ENERGY (BLE)", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                                Text("ESP32_8Relay ko scan karke connect karein.", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            }
                            OutlinedButton(
                                onClick = onStartBleScan,
                                enabled = !isBleScanning,
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(if (isBleScanning) "Scanning..." else "Scan BLE", fontSize = 11.sp)
                            }
                        }
                        if (bleDevices.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            bleDevices.forEach { device ->
                                DeviceItemRow(
                                    device = device,
                                    onConnect = { onConnectBleDevice(device) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Line Ending Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LINE ENDING:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF00E5FF)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("\n" to "LF (\\n)", "\r\n" to "CRLF (\\r\\n)", "" to "RAW (None)").forEach { (ending, label) ->
                            val isSelected = currentLineEnding == ending
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) Color(0xFF00E5FF) else Color(0xFF161F33),
                                modifier = Modifier.clickable { onLineEndingChange(ending) }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color(0xFF00232B) else Color(0xFF94A3B8),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section header for paired modules
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PAIRED MODULES (${pairedDevices.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = Color(0xFF00E5FF)
                    )

                    Row {
                        IconButton(
                            onClick = onRefreshPaired,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        OutlinedButton(
                            onClick = onStartScan,
                            shape = RoundedCornerShape(8.dp),
                            enabled = !isScanning,
                            modifier = Modifier.height(28.dp)
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp, color = Color(0xFF00E5FF))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scanning...", fontSize = 10.sp)
                            } else {
                                Icon(Icons.Filled.BluetoothSearching, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scan Nearby", fontSize = 10.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Devices List
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (pairedDevices.isEmpty()) {
                        Text(
                            text = "Koi paired module nahi mila. Refresh karein ya phone Bluetooth Settings mein module pair karein.",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                    pairedDevices.forEach { dev ->
                        DeviceItemRow(
                            device = dev,
                            onConnect = { onConnectDevice(dev) }
                        )
                    }

                    if (scannedDevices.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "SCANNED NEARBY (${scannedDevices.size})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = Color(0xFF00E676)
                        )
                        scannedDevices.forEach { dev ->
                            DeviceItemRow(
                                device = dev,
                                onConnect = { onConnectDevice(dev) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceItemRow(
    device: BluetoothDeviceModel,
    onConnect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF141C2E),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF22304C)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onConnect)
            .testTag("device_${device.address}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (device.deviceType) {
                                DeviceType.ESP32 -> Color(0xFFE040FB).copy(alpha = 0.2f)
                                DeviceType.HC05, DeviceType.HC06 -> Color(0xFF00E5FF).copy(alpha = 0.2f)
                                else -> Color(0xFF2979FF).copy(alpha = 0.2f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = null,
                        tint = when (device.deviceType) {
                            DeviceType.ESP32 -> Color(0xFFE040FB)
                            DeviceType.HC05, DeviceType.HC06 -> Color(0xFF00E5FF)
                            else -> Color(0xFF2979FF)
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        if (device.name.contains("(Demo)")) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFFFD600).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "DEMO",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD600),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "${device.address} • ${device.deviceType.name}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            Button(
                onClick = onConnect,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    text = "Connect",
                    fontSize = 11.sp,
                    color = Color(0xFF00222B),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
