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
) = platformDurationFormat(
    duration = this,
    format = durationFormat(block),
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
    format = DurationDigitalFormatBuilder().apply(block).build(),
    locale = locale
)

private fun digitalFormat(
    duration: Duration,
    format: DurationDigitalFormat,
    locale: AppLocale
): String = duration.toComponents { days, hours, minutes, seconds, nanoseconds ->
    buildList {
        format.day?.takeIf { days > 0 }?.also { dayStyle ->
            val formattedDays = duration.format(locale) {
                style = dayStyle
                this.days = TimeUnitStyle.Required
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

internal expect fun platformDurationFormat(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale
): String

internal fun TimeUnitStyle?.ifAvailable(isAutoValid: () -> Boolean, action: () -> Unit) {
    val isValid = when (this) {
        TimeUnitStyle.Auto -> isAutoValid()
        TimeUnitStyle.Required -> true
        null -> false
    }

    if (isValid) action()
}