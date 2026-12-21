package com.pixelpushers.sonixa

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @Test
    fun generateBaselineProfile() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.pixelpushers.sonixa", appContext.packageName)
    }
}
