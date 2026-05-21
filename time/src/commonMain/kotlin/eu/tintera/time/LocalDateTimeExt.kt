package eu.tintera.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Instant

/**
 * Formats this [LocalDateTime] into a string representation using the specified format.
 *
 * @param format The [DateTimeFormat] configuration to apply.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @return The formatted date-time string.
 */
fun LocalDateTime.format(
    format: DateTimeFormat,
    locale: AppLocale? = null
): String {
    return formatDateTime(
        date = this,
        format = format,
        locale = locale
    )
}

/**
 * Formats this [LocalDateTime] into a string representation using a DSL-configured format.
 *
 * This function provides a convenient way to define a [DateTimeFormat] on-the-fly
 * using a DSL and apply it to the [LocalDateTime].
 *
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @param block The DSL block for configuring the [DateTimeFormat].
 * @return The formatted date-time string.
 */
fun LocalDateTime.format(
    locale: AppLocale? = null,
    block: DateTimeFormatBuilder.() -> Unit
) = formatDateTime(
    date = this,
    format = dateTimeFormat(base = null, block = block),
    locale = locale
)

/**
 * Formats this [LocalDateTime] as a relative time string from another [LocalDateTime].
 *
 * This function provides a human-readable representation of the time difference
 * between this [LocalDateTime] and a reference point.
 *
 * @param now The reference point for calculating the relative time.
 * @param timeZone The time zone to use for the conversion to [Instant]. Defaults to the system's current default time zone.
 * @param style The desired style for the relative time units (e.g., "full" or "short").
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @return The formatted relative time string (e.g., "in 5 minutes", "2 hours ago").
 */
fun LocalDateTime.formatRelative(
    now: LocalDateTime,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    style: RelativeUnitStyle = RelativeUnitStyle.Full,
    locale: AppLocale? = null
): String = formatRelativeTime(
    target = this.toInstant(timeZone),
    now = now.toInstant(timeZone),
    style = style,
    locale = locale
)

/**
 * Formats the interval between this [LocalDateTime] and another [LocalDateTime] as a string.
 *
 * This function is useful for displaying a time range, such as the start and end of an event.
 *
 * @param to The end of the time interval.
 * @param format The [DateTimeFormat] to apply to both the start and end of the interval.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @return The formatted interval string.
 */
fun LocalDateTime.formatInterval(
    to: LocalDateTime,
    format: DateTimeFormat,
    locale: AppLocale? = null
) = formatInterval(
    from = this,
    to = to,
    format = format,
    locale = locale
)

/**
 * Formats the interval between this [LocalDateTime] and another [LocalDateTime] using a DSL-configured format.
 *
 * This function provides a convenient way to define a [DateTimeFormat] on-the-fly
 * using a DSL and apply it to the time interval.
 *
 * @param to The end of the time interval.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @param block The DSL block for configuring the [DateTimeFormat].
 * @return The formatted interval string.
 */
fun LocalDateTime.formatInterval(
    to: LocalDateTime,
    locale: AppLocale? = null,
    block: DateTimeFormatBuilder.() -> Unit
) = formatInterval(
    from = this,
    to = to,
    format = dateTimeFormat(base = null, block = block),
    locale = locale
)
