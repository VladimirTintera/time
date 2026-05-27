package eu.tintera.time.core.context

import eu.tintera.time.core.*
import kotlinx.datetime.DateTimePeriod
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.time.Duration

/**
 * Returns a new [LocalDateTime] with the given [period] added, resolved using the [TimeZone] from the context.
 */
context(timeZone: TimeZone)
fun LocalDateTime.plus(period: DateTimePeriod): LocalDateTime =
    plus(period, timeZone)

/**
 * Returns a new [LocalDateTime] with the given [time] duration added, resolved using the [TimeZone] from the context.
 */
context(timeZone: TimeZone)
fun LocalDateTime.plus(time: LocalTime): LocalDateTime =
    plus(time, timeZone)

/**
 * Returns a new [LocalDateTime] with the given [duration] added, resolved using the [TimeZone] from the context.
 */
context(timeZone: TimeZone)
fun LocalDateTime.plus(duration: Duration): LocalDateTime =
    plus(duration, timeZone)

/**
 * Generates a sequence of [OpenEndRange] intervals of [LocalDateTime] by repeatedly adding [period],
 * resolved using the [TimeZone] from the context.
 */
context(timeZone: TimeZone)
fun LocalDateTime.generateSequence(
    period: DateTimePeriod
): Sequence<OpenEndRange<LocalDateTime>> = generateSequence(period, timeZone)

/**
 * Slices this range of [LocalDateTime] into smaller intervals of [period] length,
 * resolved using the [TimeZone] from the context.
 */
context(timeZone: TimeZone)
fun OpenEndRange<LocalDateTime>.slice(
    period: DateTimePeriod
): Sequence<OpenEndRange<LocalDateTime>> =
    slice(period, timeZone)

/**
 * Finds the interval from the given [sequence] that contains this [LocalDateTime],
 * resolved using the [TimeZone] from the context if it's a time-only period.
 */
context(timeZone: TimeZone)
fun LocalDateTime.findInterval(
    period: DateTimePeriod
): OpenEndRange<LocalDateTime>? =
    findInterval(period, timeZone)

/**
 * Finds the time interval of the given [duration] containing this [LocalDateTime],
 * resolved using the [TimeZone] from the context.
 */
context(timeZone: TimeZone)
fun LocalDateTime.findTimeInterval(
    duration: Duration
): OpenEndRange<LocalDateTime> = findTimeInterval(duration, timeZone)

context(timeZone: TimeZone)
fun LocalDateTime.floorTo(period: DateTimePeriod): LocalDateTime {
    return findInterval(period, timeZone)?.start ?: this
}

context(timeZone: TimeZone)
fun LocalDateTime.ceilTo(period: DateTimePeriod): LocalDateTime {
    return findInterval(period, timeZone)?.endExclusive ?: this
}
