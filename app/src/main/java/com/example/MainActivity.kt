package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ConnectionState
import com.example.ui.BtSmartViewModel
import com.example.ui.components.BluetoothConnectDialog
import com.example.ui.components.CanvasDashboard
import com.example.ui.components.EditButtonDialog
import com.example.ui.components.PresetSelectionDialog
import com.example.ui.components.TerminalBottomSheet
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BtSmartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                BtSmartMainApp(viewModel = viewModel)
            }
        }
   }
    
    override fun onStart() {
        super.onStart()
        viewModel.onAppForeground()
    }

}

@Composable
fun BtSmartMainApp(viewModel: BtSmartViewModel) {
    val context = LocalContext.current

    val buttons by viewModel.buttons.collectAsStateWithLifecycle()
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val pairedDevices by viewModel.pairedDevices.collectAsStateWithLifecycle()
    val scannedDevices by viewModel.scannedDevices.collectAsStateWithLifecycle()
    val bleDevices by viewModel.bleDevices.collectAsStateWithLifecycle()
    val isBleScanning by viewModel.isBleScanning.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val isLayoutLocked by viewModel.isLayoutLocked.collectAsStateWithLifecycle()
    val isGridSnap by viewModel.isGridSnap.collectAsStateWithLifecycle()
    val editingButton by viewModel.editingButton.collectAsStateWithLifecycle()
    val showConnectSheet by viewModel.showConnectSheet.collectAsStateWithLifecycle()
    val showTerminalSheet by viewModel.showTerminalSheet.collectAsStateWithLifecycle()
    val showPresetDialog by viewModel.showPresetDialog.collectAsStateWithLifecycle()
    val activePresetName by viewModel.activePresetName.collectAsStateWithLifecycle()
    val terminalLogs by viewModel.terminalLogs.collectAsStateWithLifecycle()
    val activeCommandFeedback by
        viewModel.activeCommandsDisplay.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshPairedDevices()
    }

    // Request the permissions needed for Bluetooth.
    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(
                    Manifest.permission.BLUETOOTH_CONNECT
                )
            }

            if (
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_SCAN
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(
                    Manifest.permission.BLUETOOTH_SCAN
                )
            }
        } else {
            if (
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            }
        }

        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(
                permissionsToRequest.toTypedArray()
            )
        } else {
            viewModel.refreshPairedDevices()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = Color(0xFF090D16),
        topBar = {
            BtSmartTopBar(
                connectionState = connectionState,
                isLayoutLocked = isLayoutLocked,
                isGridSnap = isGridSnap,
                activePresetName = activePresetName,
                onConnectClick = {
                    val missingPermissions =
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            listOf(
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN
                            ).filter { permission ->
                                ContextCompat.checkSelfPermission(
                                    context,
                                    permission
                                ) != PackageManager.PERMISSION_GRANTED
                            }
                        } else {
                            emptyList()
                        }

                    if (missingPermissions.isNotEmpty()) {
                        permissionLauncher.launch(
                            missingPermissions.toTypedArray()
                        )
                    } else {
                        viewModel.openConnectSheet()
                    }
                },
                onToggleLock = {
                    viewModel.toggleLockLayout()
                },
                onToggleGridSnap = {
                    viewModel.toggleGridSnap()
                },
                onOpenPresets = {
                    viewModel.openPresetDialog()
                },
                onOpenTerminal = {
                    viewModel.openTerminalSheet()
                }
            )
        },
        floatingActionButton = {
            if (!isLayoutLocked) {
                FloatingActionButton(
                    onClick = {
                        viewModel.addNewButton()
                    },
                    containerColor = Color(0xFF00E5FF),
                    contentColor = Color(0xFF00222B),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_button_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add Button"
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = "Add Button",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CanvasDashboard(
                buttons = buttons,
                isLayoutLocked = isLayoutLocked,
                isGridSnap = isGridSnap,
                activeCommandFeedback = activeCommandFeedback,
                onButtonTap = { button ->
                    viewModel.onButtonTap(button)
                },
                onButtonPressDown = { button ->
                    viewModel.onButtonPressDown(button)
                },
                onButtonPressRelease = { button ->
                    viewModel.onButtonPressRelease(button)
                },
                onButtonLongPress = { button ->
                    viewModel.onButtonLongPress(button)
                },
                onButtonEditClick = { button ->
                    viewModel.onButtonLongPress(button)
                },
                onButtonPositionUpdate = { id, x, y ->
                    viewModel.updateButtonPosition(id, x, y)
                },
                onDragFinished = {
                    viewModel.persistButtons()
                },
                onAddButtonClick = {
                    viewModel.addNewButton()
                },
                onLoadPresetClick = {
                    viewModel.openPresetDialog()
                }
            )
        }
    }

    // Edit and delete dialog.
    editingButton?.let { button ->
        EditButtonDialog(
            button = button,
            onDismiss = {
                viewModel.closeEditDialog()
            },
            onSave = { updatedButton ->
                viewModel.saveEditedButton(updatedButton)
            },
            onDelete = { buttonId ->
                viewModel.deleteButton(buttonId)
            }
        )
    }

    // Bluetooth connection dialog.
    if (showConnectSheet) {
        BluetoothConnectDialog(
            connectionState = connectionState,
            pairedDevices = pairedDevices,
            scannedDevices = scannedDevices,
            isScanning = isScanning,
            bleDevices = bleDevices,
            isBleScanning = isBleScanning,
            currentLineEnding = "\\n",
            onConnectDevice = { device ->
                viewModel.connectDevice(device)
            },
            onConnectWifi = { ip ->
                viewModel.connectWifiAp(ip)
            },
            onConnectBleDevice = { device ->
                viewModel.connectBleDevice(device)
            },
            onStartBleScan = {
                viewModel.startBleScan()
            },
            onDisconnect = {
                viewModel.disconnectDevice()
            },
            onStartScan = {
                viewModel.startScan()
            },
            onRefreshPaired = {
                viewModel.refreshPairedDevices()
            },
            onLineEndingChange = { lineEnding ->
                viewModel.setLineEnding(lineEnding)
            },
            onDismiss = {
                viewModel.closeConnectSheet()
            }
        )
    }

    // Serial terminal and telemetry monitor.
    if (showTerminalSheet) {
        TerminalBottomSheet(
            logs = terminalLogs,
            onSendCommand = { command ->
                viewModel.sendSerialCommand(command)
            },
            onClearLogs = {
                viewModel.clearTerminalLogs()
            },
            onDismiss = {
                viewModel.closeTerminalSheet()
            }
        )
    }

    // Preset selection dialog.
    if (showPresetDialog) {
        PresetSelectionDialog(
            activePreset = activePresetName,
            onSelectPreset = { preset ->
                viewModel.loadPreset(preset)
            },
            onDismiss = {
                viewModel.closePresetDialog()
            }
        )
    }
}

