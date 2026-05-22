package eu.tintera.time.format

import kotlinx.datetime.LocalTime
import kotlin.time.Duration

enum class DurationFormatStyle {
    FULL,   // "1 den, 2 hodiny, 35 minut"
    SHORT,  // "1 d., 2 hod., 35 min."
    NARROW, // "1d 2h 35m"
}

interface DurationFormat {
    val style: DurationFormatStyle

    val includeDays: Boolean
    val includeHours: Boolean
    val includeMinutes: Boolean
    val includeSeconds: Boolean
    val includeMilliseconds: Boolean
}

interface DurationDigitalFormat {
    val day: DurationFormatStyle?
    val hour: HourFormat.Digital24h?
    val minute: MinuteFormat?
    val second: SecondFormat?
    val fractionalSecond: FractionalSecondFormat?
    val separator: String
}

internal data class DurationFormatImpl(
    override val style: DurationFormatStyle,
    override val includeDays: Boolean,
    override val includeHours: Boolean,
    override val includeMinutes: Boolean,
    override val includeSeconds: Boolean,
    override val includeMilliseconds: Boolean
) : DurationFormat

class DurationFormatBuilder {
    var style: DurationFormatStyle? = null

    var includeDays: Boolean = false
    var includeHours: Boolean = false
    var includeMinutes: Boolean = false
    var includeSeconds: Boolean = false
    var includeMilliseconds: Boolean = false

    fun full() {
        style = DurationFormatStyle.FULL
        includeDays = true
        includeHours = true
        includeMinutes = true
        includeSeconds = false
        includeMilliseconds = false
    }

    fun short() {
        style = DurationFormatStyle.SHORT
        includeDays = true
        includeHours = true
        includeMinutes = true
        includeSeconds = false
        includeMilliseconds = false
    }

    fun build(): DurationFormat = DurationFormatImpl(
        style = style ?: DurationFormatStyle.FULL,
        includeDays = includeDays,
        includeHours = includeHours,
        includeMinutes = includeMinutes,
        includeSeconds = includeSeconds,
        includeMilliseconds = includeMilliseconds
    )
}

internal class DurationDigitalFormatImpl(
    override val day: DurationFormatStyle?,
    override val hour: HourFormat.Digital24h?,
    override val minute: MinuteFormat?,
    override val second: SecondFormat?,
    override val fractionalSecond: FractionalSecondFormat?,
    override val separator: String = " "
) : DurationDigitalFormat

class DurationDigitalFormatBuilder {
    var day: DurationFormatStyle? = null
    var hour: HourFormat.Digital24h? = null
    var minute: MinuteFormat? = null
    var second: SecondFormat? = null
    var fractionalSecond: FractionalSecondFormat? = null
    var separator: String = " "

    fun build(): DurationDigitalFormat = DurationDigitalFormatImpl(
        day = day,
        hour = hour,
        minute = minute,
        second = second,
        fractionalSecond = fractionalSecond
    )
}


fun Duration.format(
    format: DurationFormat,
    locale: AppLocale? = null
) = formatDuration(
    duration = this,
    format = format,
    locale = locale
)

fun Duration.format(
    locale: AppLocale? = null,
    block: DurationFormatBuilder.() -> Unit
) = formatDuration(
    duration = this,
    format = DurationFormatBuilder().apply(block).build(),
    locale = locale
)

fun Duration.formatDigital(
    format: DurationDigitalFormat,
    locale: AppLocale? = null
) = digitalFormat(
    duration = this,
    format = format,
    locale = locale
)

fun Duration.formatDigital(
    locale: AppLocale? = null,
    block: DurationDigitalFormatBuilder.() -> Unit
) = digitalFormat(
    duration = this,
    format = DurationDigitalFormatBuilder().apply(block).build(),
    locale = locale
)

private fun digitalFormat(
    duration: Duration,
    format: DurationDigitalFormat,
    locale: AppLocale? = null
): String = duration.toComponents { days, hours, minutes, seconds, nanoseconds ->
    buildList {
        format.day?.takeIf { days > 0 }?.also { dayStyle ->
            val formattedDays = duration.format(locale) {
                style = dayStyle
                includeDays = true
                includeHours = false
                includeMinutes = false
                includeSeconds = false
                includeMilliseconds = false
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

internal expect fun formatDuration(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale? = null
): String