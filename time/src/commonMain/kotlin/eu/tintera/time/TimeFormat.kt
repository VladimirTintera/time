package eu.tintera.time

/**
 * Represents a format for time components.
 */
interface TimeFormat {
    /** The format for the hour component, or null if not included. */
    val hour: HourFormat?
    /** The format for the minute component, or null if not included. */
    val minute: MinuteFormat?
    /** Whether to include seconds in the format. */
    val includeSeconds: Boolean
    /** Whether to include milliseconds in the format. */
    val includeMilliseconds: Boolean
    /** Whether to include the AM/PM marker in the format. */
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

/**
 * Builder for creating [TimeFormat] instances using a DSL.
 */
@DateTimeDslMarker
class TimeFormatBuilder {
    /** The format for the hour component. */
    var hour: HourFormat? = null
    /** The format for the minute component. */
    var minute: MinuteFormat? = null
    /** Whether to include seconds in the format. */
    var includeSeconds: Boolean = false
    /** Whether to include milliseconds in the format. */
    var includeMilliseconds: Boolean = false
    /** Whether to include the AM/PM marker in the format. */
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

    /**
     * Copies the configuration from an existing [TimeFormat].
     *
     * @param timeFormat The format to copy from.
     */
    fun from(timeFormat: TimeFormat) {
        hour = timeFormat.hour
        minute = timeFormat.minute
        includeSeconds = timeFormat.includeSeconds
        includeMilliseconds = timeFormat.includeMilliseconds
        includeAmPm = timeFormat.includeAmPm
    }

    /**
     * Configures the format for a short time representation (hours and minutes).
     */
    fun short() {
        hour = HourFormat.Auto
        minute = MinuteFormat.Padded
    }

    /**
     * Configures the format for a full time representation (hours, minutes, and seconds).
     */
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