package com.fieldsboro.tides.data

import java.time.LocalDate
import java.time.LocalTime

/**
 * Tide information for a single day, with the "yak day" / "sandbar day"
 * classification rules applied.
 *
 * Rules:
 *  - Yak day:     a high tide falls between 12:00 and 20:00 (noon - 8pm), inclusive.
 *  - Sandbar day: a low tide falls between 11:00 and 21:00 (11am - 9pm), inclusive.
 *  - "Sandbar open" is 2 hours before the qualifying low tide.
 */
data class DayTides(
    val date: LocalDate,
    val highTides: List<LocalTime>,
    val lowTides: List<LocalTime>,
) {
    /** The first high tide that falls inside the yak window, if any. */
    val yakHighTide: LocalTime? =
        highTides.firstOrNull { it.isInRangeInclusive(YAK_START, YAK_END) }

    /** The first low tide that falls inside the sandbar window, if any. */
    val sandbarLowTide: LocalTime? =
        lowTides.firstOrNull { it.isInRangeInclusive(SANDBAR_START, SANDBAR_END) }

    /** Time the sandbar becomes accessible: 2 hours before the qualifying low tide. */
    val sandbarOpen: LocalTime? = sandbarLowTide?.minusHours(2)

    val isYakDay: Boolean get() = yakHighTide != null
    val isSandbarDay: Boolean get() = sandbarLowTide != null

    companion object {
        val YAK_START: LocalTime = LocalTime.of(12, 0)
        val YAK_END: LocalTime = LocalTime.of(20, 0)
        val SANDBAR_START: LocalTime = LocalTime.of(11, 0)
        val SANDBAR_END: LocalTime = LocalTime.of(21, 0)
    }
}

private fun LocalTime.isInRangeInclusive(start: LocalTime, end: LocalTime): Boolean =
    this >= start && this <= end
