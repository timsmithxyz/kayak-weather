package com.fieldsboro.tides.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * Fetches tide predictions from NOAA and groups them into per-day [DayTides].
 */
class TideRepository(
    private val api: NoaaApi = NoaaApi.create(),
) {
    private val requestDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")
    private val responseTimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    /**
     * Loads hi/lo tide predictions for every day in the given [month] and returns
     * them keyed by date.
     */
    suspend fun loadMonth(month: YearMonth): Map<LocalDate, DayTides> =
        withContext(Dispatchers.IO) {
            val begin = month.atDay(1)
            val end = month.atEndOfMonth()

            val response = api.getHiLoPredictions(
                beginDate = begin.format(requestDateFormat),
                endDate = end.format(requestDateFormat),
            )

            response.error?.message?.let { message ->
                throw TideException(message)
            }

            val predictions = response.predictions.orEmpty()

            val highsByDate = mutableMapOf<LocalDate, MutableList<java.time.LocalTime>>()
            val lowsByDate = mutableMapOf<LocalDate, MutableList<java.time.LocalTime>>()

            for (p in predictions) {
                val dateTime = runCatching { LocalDateTime.parse(p.time, responseTimeFormat) }
                    .getOrNull() ?: continue
                val date = dateTime.toLocalDate()
                val time = dateTime.toLocalTime()
                when (p.type.uppercase()) {
                    "H" -> highsByDate.getOrPut(date) { mutableListOf() }.add(time)
                    "L" -> lowsByDate.getOrPut(date) { mutableListOf() }.add(time)
                }
            }

            val dates = highsByDate.keys + lowsByDate.keys
            dates.associateWith { date ->
                DayTides(
                    date = date,
                    highTides = highsByDate[date].orEmpty().sorted(),
                    lowTides = lowsByDate[date].orEmpty().sorted(),
                )
            }
        }
}

class TideException(message: String) : Exception(message)
