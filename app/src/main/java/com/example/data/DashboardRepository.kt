package com.example.data

import android.content.Context
import com.example.model.ButtonMode
import com.example.model.ButtonShapeStyle
import com.example.model.ControlButton
import com.example.model.PresetLayouts
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class DashboardRepository(private val context: Context) {

    private val buttonsFile: File
        get() = File(context.filesDir, "bt_smart_buttons.json")

    private val prefsFile: File
        get() = File(context.filesDir, "bt_smart_prefs.json")

    // =========================================
    // LOAD BUTTONS
    // =========================================

    fun loadButtons(): List<ControlButton> {

        if (!buttonsFile.exists()) {
            val defaults =
                PresetLayouts.getHomeAutomationPreset()

            saveButtons(defaults)
            return defaults
        }

        return try {
            val jsonString = buttonsFile.readText()
            val array = JSONArray(jsonString)
            val list = mutableListOf<ControlButton>()

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)

                val modeStr =
                    obj.optString("mode", ButtonMode.PULSE.name)

                val shapeStr =
                    obj.optString(
                        "shape",
                        ButtonShapeStyle.ROUNDED_RECT.name
                    )

                list.add(
                    ControlButton(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        commandPress = obj.getString("commandPress"),
                        commandRelease =
                            obj.optString("commandRelease", ""),

                        mode = try {
                            ButtonMode.valueOf(modeStr)
                        } catch (_: Exception) {
                            ButtonMode.PULSE
                        },

                        xPercent =
                            obj.optDouble("xPercent", 0.5).toFloat(),

                        yPercent =
                            obj.optDouble("yPercent", 0.5).toFloat(),

                        widthDp = obj.optInt("widthDp", 110),
                        heightDp = obj.optInt("heightDp", 68),

                        iconName =
                            obj.optString("iconName", "power"),

                        colorHex =
                            obj.optString("colorHex", "#00D2FF"),

                        isToggleActive =
                            obj.optBoolean("isToggleActive", false),

                        shape = try {
                            ButtonShapeStyle.valueOf(shapeStr)
                        } catch (_: Exception) {
                            ButtonShapeStyle.ROUNDED_RECT
                        }
                    )
                )
            }

            if (list.isEmpty()) {
                val defaults =
                    PresetLayouts.getHomeAutomationPreset()

                saveButtons(defaults)
                defaults
            } else {
                list
            }

        } catch (e: Exception) {
            e.printStackTrace()

            val defaults =
                PresetLayouts.getHomeAutomationPreset()

            saveButtons(defaults)
            defaults
        }
    }

    // =========================================
    // SAVE BUTTONS
    // =========================================

    fun saveButtons(buttons: List<ControlButton>) {
        try {
            val array = JSONArray()

            for (b in buttons) {
                val obj = JSONObject()

                obj.put("id", b.id)
                obj.put("title", b.title)
                obj.put("commandPress", b.commandPress)
                obj.put("commandRelease", b.commandRelease)
                obj.put("mode", b.mode.name)
                obj.put("xPercent", b.xPercent)
                obj.put("yPercent", b.yPercent)
                obj.put("widthDp", b.widthDp)
                obj.put("heightDp", b.heightDp)
                obj.put("iconName", b.iconName)
                obj.put("colorHex", b.colorHex)
                obj.put("isToggleActive", b.isToggleActive)
                obj.put("shape", b.shape.name)

                array.put(obj)
            }

            buttonsFile.writeText(array.toString(2))

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // =========================================
    // APP SETTINGS
    // =========================================

    data class AppSettings(
        val isGridSnap: Boolean = false,

        // First installation: Layout locked by default.
        val isLayoutLocked: Boolean = true,

        val lineEnding: String = "\n",

        val activePresetName: String = "Home Automation"
    )

    // =========================================
    // LOAD SETTINGS
    // =========================================

    fun loadSettings(): AppSettings {

        if (!prefsFile.exists()) {
            return AppSettings()
        }

        return try {
            val obj = JSONObject(prefsFile.readText())

            AppSettings(
                isGridSnap =
                    obj.optBoolean("isGridSnap", false),

                isLayoutLocked =
                    obj.optBoolean("isLayoutLocked", true),

                lineEnding =
                    obj.optString("lineEnding", "\n"),

                activePresetName =
                    obj.optString(
                        "activePresetName",
                        "Home Automation"
                    )
            )

        } catch (e: Exception) {
            AppSettings()
        }
    }

    // =========================================
    // SAVE SETTINGS
    // =========================================

    fun saveSettings(settings: AppSettings) {
        try {
            val obj = JSONObject()

            obj.put("isGridSnap", settings.isGridSnap)
            obj.put("isLayoutLocked", settings.isLayoutLocked)
            obj.put("lineEnding", settings.lineEnding)

            obj.put(
                "activePresetName",
                settings.activePresetName
            )

            prefsFile.writeText(obj.toString(2))

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
