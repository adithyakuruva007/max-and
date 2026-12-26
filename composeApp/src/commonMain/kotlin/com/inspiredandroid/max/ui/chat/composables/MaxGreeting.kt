@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.inspiredandroid.max.ui.chat.composables

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.random.Random
import kotlin.time.Clock

internal val MorningGreetings = listOf(
    "Morning, sir",
    "Good morning, sir",
    "Bright start, sir",
)

internal val AfternoonGreetings = listOf(
    "Afternoon, sir",
    "Good afternoon, sir",
    "Midday, sir",
)

internal val EveningGreetings = listOf(
    "Evening, sir",
    "Good evening, sir",
    "Evening check-in",
)

internal val NightGreetings = listOf(
    "Late night, sir",
    "Up late, sir?",
    "Night owl, sir",
)

internal val GeneralGreetings = listOf(
    "Greetings, sir",
    "Ready to go",
    "At your service",
    "Standing by, sir",
    "All systems ready",
    "Hello again, sir",
)

private var lastShownGreeting: String? = null

internal fun currentLocalHour(): Int =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour

internal fun greetingsForHour(hour: Int): List<String> {
    val timeBucket = when (hour) {
        in 5..11 -> MorningGreetings
        in 12..16 -> AfternoonGreetings
        in 17..21 -> EveningGreetings
        else -> NightGreetings
    }
    return timeBucket + GeneralGreetings
}

internal fun pickMaxGreeting(
    hour: Int,
    random: Random = Random.Default,
    previous: String? = null,
): String {
    val pool = greetingsForHour(hour)
    val candidates = pool.filter { it != previous }.ifEmpty { pool }
    return candidates[random.nextInt(candidates.size)]
}

internal fun nextMaxGreeting(
    hour: Int = currentLocalHour(),
    random: Random = Random.Default,
): String = pickMaxGreeting(
    hour = hour,
    random = random,
    previous = lastShownGreeting,
).also { lastShownGreeting = it }
