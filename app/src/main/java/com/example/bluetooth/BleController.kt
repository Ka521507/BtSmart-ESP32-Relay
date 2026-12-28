package com.example.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.model.BluetoothDeviceModel
import com.example.model.DeviceType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * BLE GATT transport for the ESP32 firmware.
 * UUIDs must match the ESP32 firmware:
 * Service ...9001, RX(write) ...9002, TX(notify) ...9003.
 */
class BleController(private val context: Context) {
    companion object {
        private const val TAG = "BleController"
        val SERVICE_UUID: UUID = UUID.fromString("12345678-1234-1234-1234-123456789001")
        val RX_UUID: UUID = UUID.fromString("12345678-1234-1234-1234-123456789002")
        val TX_UUID: UUID = UUID.fromString("12345678-1234-1234-1234-123456789003")
        val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    }

    private val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter get() = manager.adapter
    private val _devices = MutableStateFlow<List<BluetoothDeviceModel>>(emptyList())
    val devices: StateFlow<List<BluetoothDeviceModel>> = _devices.asStateFlow()
    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
    private val _messages = MutableStateFlow<String?>(null)
    val messages: StateFlow<String?> = _messages.asStateFlow()

    private var gatt: BluetoothGatt? = null
    private var rx: BluetoothGattCharacteristic? = null
    private var scanning = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val stopScanTask = Runnable { stopScan() }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val name = result.scanRecord?.deviceName ?: runCatching { device.name }.getOrNull() ?: "BLE device"
            val item = BluetoothDeviceModel(name, device.address, false, result.rssi,
                if (name.contains("ESP32", true)) DeviceType.ESP32 else DeviceType.BLE_GENERIC)
            _devices.value = (_devices.value.filterNot { it.address == item.address } + item)
        }
        override fun onScanFailed(errorCode: Int) {
            scanning = false
            _isScanning.value = false
            _messages.value = "BLE scan failed: $errorCode"
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (scanning) return
        val scanner = adapter?.bluetoothLeScanner ?: run {
            _messages.value = "Bluetooth LE scanner unavailable"
            return
        }
        _devices.value = emptyList()
        scanning = true
        _isScanning.value = true
        try {
            scanner.startScan(scanCallback)
            mainHandler.removeCallbacks(stopScanTask)
            mainHandler.postDelayed(stopScanTask, 12000L)
        } catch (e: Exception) {
            scanning = false
            _isScanning.value = false
            _messages.value = "BLE scan error: ${e.message}"
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        if (!scanning) return
        mainHandler.removeCallbacks(stopScanTask)
        runCatching { adapter?.bluetoothLeScanner?.stopScan(scanCallback) }
        scanning = false
        _isScanning.value = false
    }

    @SuppressLint("MissingPermission")
    fun connect(deviceModel: BluetoothDeviceModel) {
        stopScan()
        disconnect()
        val device = try { adapter?.getRemoteDevice(deviceModel.address) } catch (e: Exception) { null }
        if (device == null) {
            _messages.value = "BLE device not found"
            return
        }
        try {
            gatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                device.connectGatt(context, false, callback, BluetoothDevice.TRANSPORT_LE)
            } else {
                device.connectGatt(context, false, callback)
            }
            _messages.value = "Connecting BLE: ${deviceModel.name}"
        } catch (e: Exception) {
            _messages.value = "BLE connect error: ${e.message}"
        }
    }

    private val callback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
                _connected.value = false
                g.discoverServices()
            } else {
                _connected.value = false
                rx = null
                _messages.value = if (status == BluetoothGatt.GATT_SUCCESS) "BLE disconnected" else "BLE GATT error: $status"
                runCatching { g.close() }
                if (gatt === g) gatt = null
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                _messages.value = "BLE service discovery failed: $status"
                return
            }
            val service = g.getService(SERVICE_UUID)
            rx = service?.getCharacteristic(RX_UUID)
            val tx = service?.getCharacteristic(TX_UUID)
            if (service == null || rx == null || tx == null) {
                _connected.value = false
                _messages.value = "ESP32 BLE service UUID mismatch"
                return
            }
            _connected.value = true
            g.setCharacteristicNotification(tx, true)
            val descriptor = tx.getDescriptor(CCCD_UUID)
            if (descriptor != null) {
                if (Build.VERSION.SDK_INT >= 33) {
                    g.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
                } else {
                    @Suppress("DEPRECATION")
                    descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    @Suppress("DEPRECATION")
                    g.writeDescriptor(descriptor)
                }
            }
            _messages.value = "BLE connected"
        }

        @Deprecated("Deprecated on newer Android")
        override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (characteristic.uuid == TX_UUID) {
                @Suppress("DEPRECATION")
                _messages.value = characteristic.value?.toString(Charsets.UTF_8)
            }
        }

        override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
            if (characteristic.uuid == TX_UUID) _messages.value = value.toString(Charsets.UTF_8)
        }
    }

    @SuppressLint("MissingPermission")
    fun send(command: String): Boolean {
        val g = gatt ?: return false
        val characteristic = rx ?: return false
        val bytes = command.toByteArray(Charsets.UTF_8)
        return try {
            if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(characteristic, bytes, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) == BluetoothGatt.GATT_SUCCESS
            } else {
                @Suppress("DEPRECATION")
                characteristic.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                @Suppress("DEPRECATION")
                characteristic.value = bytes
                @Suppress("DEPRECATION")
                g.writeCharacteristic(characteristic)
            }
        } catch (e: Exception) {
            _messages.value = "BLE write error: ${e.message}"
            false
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        stopScan()
        runCatching { gatt?.disconnect() }
        runCatching { gatt?.close() }
        gatt = null
        rx = null
        _connected.value = false
    }

    fun release() = disconnect()
}
