package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppCatalog
import com.example.data.PreferencesManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun pinHashing_and_verification_works() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val prefs = PreferencesManager(context)
        val pin = "12345"
        val hash = prefs.hashPin(pin)
        assertTrue(prefs.verifyPin("12345", hash))
    }

    @Test
    fun appCatalog_has27CuratedApps() {
        val total = AppCatalog.curatedApps.size
        assertEquals(27, total)
    }
}
