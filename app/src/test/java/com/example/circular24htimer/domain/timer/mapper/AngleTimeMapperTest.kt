package com.example.circular24htimer.domain.timer.mapper

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration.Companion.hours

class AngleTimeMapperTest {
    private val mapper = AngleTimeMapper()

    @Test
    fun `angle 0 means 0h`() {
        assertEquals(0L, mapper.angleToDuration(0f).inWholeHours)
    }

    @Test
    fun `angle 180 means 12h`() {
        assertEquals(12L, mapper.angleToDuration(180f).inWholeHours)
    }

    @Test
    fun `duration 24h maps to 360`() {
        assertEquals(360f, mapper.durationToAngle(24.hours))
    }
}
