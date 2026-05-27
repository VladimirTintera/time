package eu.tintera.time.format.context

import eu.tintera.locale.AppLocale
import eu.tintera.time.format.*
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone

/**
 * Formats this [LocalDateTime] into a string representation using the specified format,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun LocalDateTime.format(
    format: DateTimeFormat
): String = format(format, locale)

/**
 * Formats this [LocalDateTime] into a string representation using a DSL-configured format,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun LocalDateTime.format(
    block: DateTimeFormatBuilder.() -> Unit
): String = format(locale, block)

/**
 * Formats this [LocalDateTime] as a relative time string from another [LocalDateTime],
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun LocalDateTime.formatRelative(
    now: LocalDateTime,
    format: RelativeDateTimeFormat
): String = formatRelative(now, timeZone, format, locale)

/**
 * Formats this [LocalDateTime] as a relative time string from another [LocalDateTime] using a DSL-configured format,
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun LocalDateTime.formatRelative(
    now: LocalDateTime,
    block: RealRelativeDateTimeFormatBuilder.() -> Unit
): String = formatRelative(now, timeZone, locale, block)

/**
 * Formats the interval between this [LocalDateTime] and another [LocalDateTime] as a string,
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun LocalDateTime.formatInterval(
    to: LocalDateTime,
    format: DateTimeFormat,
    onSameDate: SameDayCombiner = defaultSameDayCombiner(),
    onSameMonth: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onSameYear: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onDifferentDate: DifferentDateTimeCombiner = defaultDifferentDateTimeCombiner()
): String = formatInterval(
    to = to,
    format = format,
    locale = locale,
    timeZone = timeZone,
    onSameDate = onSameDate,
    onSameMonth = onSameMonth,
    onSameYear = onSameYear,
    onDifferentDate = onDifferentDate
)

/**
 * Formats the interval between this [LocalDateTime] and another [LocalDateTime] using a DSL-configured format,
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun LocalDateTime.formatInterval(
    to: LocalDateTime,
    onSameDate: SameDayCombiner = defaultSameDayCombiner(),
    onSameMonth: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onSameYear: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onDifferentDate: DifferentDateTimeCombiner = defaultDifferentDateTimeCombiner(),
    block: DateTimeFormatBuilder.() -> Unit
): String = formatInterval(
    to = to,
    locale = locale,
    timeZone = timeZone,
    onSameDate = onSameDate,
    onSameMonth = onSameMonth,
    onSameYear = onSameYear,
    onDifferentDate = onDifferentDate,
    block = block
)
