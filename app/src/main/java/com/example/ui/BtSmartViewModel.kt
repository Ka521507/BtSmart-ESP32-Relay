package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetooth.BtController
import com.example.bluetooth.BleController
import com.example.bluetooth.WifiApController
import com.example.data.DashboardRepository
import com.example.model.BluetoothDeviceModel
import com.example.model.ButtonMode
import com.example.model.ConnectionState
import com.example.model.ControlButton
import com.example.model.PresetLayouts
import com.example.model.TerminalLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BtSmartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DashboardRepository(application)
    private val btController = BtController(application)
    private val bleController = BleController(application)
    @Volatile private var bleTransportActive = false
    @Volatile private var activeBleDevice: BluetoothDeviceModel? = null
    private val wifiController = WifiApController()
    @Volatile private var wifiTransportActive = false
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
                        as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    private val _buttons =
        MutableStateFlow<List<ControlButton>>(emptyList())

    val buttons: StateFlow<List<ControlButton>> =
        _buttons.asStateFlow()

    val connectionState: StateFlow<ConnectionState> =
        _connectionState.asStateFlow()

    val pairedDevices: StateFlow<List<BluetoothDeviceModel>> =
        btController.pairedDevices

    val scannedDevices: StateFlow<List<BluetoothDeviceModel>> =
        btController.scannedDevices

    val bleDevices: StateFlow<List<BluetoothDeviceModel>> = bleController.devices
    val isBleScanning: StateFlow<Boolean> = bleController.isScanning

    val isScanning: StateFlow<Boolean> =
        btController.isScanning

    private val _terminalLogs =
        MutableStateFlow<List<TerminalLog>>(emptyList())

    val terminalLogs: StateFlow<List<TerminalLog>> =
        _terminalLogs.asStateFlow()

    private val _isLayoutLocked = MutableStateFlow(false)
    val isLayoutLocked: StateFlow<Boolean> =
        _isLayoutLocked.asStateFlow()

    private val _isGridSnap = MutableStateFlow(false)
    val isGridSnap: StateFlow<Boolean> =
        _isGridSnap.asStateFlow()

    private val _editingButton =
        MutableStateFlow<ControlButton?>(null)

    val editingButton: StateFlow<ControlButton?> =
        _editingButton.asStateFlow()

    private val _showConnectSheet = MutableStateFlow(false)
    val showConnectSheet: StateFlow<Boolean> =
        _showConnectSheet.asStateFlow()

    private val _showTerminalSheet = MutableStateFlow(false)
    val showTerminalSheet: StateFlow<Boolean> =
        _showTerminalSheet.asStateFlow()

    private val _showPresetDialog = MutableStateFlow(false)
    val showPresetDialog: StateFlow<Boolean> =
        _showPresetDialog.asStateFlow()

    private val _activePresetName =
        MutableStateFlow("Home Automation")

    val activePresetName: StateFlow<String> =
        _activePresetName.asStateFlow()

    private val _activeCommandsDisplay =
        MutableStateFlow<String?>("Ready")

    val activeCommandsDisplay: StateFlow<String?> =
        _activeCommandsDisplay.asStateFlow()

    private val timeFormat =
        SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    // =========================================
    // INITIALIZE APP
    // =========================================

    init {

        val savedSettings = repository.loadSettings()

        _isGridSnap.value = savedSettings.isGridSnap
        _isLayoutLocked.value = savedSettings.isLayoutLocked

        btController.lineEnding = savedSettings.lineEnding

        // First update: replace old Robot Car default
        // with Home Automation 8-Relay dashboard.
        if (savedSettings.activePresetName == "Robot Car") {

            _activePresetName.value = "Home Automation"

            _buttons.value =
                PresetLayouts.getHomeAutomationPreset()

            repository.saveButtons(_buttons.value)

            saveCurrentSettings()

        } else {

            _activePresetName.value =
                savedSettings.activePresetName

            _buttons.value =
                repository.loadButtons()
        }

        viewModelScope.launch {
            btController.connectionState.collect { state ->
                if (!wifiTransportActive && !bleTransportActive) _connectionState.value = state
            }
        }

        viewModelScope.launch {
            bleController.messages.collect { message ->
                if (!message.isNullOrBlank()) addTerminalLog(message, isOutgoing = false)
            }
        }

        viewModelScope.launch {
            bleController.connected.collect { connected ->
                if (bleTransportActive) {
                    val device = activeBleDevice
                    _connectionState.value = if (connected && device != null) {
                        ConnectionState.Connected(device.name, device.address, false)
                    } else if (!connected) {
                        ConnectionState.Disconnected
                    } else _connectionState.value
                }
            }
        }

        // Collect incoming Bluetooth messages
        viewModelScope.launch {

            btController.incomingMessages.collect { msg ->

                addTerminalLog(
                    msg,
                    isOutgoing = false
                )
            }
        }
        
        // Automatically reconnect to the last selected Bluetooth device.
        // This runs when the app's ViewModel is created.
        if (
            android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S ||
            getApplication<Application>().checkSelfPermission(
                android.Manifest.permission.BLUETOOTH_CONNECT
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            btController.connectToLastDevice()
        }
    }

    fun onAppForeground() {

        val application = getApplication<Application>()

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            application.checkSelfPermission(
                android.Manifest.permission.BLUETOOTH_CONNECT
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        btController.connectToLastDevice()
    }

    // =========================================
    // BLUETOOTH CLEANUP ON APP EXIT
    // =========================================

    override fun onCleared() {
        btController.releaseForAppExit()
        bleController.release()
        super.onCleared()
    }

    // =========================================
    // HAPTIC FEEDBACK
    // =========================================

    private fun triggerHaptic(durationMs: Long = 40) {

        try {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                vibrator?.vibrate(
                    VibrationEffect.createOneShot(
                        durationMs,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )

            } else {

                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }

        } catch (_: Exception) {
        }
    }

    // =========================================
    // BUTTON TAP
    // =========================================

    fun onButtonTap(button: ControlButton) {

        triggerHaptic(30)

        when (button.mode) {

            ButtonMode.PULSE -> {

                sendSerialCommand(button.commandPress)

                _activeCommandsDisplay.value =
                    "Sent: ${button.commandPress}"
            }

            ButtonMode.TOGGLE -> {

                val newActiveState =
                    !button.isToggleActive

                val cmd =
                    if (newActiveState) {
                        button.commandPress
                    } else {
                        button.commandRelease
                    }

                sendSerialCommand(cmd)

                _buttons.value = _buttons.value.map {

                    if (it.id == button.id) {
                        it.copy(isToggleActive = newActiveState)
                    } else {
                        it
                    }
                }

                repository.saveButtons(_buttons.value)

                _activeCommandsDisplay.value =
                    if (newActiveState) {
                        "${button.title}: ON"
                    } else {
                        "${button.title}: OFF"
                    }
            }

            ButtonMode.MOMENTARY -> {

                sendSerialCommand(button.commandPress)

                viewModelScope.launch {

                    kotlinx.coroutines.delay(100)

                    sendSerialCommand(button.commandRelease)
                }
            }
        }
    }

    // =========================================
    // BUTTON PRESS DOWN
    // =========================================

    fun onButtonPressDown(button: ControlButton) {

        if (button.mode == ButtonMode.MOMENTARY) {

            triggerHaptic(35)

            sendSerialCommand(button.commandPress)

            _activeCommandsDisplay.value =
                "Holding: ${button.commandPress}"
        }
    }

    // =========================================
    // BUTTON RELEASE
    // =========================================

    fun onButtonPressRelease(button: ControlButton) {

        if (button.mode == ButtonMode.MOMENTARY) {

            sendSerialCommand(button.commandRelease)

            _activeCommandsDisplay.value =
                "Released: ${button.commandRelease}"
        }
    }

    // =========================================
    // BUTTON LONG PRESS
    // =========================================

    fun onButtonLongPress(button: ControlButton) {

        triggerHaptic(90)

        _editingButton.value = button
    }

    fun closeEditDialog() {

        _editingButton.value = null
    }

    // =========================================
    // UPDATE BUTTON POSITION
    // =========================================

    fun updateButtonPosition(
        buttonId: String,
        newXPercent: Float,
        newYPercent: Float
    ) {

        if (_isLayoutLocked.value) return

        var clampedX =
            newXPercent.coerceIn(0.08f, 0.92f)

        var clampedY =
            newYPercent.coerceIn(0.08f, 0.92f)

        if (_isGridSnap.value) {

            clampedX =
                (Math.round(clampedX * 20.0) / 20.0).toFloat()

            clampedY =
                (Math.round(clampedY * 20.0) / 20.0).toFloat()
        }

        _buttons.value = _buttons.value.map {

            if (it.id == buttonId) {
                it.copy(
                    xPercent = clampedX,
                    yPercent = clampedY
                )
            } else {
                it
            }
        }
    }

    fun persistButtons() {

        repository.saveButtons(_buttons.value)
    }

    // =========================================
    // EDIT BUTTON
    // =========================================

    fun saveEditedButton(updated: ControlButton) {

        _buttons.value = _buttons.value.map {

            if (it.id == updated.id) updated else it
        }

        repository.saveButtons(_buttons.value)

        _editingButton.value = null

        triggerHaptic(50)
    }

    // =========================================
    // DELETE BUTTON
    // =========================================

    fun deleteButton(buttonId: String) {

        _buttons.value =
            _buttons.value.filterNot { it.id == buttonId }

        repository.saveButtons(_buttons.value)

        _editingButton.value = null

        triggerHaptic(60)
    }

    // =========================================
    // ADD NEW BUTTON
    // =========================================

    fun addNewButton() {

        val newButton = ControlButton(

            title = "NEW BTN",

            commandPress =
                "CMD_${_buttons.value.size + 1}",

            commandRelease = "",

            mode = ButtonMode.PULSE,

            xPercent = 0.5f,

            yPercent = 0.5f,

            widthDp = 110,

            heightDp = 68,

            iconName = "power",

            colorHex = "#00D2FF"
        )

        _buttons.value = _buttons.value + newButton

        repository.saveButtons(_buttons.value)

        _editingButton.value = newButton

        triggerHaptic(60)
    }

    // =========================================
    // LOAD PRESET
    // =========================================

    fun loadPreset(presetName: String) {

        val newButtons = when (presetName) {

            "Robot Car" ->
                PresetLayouts.getRobotCarPreset()

            "Home Automation" ->
                PresetLayouts.getHomeAutomationPreset()

            "Sensor Monitor" ->
                PresetLayouts.getSensorControlPreset()

            else ->
                emptyList()
        }

        _buttons.value = newButtons

        _activePresetName.value = presetName

        repository.saveButtons(newButtons)

        saveCurrentSettings()

        _showPresetDialog.value = false

        triggerHaptic(50)
    }

    // =========================================
    // LOCK LAYOUT
    // =========================================

    fun toggleLockLayout() {

        _isLayoutLocked.value =
            !_isLayoutLocked.value

        saveCurrentSettings()

        triggerHaptic(40)
    }

    // =========================================
    // GRID SNAP
    // =========================================

    fun toggleGridSnap() {

        _isGridSnap.value =
            !_isGridSnap.value

        saveCurrentSettings()

        triggerHaptic(40)
    }

    // =========================================
    // LINE ENDING
    // =========================================

    fun setLineEnding(ending: String) {

        btController.lineEnding = ending

        saveCurrentSettings()
    }

    // =========================================
    // SAVE SETTINGS
    // =========================================

    private fun saveCurrentSettings() {

        repository.saveSettings(

            DashboardRepository.AppSettings(

                isGridSnap = _isGridSnap.value,

                isLayoutLocked = _isLayoutLocked.value,

                lineEnding = btController.lineEnding,

                activePresetName = _activePresetName.value
            )
        )
    }

    // =========================================
    // BLUETOOTH CONNECTION
    // =========================================

    fun connectWifiAp(ipAddress: String) {
        viewModelScope.launch {
            bleTransportActive = false
            activeBleDevice = null
            wifiTransportActive = false
            btController.disconnect()
            bleController.disconnect()
            _connectionState.value = ConnectionState.Connecting("ESP32 Wi-Fi AP", ipAddress)
            val result = wifiController.connect(ipAddress)
            result.onSuccess { url ->
                wifiTransportActive = true
                _connectionState.value = ConnectionState.Connected("ESP32 Wi-Fi", url, false)
                addTerminalLog("Connected to $url", isOutgoing = false)
                _showConnectSheet.value = false
            }.onFailure { error ->
                wifiTransportActive = false
                _connectionState.value = ConnectionState.Error("Wi-Fi connection failed: ${error.message}")
                addTerminalLog("Wi-Fi ERROR: ${error.message}", isOutgoing = false)
            }
        }
    }

    fun connectDevice(device: BluetoothDeviceModel) {

        wifiTransportActive = false
        bleTransportActive = false
        activeBleDevice = null
        bleController.disconnect()
        btController.connectToDevice(device)

        _showConnectSheet.value = false

        triggerHaptic(50)
    }

    fun startBleScan() {
        btController.disconnect()
        wifiTransportActive = false
        bleTransportActive = false
        bleController.startScan()
    }

    fun stopBleScan() {
        bleController.stopScan()
    }

    fun connectBleDevice(device: BluetoothDeviceModel) {
        wifiTransportActive = false
        btController.disconnect()
        bleTransportActive = true
        _connectionState.value = ConnectionState.Connecting(device.name, device.address)
        activeBleDevice = device
        bleController.connect(device)
        _showConnectSheet.value = false
        triggerHaptic(50)
    }

    fun disconnectDevice() {
        if (bleTransportActive) {
            bleTransportActive = false
            activeBleDevice = null
            bleController.disconnect()
            _connectionState.value = ConnectionState.Disconnected
        } else if (wifiTransportActive) {
            wifiTransportActive = false
            viewModelScope.launch { wifiController.disconnect() }
            _connectionState.value = ConnectionState.Disconnected
        } else {
            btController.disconnect()
        }
        triggerHaptic(40)
    }

    fun startScan() {

        btController.startScan()
    }

    fun stopScan() {

        btController.stopScan()
    }

    fun refreshPairedDevices() {

        btController.refreshPairedDevices()
    }

    // =========================================
    // SEND BLUETOOTH COMMAND
    // =========================================

    fun sendSerialCommand(command: String) {

        if (command.isEmpty()) return

        addTerminalLog(
            command,
            isOutgoing = true
        )

        if (bleTransportActive) {
            val ok = bleController.send(command)
            if (!ok) addTerminalLog("BLE write failed: check connection/service", isOutgoing = false)
        } else if (wifiTransportActive) {
            viewModelScope.launch {
                val result = wifiController.send(command)
                result.onSuccess { addTerminalLog("HTTP OK: $it", isOutgoing = false) }
                    .onFailure { addTerminalLog("HTTP ERROR: ${it.message}", isOutgoing = false) }
            }
        } else {
            btController.sendCommand(
                command,
                appendNewline = true
            )
        }
    }

    // =========================================
    // TERMINAL LOG
    // =========================================

    private fun addTerminalLog(
        message: String,
        isOutgoing: Boolean
    ) {

        val log = TerminalLog(

            timestamp = timeFormat.format(Date()),

            message = message,

            isOutgoing = isOutgoing
        )

        val current =
            _terminalLogs.value.toMutableList()

        if (current.size > 200) {

            current.removeAt(0)
        }

        current.add(log)

        _terminalLogs.value = current
    }

    fun clearTerminalLogs() {

        _terminalLogs.value = emptyList()

        triggerHaptic(30)
    }

    // =========================================
    // CONNECT SHEET
    // =========================================

    fun openConnectSheet() {

        btController.refreshPairedDevices()

        _showConnectSheet.value = true

        triggerHaptic(30)
    }

    fun closeConnectSheet() {

        _showConnectSheet.value = false
    }

    // =========================================
    // TERMINAL SHEET
    // =========================================

    fun openTerminalSheet() {

        _showTerminalSheet.value = true

        triggerHaptic(30)
    }

    fun closeTerminalSheet() {

        _showTerminalSheet.value = false
    }

    // =========================================
    // PRESET DIALOG
    // =========================================

    fun openPresetDialog() {

        _showPresetDialog.value = true

        triggerHaptic(30)
    }

    fun closePresetDialog() {

        _showPresetDialog.value = false
    }
}
