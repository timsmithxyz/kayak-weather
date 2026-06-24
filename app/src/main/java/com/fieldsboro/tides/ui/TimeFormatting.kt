package com.fieldsboro.tides.ui

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val displayTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("h:mm a", Locale.US)

/** Formats a [LocalTime] as e.g. "1:24 PM". */
fun LocalTime.toDisplayTime(): String = format(displayTimeFormatter)
