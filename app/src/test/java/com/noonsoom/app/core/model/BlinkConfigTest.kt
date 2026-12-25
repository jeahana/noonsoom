package com.noonsoom.app.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlinkConfigTest {

    @Test
    fun nineAnimalCharactersAreDefinedInExpectedOrder() {
        val names = AnimalCharacter.entries.map { it.displayName }
        assertEquals(
            listOf("베어", "냥이", "토끼", "멍이", "여우", "펭귄", "병아리", "부엉이", "판다"),
            names
        )
    }

    @Test
    fun dndOvernightWindowMatchesCorrectly() {
        val config = BlinkConfig(
            dndEnabled = true,
            dndStartMinutes = 23 * 60, // 23:00
            dndEndMinutes = 7 * 60     // 07:00
        )
        assertTrue(config.isWithinDnd(23 * 60 + 30))
        assertTrue(config.isWithinDnd(2 * 60))
        assertFalse(config.isWithinDnd(7 * 60))
        assertFalse(config.isWithinDnd(14 * 60))
    }

    @Test
    fun dndDisabledNeverSuppresses() {
        val config = BlinkConfig(dndEnabled = false)
        assertFalse(config.isWithinDnd(0))
        assertFalse(config.isWithinDnd(23 * 60 + 59))
    }
}
