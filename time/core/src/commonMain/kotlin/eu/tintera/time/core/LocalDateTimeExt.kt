package eu.tintera.time.core

import kotlinx.datetime.*
import kotlin.time.Duration

fun LocalDateTime.plus(
    period: DateTimePeriod,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): LocalDateTime {
    val instant = date.plus(period.datePeriod).atTime(time).toInstant(timeZone)
    val finalInstant = instant + period.timeDuration
    return finalInstant.toLocalDateTime(timeZone)
}

fun LocalDateTime.plus(
    time: LocalTime,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): LocalDateTime = plus(time.duration)

fun LocalDateTime.plus(
    duration: Duration,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): LocalDateTime = toInstant(timeZone).plus(duration).toLocalDateTime(timeZone)

operator fun LocalDateTime.plus(
    period: DatePeriod
) = date.plus(period).atTime(time)