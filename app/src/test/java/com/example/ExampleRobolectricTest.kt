package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DashboardRepository
import com.example.model.ButtonMode
import com.example.model.ControlButton
import com.example.model.PresetLayouts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("bt Smart", appName)
    }

    @Test
    fun `test presets and dashboard repository persistence`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = DashboardRepository(context)

        val carPreset = PresetLayouts.getRobotCarPreset()
        assertTrue("Car preset should have buttons", carPreset.isNotEmpty())

        repository.saveButtons(carPreset)
        val loaded = repository.loadButtons()
        assertEquals(carPreset.size, loaded.size)
        assertEquals("car_forward", loaded[0].id)
        assertEquals("FORWARD", loaded[0].title)
        assertEquals(ButtonMode.MOMENTARY, loaded[0].mode)

        // Test editing a button and saving
        val updated = loaded[0].copy(title = "TURBO FORWARD", commandPress = "TF")
        repository.saveButtons(listOf(updated))
        val reloaded = repository.loadButtons()
        assertEquals(1, reloaded.size)
        assertEquals("TURBO FORWARD", reloaded[0].title)
        assertEquals("TF", reloaded[0].commandPress)
    }
}
