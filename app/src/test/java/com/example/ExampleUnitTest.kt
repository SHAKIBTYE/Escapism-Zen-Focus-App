package com.example

import com.example.util.TimeUtil
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun timeUtil_formatMinutes_isCorrect() {
        assertEquals("1h 30m", TimeUtil.formatMinutesToDuration(90))
        assertEquals("30m", TimeUtil.formatMinutesToDuration(30))
        assertEquals("2h", TimeUtil.formatMinutesToDuration(120))
    }

    @Test
    fun timeUtil_timeSavedMultiplier_isCorrect() {
        assertEquals(60, TimeUtil.calculateTimeSavedMinutes(30))
    }
}
