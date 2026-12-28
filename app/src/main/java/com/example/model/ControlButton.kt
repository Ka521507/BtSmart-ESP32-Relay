package com.example.model

import java.util.UUID

enum class ButtonMode {
    PULSE,
    MOMENTARY,
    TOGGLE
}

enum class ButtonShapeStyle {
    ROUNDED_RECT,
    PILL,
    CIRCLE
}

data class ControlButton(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Button",
    val commandPress: String = "1",
    val commandRelease: String = "0",
    val mode: ButtonMode = ButtonMode.PULSE,
    val xPercent: Float = 0.5f,
    val yPercent: Float = 0.5f,
    val widthDp: Int = 110,
    val heightDp: Int = 68,
    val iconName: String = "power",
    val colorHex: String = "#00D2FF",
    val isToggleActive: Boolean = false,
    val shape: ButtonShapeStyle = ButtonShapeStyle.ROUNDED_RECT
)

object PresetLayouts {

    fun getRobotCarPreset(): List<ControlButton> {
        return listOf(
            ControlButton(
                id = "car_forward",
                title = "FORWARD",
                commandPress = "F",
                commandRelease = "S",
                mode = ButtonMode.MOMENTARY,
                xPercent = 0.5f,
                yPercent = 0.22f,
                widthDp = 110,
                heightDp = 68,
                iconName = "arrow_up",
                colorHex = "#00E5FF"
            ),
            ControlButton(
                id = "car_left",
                title = "LEFT",
                commandPress = "L",
                commandRelease = "S",
                mode = ButtonMode.MOMENTARY,
                xPercent = 0.20f,
                yPercent = 0.38f,
                widthDp = 100,
                heightDp = 68,
                iconName = "arrow_left",
                colorHex = "#00E5FF"
            ),
            ControlButton(
                id = "car_stop",
                title = "STOP",
                commandPress = "S",
                commandRelease = "S",
                mode = ButtonMode.PULSE,
                xPercent = 0.5f,
                yPercent = 0.38f,
                widthDp = 100,
                heightDp = 68,
                iconName = "stop",
                colorHex = "#FF3D71"
            ),
            ControlButton(
                id = "car_right",
                title = "RIGHT",
                commandPress = "R",
                commandRelease = "S",
                mode = ButtonMode.MOMENTARY,
                xPercent = 0.80f,
                yPercent = 0.38f,
                widthDp = 100,
                heightDp = 68,
                iconName = "arrow_right",
                colorHex = "#00E5FF"
            ),
            ControlButton(
                id = "car_back",
                title = "BACKWARD",
                commandPress = "B",
                commandRelease = "S",
                mode = ButtonMode.MOMENTARY,
                xPercent = 0.5f,
                yPercent = 0.54f,
                widthDp = 110,
                heightDp = 68,
                iconName = "arrow_down",
                colorHex = "#00E5FF"
            ),
            ControlButton(
                id = "car_light",
                title = "LIGHTS",
                commandPress = "W",
                commandRelease = "w",
                mode = ButtonMode.TOGGLE,
                xPercent = 0.25f,
                yPercent = 0.72f,
                widthDp = 115,
                heightDp = 64,
                iconName = "lightbulb",
                colorHex = "#FFD600"
            ),
            ControlButton(
                id = "car_horn",
                title = "HORN",
                commandPress = "V",
                commandRelease = "v",
                mode = ButtonMode.MOMENTARY,
                xPercent = 0.75f,
                yPercent = 0.72f,
                widthDp = 115,
                heightDp = 64,
                iconName = "horn",
                colorHex = "#00E676"
            )
        )
    }

    // =========================================
    // HOME AUTOMATION - 8 RELAY CONTROLLER
    // Arduino Nano + HC-05
    // =========================================

