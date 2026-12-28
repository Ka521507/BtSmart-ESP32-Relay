
package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.ModeFanOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.ui.graphics.vector.ImageVector

object IconHelper {
    val AVAILABLE_ICONS = listOf(
        "power" to "Power",
        "lightbulb" to "Light",
        "arrow_up" to "Up",
        "arrow_down" to "Down",
        "arrow_left" to "Left",
        "arrow_right" to "Right",
        "stop" to "Stop",
        "play" to "Play",
        "fan" to "Fan",
        "water" to "Pump",
        "horn" to "Horn",
        "radar" to "Radar/Distance",
        "thermostat" to "Temperature",
        "sensors" to "Sensor",
        "speed" to "Speed",
        "bolt" to "Flash",
        "car" to "Vehicle",
        "lock" to "Lock",
        "unlock" to "Unlock"
    )

    fun getIcon(name: String): ImageVector {
        return when (name.lowercase()) {
            "power" -> Icons.Filled.PowerSettingsNew
            "lightbulb" -> Icons.Filled.Lightbulb
            "arrow_up" -> Icons.Filled.ArrowUpward
            "arrow_down" -> Icons.Filled.ArrowDownward
            "arrow_left" -> Icons.AutoMirrored.Filled.ArrowBack
            "arrow_right" -> Icons.AutoMirrored.Filled.ArrowForward
            "stop" -> Icons.Filled.Stop
            "play" -> Icons.Filled.PlayArrow
            "fan" -> Icons.Filled.ModeFanOff
            "water" -> Icons.Filled.WaterDrop
            "horn" -> Icons.AutoMirrored.Filled.VolumeUp
            "radar" -> Icons.Filled.Radar
            "thermostat" -> Icons.Filled.Thermostat
            "sensors" -> Icons.Filled.Sensors
            "speed" -> Icons.Filled.Speed
            "bolt", "flash" -> Icons.Filled.FlashOn
            "car" -> Icons.Filled.DirectionsCar
            "lock" -> Icons.Filled.Lock
            "unlock" -> Icons.Filled.LockOpen
            else -> Icons.Filled.Widgets
        }
    }
}
