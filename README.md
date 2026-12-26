# BtSmart ESP32 8 Relay Controller

This project extends the original BtSmart Compose app with three transports:
1. Wi-Fi AP / HTTP (ESP32 soft AP at `192.168.4.1`)
2. Bluetooth Classic SPP (existing HC-05/HC-06/ESP32 SPP path)
3. BLE GATT (ESP32 service/characteristic UUIDs below)

The original dashboard, editable/custom buttons, draggable layout, presets and terminal UI are retained.

## ESP32 firmware compatibility

Use the ESP32-WROOM-32D firmware with:
- Wi-Fi SSID: `ESP32_8Relay`
- Wi-Fi password: `12345678`
- HTTP status: `GET /status`
- HTTP step: `GET /step?value=0..4`
- HTTP next: `GET /next`
- HTTP extra relay: `GET /relay?id=4..8&state=0|1`

BLE UUIDs:
- Service: `12345678-1234-1234-1234-123456789001`
- RX (Write): `12345678-1234-1234-1234-123456789002`
- TX (Notify): `12345678-1234-1234-1234-123456789003`

The app sends the same command strings used by the ESP32 firmware (`a`, `g`..`k`, `b`..`f`, `step0`..`step4`, `r4on`..`r8off`).

## Build

Open this folder in Android Studio or import it into a Gradle-capable Android IDE.
Use JDK 17 and the Android Gradle Plugin / Gradle versions declared in the project.
Build the debug APK with:

```bash
gradle :app:assembleDebug
```

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

A GitHub Actions workflow is included to build the APK in GitHub's hosted Android environment.

## First connection

- Wi-Fi: connect the phone to `ESP32_8Relay`, then connect in the app using `192.168.4.1`.
- Bluetooth Classic: pair the ESP32 SPP device in Android Bluetooth settings, then choose it in the app.
- BLE: open the connection dialog, tap **Scan BLE**, then select `ESP32_8Relay`.

Android asks for Bluetooth permissions at runtime. Allow Nearby Devices; on Android 11 and earlier, allow location for BLE scanning.

## Important

This source package has not been built on the user's Android phone or tested against their physical ESP32 hardware. Verify compilation and test with relays disconnected from mains first. Do not connect mains loads until the 5 V active-low relay inputs are confirmed electrically compatible with the ESP32 3.3 V GPIO interface.
