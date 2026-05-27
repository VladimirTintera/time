package eu.tintera.time.format.context

import eu.tintera.locale.AppLocale
import eu.tintera.time.format.*
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

/**
 * Formats this [Instant] into a string representation using the specified format,
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun Instant.format(
    format: DateTimeFormat
): String = format(format, timeZone, locale)

/**
 * Formats this [Instant] into a string representation using a DSL-configured format,
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun Instant.format(
    block: DateTimeFormatBuilder.() -> Unit
): String = format(timeZone, locale, block)

/**
 * Formats this [Instant] as a relative time string from another [Instant],
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun Instant.formatRelative(
    now: Instant,
    format: RelativeDateTimeFormat
): String = formatRelative(now, timeZone, locale, format)

/**
 * Formats this [Instant] as a relative time string from another [Instant] using a DSL-configured format,
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun Instant.formatRelative(
    now: Instant,
    block: RealRelativeDateTimeFormatBuilder.() -> Unit
): String = formatRelative(now, timeZone, locale, block)

/**
 * Formats the interval between this [Instant] and another [Instant] as a string,
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun Instant.formatInterval(
    to: Instant,
    format: DateTimeFormat
): String = formatInterval(to, format, timeZone, locale)

/**
 * Formats the interval between this [Instant] and another [Instant] using a DSL-configured format,
 * resolved using the [AppLocale] and [TimeZone] from the context.
 */
context(locale: AppLocale, timeZone: TimeZone)
fun Instant.formatInterval(
    to: Instant,
    block: DateTimeFormatBuilder.() -> Unit
): String = formatInterval(to, timeZone, locale, block)
