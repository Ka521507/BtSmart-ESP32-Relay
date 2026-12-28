package com.example.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.util.Log
import com.example.model.BluetoothDeviceModel
import com.example.model.ConnectionState
import com.example.model.DeviceType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class BtController(private val context: Context) {

    companion object {
        private const val TAG = "BtController"
        private const val PREFS_NAME = "bt_smart_connection"
        private const val KEY_LAST_ADDRESS = "last_device_address"
        private const val KEY_LAST_NAME = "last_device_name"
        private const val RECONNECT_DELAY = 3000L

        val SPP_UUID: UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private val scope =
        CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val prefs =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager

    private val bluetoothAdapter: BluetoothAdapter? =
        bluetoothManager?.adapter

    private val _connectionState =
        MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)

    val connectionState: StateFlow<ConnectionState> =
        _connectionState.asStateFlow()

    private val _pairedDevices =
        MutableStateFlow<List<BluetoothDeviceModel>>(emptyList())

    val pairedDevices: StateFlow<List<BluetoothDeviceModel>> =
        _pairedDevices.asStateFlow()

    private val _scannedDevices =
        MutableStateFlow<List<BluetoothDeviceModel>>(emptyList())

    val scannedDevices: StateFlow<List<BluetoothDeviceModel>> =
        _scannedDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)

    val isScanning: StateFlow<Boolean> =
        _isScanning.asStateFlow()

    private val _incomingMessages =
        MutableSharedFlow<String>(extraBufferCapacity = 64)

    val incomingMessages: SharedFlow<String> =
        _incomingMessages.asSharedFlow()

    @Volatile
    private var pendingSocket: BluetoothSocket? = null

    private var activeSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private var inputStream: InputStream? = null

    private var readJob: Job? = null
    private var connectJob: Job? = null
    private var reconnectJob: Job? = null
    private var demoTelemetryJob: Job? = null

    @Volatile
    private var isDemoMode = false

    @Volatile
    private var autoReconnectEnabled = false

    @Volatile
    private var manualDisconnect = false

    var lineEnding: String = "\n"

    init {
        refreshPairedDevices()
    }

    fun isBluetoothSupported(): Boolean =
        bluetoothAdapter != null

    @SuppressLint("MissingPermission")
    fun isBluetoothEnabled(): Boolean =
        bluetoothAdapter?.isEnabled == true

    @SuppressLint("MissingPermission")
    fun refreshPairedDevices() {
        try {
            val devices = mutableListOf<BluetoothDeviceModel>()

            bluetoothAdapter?.bondedDevices?.forEach { device ->
                devices.add(
                    BluetoothDeviceModel(
                        name = device.name ?: "Unknown Device",
                        address = device.address,
                        isBonded = true,
                        deviceType = detectDeviceType(device.name ?: "")
                    )
                )
            }

            _pairedDevices.value = devices

        } catch (e: Exception) {
            Log.e(TAG, "Error fetching paired devices", e)
            _pairedDevices.value = emptyList()
        }
    }

    private fun detectDeviceType(name: String): DeviceType {
        val upper = name.uppercase()

        return when {
            upper.contains("HC-05") || upper.contains("HC05") ->
                DeviceType.HC05

            upper.contains("HC-06") || upper.contains("HC06") ->
                DeviceType.HC06

            upper.contains("ESP32") || upper.contains("ESP-32") ->
                DeviceType.ESP32

            upper.contains("ARDUINO") ->
                DeviceType.ARDUINO

            else -> DeviceType.UNKNOWN
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (_isScanning.value) return

        _scannedDevices.value = emptyList()
        _isScanning.value = true

        scope.launch {
            try {
                bluetoothAdapter?.startDiscovery()
            } catch (e: Exception) {
                Log.w(TAG, "Could not start discovery: ${e.message}")
            }

            delay(1500)


            delay(3000)
            _isScanning.value = false
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        _isScanning.value = false

        try {
            bluetoothAdapter?.cancelDiscovery()
        } catch (_: Exception) {
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(deviceModel: BluetoothDeviceModel) {

        manualDisconnect = false

        reconnectJob?.cancel()
        reconnectJob = null

        if (deviceModel.name.contains("(Demo)")) {
            autoReconnectEnabled = false
            disconnectSocketOnly()
            connectDemoDevice(deviceModel)
            return
        }

        prefs.edit()
            .putString(KEY_LAST_ADDRESS, deviceModel.address)
            .putString(KEY_LAST_NAME, deviceModel.name)
            .apply()

        autoReconnectEnabled = true

        disconnectSocketOnly()
        connectRealDevice(deviceModel)
    }

    @SuppressLint("MissingPermission")
    fun connectToLastDevice() {

        if (manualDisconnect) return

        if (activeSocket?.isConnected == true) return

        if (connectJob?.isActive == true) return

        if (reconnectJob?.isActive == true) return

        val address = prefs.getString(KEY_LAST_ADDRESS, null) ?: return

        val name = prefs.getString(KEY_LAST_NAME, "Bluetooth Device")
            ?: "Bluetooth Device"

        val adapter = bluetoothAdapter ?: return

        if (!adapter.isEnabled) return

        autoReconnectEnabled = true

        val deviceModel = BluetoothDeviceModel(
            name = name,
            address = address,
            isBonded = true,
            deviceType = detectDeviceType(name)
        )

        connectRealDevice(deviceModel)
    }

    @SuppressLint("MissingPermission")
    private fun connectRealDevice(deviceModel: BluetoothDeviceModel) {

        if (!autoReconnectEnabled) return

        connectJob?.cancel()

        connectJob = scope.launch {

            _connectionState.value =
                ConnectionState.Connecting(
                    deviceModel.name,
                    deviceModel.address
                )

            try {
                val adapter = bluetoothAdapter
                    ?: throw IOException("Bluetooth not supported")

                if (!adapter.isEnabled) {
                    throw IOException("Bluetooth is turned off")
                }

                adapter.cancelDiscovery()

                val device: BluetoothDevice =
                    adapter.getRemoteDevice(deviceModel.address)

                val socket = try {
                    device.createRfcommSocketToServiceRecord(SPP_UUID)
                } catch (e: Exception) {
                    val method = device.javaClass.getMethod(
                        "createRfcommSocket",
                        Int::class.javaPrimitiveType
                    )
                    method.invoke(device, 1) as BluetoothSocket
                }

                pendingSocket = socket

                socket.connect()

                pendingSocket = null

                if (!autoReconnectEnabled) {
                    socket.close()
                    return@launch
                }

                activeSocket = socket
                outputStream = socket.outputStream
                inputStream = socket.inputStream
                isDemoMode = false

                _connectionState.value =
                    ConnectionState.Connected(
                        deviceModel.name,
                        deviceModel.address,
                        isDemo = false
                    )

                _incomingMessages.emit(
                    "[Connected to ${deviceModel.name}]"
                )

                startListeningForData()

            } catch (e: Exception) {

                Log.e(TAG, "Bluetooth connection failed", e)

                closeSocketResources()

                if (autoReconnectEnabled && !manualDisconnect) {

                    _connectionState.value =
                        ConnectionState.Disconnected

                    _incomingMessages.emit(
                        "[Connection failed. Retrying...]"
                    )

                    scheduleReconnect(deviceModel)
                }
            }
        }
    }

    private fun scheduleReconnect(deviceModel: BluetoothDeviceModel) {

        if (!autoReconnectEnabled || manualDisconnect) return

        if (reconnectJob?.isActive == true) return

        reconnectJob = scope.launch {

            while (
                isActive &&
                autoReconnectEnabled &&
                !manualDisconnect
            ) {
                delay(RECONNECT_DELAY)

                if (!autoReconnectEnabled || manualDisconnect) {
                    break
                }

                if (activeSocket?.isConnected == true) {
                    break
                }

                Log.d(TAG, "Trying Bluetooth reconnect...")

                connectRealDevice(deviceModel)

                connectJob?.join()

                if (activeSocket?.isConnected == true) {
                    break
                }
            }
        }
    }

    private fun connectDemoDevice(deviceModel: BluetoothDeviceModel) {

        disconnectSocketOnly()

        scope.launch {
            delay(800)

            isDemoMode = true

            _connectionState.value =
                ConnectionState.Connected(
                    deviceModel.name,
                    deviceModel.address,
                    isDemo = true
                )

            _incomingMessages.emit(
                "[bt Smart Simulator Connected to ${deviceModel.name}]"
            )

            _incomingMessages.emit(
                "[Arduino/ESP32 Ready: Baud 9600, 8-N-1]"
            )

            demoTelemetryJob?.cancel()

            demoTelemetryJob = scope.launch {
                var temp = 27.0

                while (isActive && isDemoMode) {
                    delay(5000)

                    temp += (Math.random() - 0.5) * 0.8

                    val dist = 20.0 + Math.random() * 30.0

                    val telemetry = String.format(
                        "SENSOR: Temp=%.1f°C, Dist=%.1fcm, Ping=OK",
                        temp,
                        dist
                    )

                    _incomingMessages.emit(telemetry)
                }
            }
        }
    }

    private fun startListeningForData() {

        readJob?.cancel()

        readJob = scope.launch {

            val buffer = ByteArray(1024)
            val stringBuilder = StringBuilder()

            while (
                isActive &&
                activeSocket?.isConnected == true
            ) {
                try {
                    val bytesRead =
                        inputStream?.read(buffer) ?: -1

                    if (bytesRead > 0) {

                        val chunk = String(
                            buffer,
                            0,
                            bytesRead
                        )

                        stringBuilder.append(chunk)

                        var newlineIndex: Int

                        while (
                            stringBuilder.indexOf('\n')
                                .also { newlineIndex = it } >= 0
                        ) {
                            val line = stringBuilder
                                .substring(0, newlineIndex)
                                .trimEnd('\r', '\n')

                            stringBuilder.delete(
                                0,
                                newlineIndex + 1
                            )

                            if (line.isNotEmpty()) {
                                _incomingMessages.emit(line)
                            }
                        }

                    } else if (bytesRead == -1) {
                        break
                    }

                } catch (e: IOException) {
                    Log.w(TAG, "Bluetooth read interrupted: ${e.message}")
                    break
                }
            }

            if (!isDemoMode && autoReconnectEnabled) {

                closeSocketResources()

                _connectionState.value =
                    ConnectionState.Disconnected

                _incomingMessages.emit(
                    "[Device disconnected. Reconnecting...]"
                )

                val address =
                    prefs.getString(KEY_LAST_ADDRESS, null)

                val name =
                    prefs.getString(KEY_LAST_NAME, "Bluetooth Device")
                        ?: "Bluetooth Device"

                if (address != null) {

                    val deviceModel = BluetoothDeviceModel(
                        name = name,
                        address = address,
                        isBonded = true,
                        deviceType = detectDeviceType(name)
                    )

                    scheduleReconnect(deviceModel)
                }
            }
        }
    }

    fun sendCommand(
        command: String,
        appendNewline: Boolean = true
    ): Boolean {

        if (command.isEmpty()) return false

        val formattedCommand =
            if (appendNewline) command + lineEnding else command

        if (isDemoMode) {

            scope.launch {
                val clean = command.trim()

                val response = when {
                    clean.equals("F", true) ->
                        "ACK: MOTORS_FORWARD (PWM 255)"

                    clean.equals("B", true) ->
                        "ACK: MOTORS_BACKWARD (PWM 255)"

                    clean.equals("L", true) ->
                        "ACK: STEER_LEFT"

                    clean.equals("R", true) ->
                        "ACK: STEER_RIGHT"

                    clean.equals("S", true) ->
                        "ACK: MOTORS_STOP"

                    clean.contains("L1_ON") ->
                        "RELAY 1: ON [State=1]"

                    clean.contains("L1_OFF") ->
                        "RELAY 1: OFF [State=0]"

                    clean.contains("FAN_ON") ->
                        "FAN RELAY: ON (Speed HIGH)"

                    clean.contains("FAN_OFF") ->
                        "FAN RELAY: OFF"

                    clean.contains("READ_TEMP") ->
                        "TEMP_SENSOR: 28.3 °C (DHT22 OK)"

                    clean.contains("READ_DIST") ->
                        "HC-SR04: Distance = 41.5 cm"

                    clean.contains("BEEP") ->
                        "BUZZER: BEEP 1000Hz (200ms)"

                    clean.contains("1") ->
                        "PIN 13: HIGH"

                    clean.contains("0") ->
                        "PIN 13: LOW"

                    else ->
                        "Arduino Echo: $clean (Received)"
                }

                delay(120)
                _incomingMessages.emit(response)
            }

            return true
        }

        val out = outputStream ?: return false

        return try {
            out.write(formattedCommand.toByteArray(Charsets.UTF_8))
            out.flush()
            true

        } catch (e: IOException) {

            Log.e(TAG, "Failed to send command: ${e.message}")

            _connectionState.value =
                ConnectionState.Error(
                    "Send failed: ${e.localizedMessage}"
                )

            false
        }
    }

    fun disconnect() {

        manualDisconnect = true
        autoReconnectEnabled = false

        reconnectJob?.cancel()
        reconnectJob = null

        connectJob?.cancel()
        connectJob = null

        disconnectSocketOnly()

        _connectionState.value =
            ConnectionState.Disconnected
    }

    // Called when the ViewModel is permanently destroyed.
    // Saved Bluetooth address/name are not deleted.
    fun releaseForAppExit() {

        manualDisconnect = true
        autoReconnectEnabled = false

        reconnectJob?.cancel()
        reconnectJob = null

        connectJob?.cancel()
        connectJob = null

        readJob?.cancel()
        readJob = null

        demoTelemetryJob?.cancel()
        demoTelemetryJob = null

        closeSocketResources()

        isDemoMode = false

        scope.cancel()
    }

    private fun disconnectSocketOnly() {

        demoTelemetryJob?.cancel()
        demoTelemetryJob = null

        readJob?.cancel()
        readJob = null

        closeSocketResources()

        isDemoMode = false
    }

    private fun closeSocketResources() {

        try {
            outputStream?.close()
        } catch (_: Exception) {
        }

        try {
            inputStream?.close()
        } catch (_: Exception) {
        }

        try {
            pendingSocket?.close()
        } catch (_: Exception) {
        }

        try {
            activeSocket?.close()
        } catch (_: Exception) {
        }

        pendingSocket = null
        outputStream = null
        inputStream = null
        activeSocket = null
    }
}
