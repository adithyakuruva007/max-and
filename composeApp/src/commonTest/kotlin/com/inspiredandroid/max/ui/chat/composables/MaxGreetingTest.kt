package com.inspiredandroid.max.ui.chat.composables

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class MaxGreetingTest {
    @Test
    fun allGreetingsAreTwoToThreeWords() {
        val allGreetings = (
            MorningGreetings +
                AfternoonGreetings +
                EveningGreetings +
                NightGreetings +
                GeneralGreetings
            ).distinct()
        assertTrue(allGreetings.isNotEmpty())
        allGreetings.forEach { greeting ->
            val wordCount = greeting.trim().split(Regex("\\s+")).size
            assertTrue(wordCount in 2..3, "Expected 2-3 words for '$greeting' but got $wordCount")
        }
    }

    @Test
    fun greetingPoolsMatchTimeOfDay() {
        assertContains(greetingsForHour(8), "Morning, sir")
        assertContains(greetingsForHour(14), "Afternoon, sir")
        assertContains(greetingsForHour(19), "Evening, sir")
        assertContains(greetingsForHour(23), "Late night, sir")
        assertContains(greetingsForHour(2), "Night owl, sir")
    }

    @Test
    fun pickGreetingAvoidsImmediateRepeat() {
        val previous = "Morning, sir"
        repeat(20) { seed ->
            val picked = pickMaxGreeting(hour = 8, random = Random(seed), previous = previous)
            assertNotEquals(previous, picked)
            assertContains(greetingsForHour(8), picked)
        }
    }
}
