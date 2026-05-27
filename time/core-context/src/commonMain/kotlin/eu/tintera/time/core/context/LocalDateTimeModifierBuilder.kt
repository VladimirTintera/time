package eu.tintera.time.core.context

import eu.tintera.time.core.LocalDateTimeModifierBuilder
import eu.tintera.time.core.modify
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

/**
 * Modifies this [LocalDateTime] using the [LocalDateTimeModifierBuilder] DSL,
 * resolved using the [TimeZone] from the context.
 */
context(timeZone: TimeZone)
fun LocalDateTime.modify(
    block: LocalDateTimeModifierBuilder.() -> Unit
): LocalDateTime = modify(timeZone, block)

/**
 * Adds the duration of [time] to the current date-time within the builder,
 * resolved using the [TimeZone] from the context.
 */
context(timeZone: TimeZone)
fun LocalDateTimeModifierBuilder.plusTime(time: LocalTime) {
    plusTime(time, timeZone)
}
