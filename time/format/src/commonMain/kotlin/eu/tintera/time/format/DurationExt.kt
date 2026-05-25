package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.locale.getCurrentLocale
import kotlinx.datetime.LocalTime
import kotlin.time.Duration

fun Duration.format(
    format: DurationFormat,
    locale: AppLocale = getCurrentLocale()
) = platformDurationFormat(
    duration = this,
    format = format,
    locale = locale
)

fun Duration.format(
    locale: AppLocale = getCurrentLocale(),
    block: DurationFormatBuilder.() -> Unit
) = format(
    format = DurationFormat(block),
    locale = locale
)

fun Duration.formatDigital(
    format: DurationDigitalFormat,
    locale: AppLocale = getCurrentLocale()
) = digitalFormat(
    duration = this,
    format = format,
    locale = locale
)

fun Duration.formatDigital(
    locale: AppLocale = getCurrentLocale(),
    block: DurationDigitalFormatBuilder.() -> Unit
) = digitalFormat(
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