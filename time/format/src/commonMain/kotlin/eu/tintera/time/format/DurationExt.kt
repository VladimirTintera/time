package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.locale.getCurrentLocale
import kotlinx.datetime.LocalTime
import kotlin.time.Duration

/**
 * Formats this [Duration] into a localized text representation.
 *
 * Example:
 * ```kotlin
 * val duration = 2.hours + 30.minutes
 * val formatted = duration.format(DurationFormat {
 *     hours = UnitVisibility.Required
 *     minutes = UnitVisibility.Required
 * })
 * // e.g. "2 hours, 30 minutes"
 * ```
 *
 * @param format The [DurationFormat] configuration specifying style and unit visibility.
 * @param locale The [AppLocale] to use. Defaults to the current system locale.
 * @return The formatted duration string.
 */
fun Duration.format(
    format: DurationFormat,
    locale: AppLocale = getCurrentLocale()
): String = platformDurationFormat(
    duration = this,
    format = format,
    locale = locale
)

/**
 * Formats this [Duration] into a localized text representation using a DSL-configured format.
 *
 * Example:
 * ```kotlin
 * val duration = 2.hours
 * val formatted = duration.format {
 *     hours = UnitVisibility.Required
 * }
 * // e.g., "2 hours"
 * ```
 *
 * @param locale The [AppLocale] to use. Defaults to the current system locale.
 * @param block The configuration block applied to the [DurationFormatBuilder].
 * @return The formatted duration string.
 */
fun Duration.format(
    locale: AppLocale = getCurrentLocale(),
    block: DurationFormatBuilder.() -> Unit
): String = format(
    format = DurationFormat(block),
    locale = locale
)

/**
 * Formats this [Duration] into a digital clock-style string representation.
 *
 * Example:
 * ```kotlin
 * val duration = 1.hours + 23.minutes + 45.seconds
 * val formatted = duration.formatDigital(DurationDigitalFormat {
 *     stopwatch()
 * })
 * // e.g., "01:23:45"
 * ```
 *
 * @param format The [DurationDigitalFormat] configuration.
 * @param locale The [AppLocale] to use. Defaults to the current system locale.
 * @return The formatted digital duration string.
 */
fun Duration.formatDigital(
    format: DurationDigitalFormat,
    locale: AppLocale = getCurrentLocale()
): String = digitalFormat(
    duration = this,
    format = format,
    locale = locale
)

/**
 * Formats this [Duration] into a digital clock-style string representation using a DSL-configured format.
 *
 * Example:
 * ```kotlin
 * val duration = 12.minutes + 30.seconds
 * val formatted = duration.formatDigital {
 *     stopwatch()
 * }
 * // e.g., "12:30" (or "00:12:30" depending on stopwatch config)
 * ```
 *
 * @param locale The [AppLocale] to use. Defaults to the current system locale.
 * @param block The configuration block applied to the [DurationDigitalFormatBuilder].
 * @return The formatted digital duration string.
 */
fun Duration.formatDigital(
    locale: AppLocale = getCurrentLocale(),
    block: DurationDigitalFormatBuilder.() -> Unit
): String = digitalFormat(
    duration = this,
    format = DurationDigitalFormat(block),
    locale = locale
)

private fun digitalFormat(
    duration: Duration,
    format: DurationDigitalFormat,
    locale: AppLocale
): String {

    if (format.day == null && format.hour == null && format.minute == null && format.second == null)
        throw EmptyFormatConfigurationException("Duration format cannot be empty. At least one duration component must be configured.")

    return duration.toComponents { days, hours, minutes, seconds, nanoseconds ->
        buildList {
            format.day?.takeIf { days > 0 }?.also { dayStyle ->
                val formattedDays = duration.format(locale) {
                    width = dayStyle
                    this.days = UnitVisibility.Required
                }
                add(formattedDays)
            }

            val time = LocalTime(hours, minutes, seconds, nanoseconds)

            add(
                time.format {
                    hour = format.hour
                    minute = format.minute
                    second = format.second
                    fractionalSecond = format.fractionalSecond
                }
            )
        }.joinToString(separator = format.separator)
    }
}

internal fun platformDurationFormat(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale
): String {

    if (format.days == null && format.hours == null && format.minutes == null && format.seconds == null)
        throw EmptyFormatConfigurationException("Duration format cannot be empty. At least one duration component must be configured.")

    return nativeDurationFormat(
        duration = duration,
        format = format,
        locale = locale
    )
}

internal expect fun nativeDurationFormat(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale
): String

internal fun <T> UnitVisibility?.ifAvailable(isAutoValid: () -> Boolean, action: () -> T) {
    val isValid = when (this) {
        UnitVisibility.Auto -> isAutoValid()
        UnitVisibility.Required -> true
        null -> false
    }

    if (isValid) action()
}