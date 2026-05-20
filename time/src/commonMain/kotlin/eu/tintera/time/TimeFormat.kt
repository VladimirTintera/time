package eu.tintera.time

interface TimeFormat {
    val hour: HourFormat?
    val minute: MinuteFormat?
    val includeSeconds: Boolean
    val includeMilliseconds: Boolean
    val includeAmPm: Boolean
}

internal fun TimeFormat.isEmpty() = hour == null && minute == null && !includeSeconds

internal data class TimeFormatImpl(
    override val hour: HourFormat? = null,
    override val minute: MinuteFormat? = null,
    override val includeSeconds: Boolean = false,
    override val includeMilliseconds: Boolean = false,
    override val includeAmPm: Boolean = false
) : TimeFormat

internal fun TimeFormat.toCldrSkeleton(): String = buildString {
    hour?.let { append(it.pattern) }
    minute?.let { append(it.pattern) }
    if (includeSeconds) append("ss")
    if (includeMilliseconds) append("SSS")
    if (includeAmPm) append("a")
}

@DateTimeDslMarker
class TimeFormatBuilder {
    var hour: HourFormat? = null
    var minute: MinuteFormat? = null
    var includeSeconds: Boolean = false
    var includeMilliseconds: Boolean = false
    var includeAmPm: Boolean = false

    fun build(): TimeFormat {
        val format = TimeFormatImpl(
            hour = hour,
            minute = minute,
            includeSeconds = includeSeconds,
            includeMilliseconds = includeMilliseconds,
            includeAmPm = includeAmPm
        )

        if (format.isEmpty()) {
            throw IllegalArgumentException(
                "TimeFormat cannot be empty. You must configure at least one time component "
            )
        }

        return format
    }

    fun from(timeFormat: TimeFormat) {
        hour = timeFormat.hour
        minute = timeFormat.minute
        includeSeconds = timeFormat.includeSeconds
        includeMilliseconds = timeFormat.includeMilliseconds
        includeAmPm = timeFormat.includeAmPm
    }

    fun short() {
        hour = HourFormat.Auto
        minute = MinuteFormat.Padded
    }

    fun full() {
        hour = HourFormat.Auto
        minute = MinuteFormat.Padded
        includeSeconds = true
    }
}

fun timeFormat(
    base: TimeFormat? = null,
    block: TimeFormatBuilder.() -> Unit
): TimeFormat {
    val builder = TimeFormatBuilder()
    base?.also { builder.from(it) }
    return builder.apply(block).build()
}