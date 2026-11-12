package com.example.my_application_008b

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumentovaný test, který se spustí na zařízení Android.
 *
 * Viz [dokumentaci testování](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Kontext testované aplikace.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.my_application_008b", appContext.packageName)
    }
}