@Composable
fun BtSmartTopBar(
    connectionState: ConnectionState,
    isLayoutLocked: Boolean,
    isGridSnap: Boolean,
    activePresetName: String,
    onConnectClick: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleGridSnap: () -> Unit,
    onOpenPresets: () -> Unit,
    onOpenTerminal: () -> Unit
) {
    Surface(
        color = Color(0xFF0F1524),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color(0xFF1D2940)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 8.dp
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // App logo and title.
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Color(0xFF00E5FF).copy(alpha = 0.15f)
                            )
                            .border(
                                1.dp,
                                Color(0xFF00E5FF).copy(alpha = 0.5f),
                                RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bluetooth,
                            contentDescription = null,
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "bt Smart",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = Color.White
                        )

                        Text(
                            text = "ARDUINO • ESP32 • HC-05/06",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF00E5FF).copy(alpha = 0.9f)
                            )
                        )
                    }
                }

                // Bluetooth connection status.
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = when (connectionState) {
                        is ConnectionState.Connected ->
                            Color(0xFF00E676).copy(alpha = 0.15f)

                        is ConnectionState.Connecting ->
                            Color(0xFFFFD600).copy(alpha = 0.15f)

                        is ConnectionState.Error ->
                            Color(0xFFFF3D71).copy(alpha = 0.15f)

                        is ConnectionState.Disconnected ->
                            Color(0xFF1B2438)
                    },
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = when (connectionState) {
                            is ConnectionState.Connected ->
                                Color(0xFF00E676)

                            is ConnectionState.Connecting ->
                                Color(0xFFFFD600)

                            is ConnectionState.Error ->
                                Color(0xFFFF3D71)

                            is ConnectionState.Disconnected ->
                                Color(0xFF33466B)
                        }
                    ),
                    modifier = Modifier
                        .clickable(onClick = onConnectClick)
                        .testTag("bt_connect_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    when (connectionState) {
                                        is ConnectionState.Connected ->
                                            Color(0xFF00E676)

                                        is ConnectionState.Connecting ->
                                            Color(0xFFFFD600)

                                        is ConnectionState.Error ->
                                            Color(0xFFFF3D71)

                                        is ConnectionState.Disconnected ->
                                            Color(0xFF94A3B8)
                                    }
                                )
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = when (connectionState) {
                                is ConnectionState.Connected ->
                                    connectionState.deviceName.take(14)

                                is ConnectionState.Connecting ->
                                    "Connecting..."

                                is ConnectionState.Error ->
                                    "BT Error"

                                is ConnectionState.Disconnected ->
                                    "Connect BT"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = when (connectionState) {
                                is ConnectionState.Connected ->
                                    Color(0xFF00E676)

                                is ConnectionState.Connecting ->
                                    Color(0xFFFFD600)

                                is ConnectionState.Error ->
                                    Color(0xFFFF3D71)

                                is ConnectionState.Disconnected ->
                                    Color(0xFFCBD5E1)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Preset, Grid Snap, Layout Lock and Terminal toolbar.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF141C2E),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color(0xFF22304C)
                    ),
                    modifier = Modifier.clickable(
                        onClick = onOpenPresets
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(14.dp)
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = "Preset: $activePresetName",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Grid Snap.
                    IconButton(
                        onClick = onToggleGridSnap,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("toggle_grid_snap")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GridOn,
                            contentDescription = "Grid Snap",
                            tint = if (isGridSnap) {
                                Color(0xFF00E5FF)
                            } else {
                                Color(0xFF64748B)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Lock or unlock layout.
                    IconButton(
                        onClick = onToggleLock,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("toggle_lock_layout")
                    ) {
                        Icon(
                            imageVector = if (isLayoutLocked) {
                                Icons.Filled.Lock
                            } else {
                                Icons.Filled.LockOpen
                            },
                            contentDescription = if (isLayoutLocked) {
                                "Unlock Layout"
                            } else {
                                "Lock Layout"
                            },
                            tint = if (isLayoutLocked) {
                                Color(0xFFFFD600)
                            } else {
                                Color(0xFF00E5FF)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Serial terminal.
                    IconButton(
                        onClick = onOpenTerminal,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("open_terminal_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Terminal,
                            contentDescription = "Serial Terminal",
                            tint = Color(0xFF00E676),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