    fun getHomeAutomationPreset(): List<ControlButton> {
        return listOf(
            ControlButton(
                id = "step_next",
                title = "NEXT STEP",
                commandPress = "a",
                commandRelease = "",
                mode = ButtonMode.PULSE,
                xPercent = 0.50f,
                yPercent = 0.12f,
                widthDp = 150,
                heightDp = 76,
                iconName = "play",
                colorHex = "#00D2FF"
            ),
            ControlButton(
                id = "step_1",
                title = "STEP 1",
                commandPress = "g",
                commandRelease = "",
                mode = ButtonMode.PULSE,
                xPercent = 0.28f,
                yPercent = 0.26f,
                widthDp = 150,
                heightDp = 76,
                iconName = "speed",
                colorHex = "#00E676"
            ),
            ControlButton(
                id = "step_2",
                title = "STEP 2",
                commandPress = "h",
                commandRelease = "",
                mode = ButtonMode.PULSE,
                xPercent = 0.72f,
                yPercent = 0.26f,
                widthDp = 150,
                heightDp = 76,
                iconName = "speed",
                colorHex = "#00E676"
            ),
            ControlButton(
                id = "step_3",
                title = "STEP 3",
                commandPress = "i",
                commandRelease = "",
                mode = ButtonMode.PULSE,
                xPercent = 0.28f,
                yPercent = 0.39f,
                widthDp = 150,
                heightDp = 76,
                iconName = "speed",
                colorHex = "#00E676"
            ),
            ControlButton(
                id = "step_4",
                title = "STEP 4",
                commandPress = "j",
                commandRelease = "",
                mode = ButtonMode.PULSE,
                xPercent = 0.72f,
                yPercent = 0.39f,
                widthDp = 150,
                heightDp = 76,
                iconName = "speed",
                colorHex = "#00E676"
            ),
            ControlButton(
                id = "step_off",
                title = "STEP OFF",
                commandPress = "k",
                commandRelease = "",
                mode = ButtonMode.PULSE,
                xPercent = 0.28f,
                yPercent = 0.52f,
                widthDp = 150,
                heightDp = 76,
                iconName = "stop",
                colorHex = "#FF3D71"
            ),
            ControlButton(
                id = "relay_4",
                title = "RELAY 4",
                commandPress = "b",
                commandRelease = "b",
                mode = ButtonMode.TOGGLE,
                xPercent = 0.72f,
                yPercent = 0.52f,
                widthDp = 150,
                heightDp = 76,
                iconName = "lightbulb",
                colorHex = "#FF9100"
            ),
            ControlButton(
                id = "relay_5",
                title = "RELAY 5",
                commandPress = "c",
                commandRelease = "c",
                mode = ButtonMode.TOGGLE,
                xPercent = 0.28f,
                yPercent = 0.65f,
                widthDp = 150,
                heightDp = 76,
                iconName = "lightbulb",
                colorHex = "#FF9100"
            ),
            ControlButton(
                id = "relay_6",
                title = "RELAY 6",
                commandPress = "d",
                commandRelease = "d",
                mode = ButtonMode.TOGGLE,
                xPercent = 0.72f,
                yPercent = 0.65f,
                widthDp = 150,
                heightDp = 76,
                iconName = "lightbulb",
                colorHex = "#FF9100"
            ),
            ControlButton(
                id = "relay_7",
                title = "RELAY 7",
                commandPress = "e",
                commandRelease = "e",
                mode = ButtonMode.TOGGLE,
                xPercent = 0.28f,
                yPercent = 0.78f,
                widthDp = 150,
                heightDp = 76,
                iconName = "lightbulb",
                colorHex = "#FF9100"
            ),
            ControlButton(
                id = "relay_8",
                title = "RELAY 8",
                commandPress = "f",
                commandRelease = "f",
                mode = ButtonMode.TOGGLE,
                xPercent = 0.72f,
                yPercent = 0.78f,
                widthDp = 150,
                heightDp = 76,
                iconName = "lightbulb",
                colorHex = "#FF9100"
            )
        )
    }

    fun getSensorControlPreset(): List<ControlButton> {
        return listOf(
            ControlButton(
                id = "sensor_temp",
                title = "GET TEMP",
                commandPress = "READ_TEMP",
                commandRelease = "",
                mode = ButtonMode.PULSE,
                xPercent = 0.30f,
                yPercent = 0.28f,
                widthDp = 135,
                heightDp = 70,
                iconName = "thermostat",
                colorHex = "#FF9100"
            ),
            ControlButton(
                id = "sensor_dist",
                title = "GET DISTANCE",
                commandPress = "READ_DIST",
                commandRelease = "",
                mode = ButtonMode.PULSE,
                xPercent = 0.70f,
                yPercent = 0.28f,
                widthDp = 135,
                heightDp = 70,
                iconName = "radar",
                colorHex = "#00E5FF"
            ),
            ControlButton(
                id = "sensor_stream",
                title = "AUTO STREAM",
                commandPress = "STREAM_ON",
                commandRelease = "STREAM_OFF",
                mode = ButtonMode.TOGGLE,
                xPercent = 0.50f,
                yPercent = 0.48f,
                widthDp = 150,
                heightDp = 70,
                iconName = "sensors",
                colorHex = "#00E676"
            ),
            ControlButton(
                id = "sensor_buzzer",
                title = "BEEP BUZZER",
                commandPress = "BEEP",
                commandRelease = "",
                mode = ButtonMode.PULSE,
                xPercent = 0.50f,
                yPercent = 0.68f,
                widthDp = 140,
                heightDp = 68,
                iconName = "horn",
                colorHex = "#E040FB"
            )
        )
    }
}
