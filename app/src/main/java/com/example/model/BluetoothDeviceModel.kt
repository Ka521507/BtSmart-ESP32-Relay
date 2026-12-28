package com.example.model

data class BluetoothDeviceModel(
    val name: String,
    val address: String,
    val isBonded: Boolean = false,
    val rssi: Int = 0,
    val deviceType: DeviceType = DeviceType.UNKNOWN
)

enum class DeviceType {
    HC05,
    HC06,
    ESP32,
    ARDUINO,
    BLE_GENERIC,
    UNKNOWN
}

sealed class ConnectionState {
    data object Disconnected : ConnectionState()
    data class Connecting(val deviceName: String, val address: String) : ConnectionState()
    data class Connected(val deviceName: String, val address: String, val isDemo: Boolean = false) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

data class TerminalLog(
    val id: Long = System.currentTimeMillis(),
    val timestamp: String,
    val message: String,
    val isOutgoing: Boolean // true = sent by app, false = received from Arduino/ESP32
)
