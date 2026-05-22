package eu.tintera.time.format

/**
 * Represents a configuration for formatting times.
 *
 * This interface defines which components (hour, minute, seconds, milliseconds, am/pm)
 * should be included in the formatted output and their respective styles.
 */
interface TimeFormat {
    /** The format style for the hour component, or null if omitted. */
    val hour: HourFormat?

    /** The format style for the minute component, or null if omitted. */
    val minute: MinuteFormat?

    /** The format style for the second component, or null if omitted. */
    val second: SecondFormat?

    /** The format style for the fractional second component, or null if omitted. */
    val fractionalSecond: FractionalSecondFormat?

    /** Indicates whether to include the AM/PM marker in the formatted output. */
    val periodStyle: DayPeriodStyle?
}

internal fun TimeFormat.isEmpty() = hour == null && minute == null && second == null

internal data class TimeFormatImpl(
    override val hour: HourFormat? = null,
    override val minute: MinuteFormat? = null,
    override val second: SecondFormat? = null,
    override val fractionalSecond: FractionalSecondFormat? = null,
    override val periodStyle: DayPeriodStyle? = null
) : TimeFormat

internal fun TimeFormat.toCldrSkeleton(): String = buildString {

    when (periodStyle) {
        DayPeriodStyle.REQUIRED -> {
            when (hour) {
                HourFormat.AUTO -> append(HourFormat.NUMERIC_12_H.pattern)
                HourFormat.AUTO_PADDED -> append(HourFormat.NUMERIC_12_H_PADDED.pattern)
                else -> hour?.also { append(it.pattern) }
            }
            append("a")
        }

        DayPeriodStyle.NONE -> hour?.also {
            when (it) {
                HourFormat.AUTO, HourFormat.NUMERIC_12_H -> append(HourFormat.NUMERIC_24_H.pattern)
                HourFormat.AUTO_PADDED, HourFormat.NUMERIC_12_H_PADDED -> append(HourFormat.NUMERIC_24_H_PADDED.pattern)
                else -> append(it.pattern)
            }
        }

        else -> hour?.also { append(it.pattern) }
    }

    minute?.also { append(it.pattern) }
    second?.also {
        append(it.pattern)
        fractionalSecond?.also { fraction ->
            append(".")
            append(fraction.pattern)
        }
    }
}

/**
 * Builder for creating [TimeFormat] instances using a DSL.
 *
 * This builder provides a flexible way to construct a [TimeFormat] by specifying
 * the desired format for each time component. It also includes predefined styles
 * for convenience.
 */
@DateTimeDslMarker
class TimeFormatBuilder {
    /** The format style for the hour component, or null if omitted. */
    var hour: HourFormat? = null

    /** The format style for the minute component, or null if omitted. */
    var minute: MinuteFormat? = null

    /** The format style for the second component, or null if omitted. */
    var second: SecondFormat? = null

    /** The format style for the fractional second component, or null if omitted. */
    var fractionalSecond: FractionalSecondFormat? = null

    /** Indicates whether to include the AM/PM marker in the formatted output. */
    var periodStyle: DayPeriodStyle? = null

    /**
     * Builds and returns a [TimeFormat] instance.
     *
     * @return The configured [TimeFormat].
     * @throws IllegalArgumentException if no time components have been configured.
     */
    fun build(): TimeFormat {
        val format = TimeFormatImpl(
            hour = hour,
            minute = minute,
            second = second,
            fractionalSecond = fractionalSecond,
            periodStyle = periodStyle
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
     * This allows for easily extending or modifying a predefined format.
     *
     * @param timeFormat The format to copy from.
     */
    fun from(timeFormat: TimeFormat) {
        hour = timeFormat.hour
        minute = timeFormat.minute
        second = timeFormat.second
        fractionalSecond = timeFormat.fractionalSecond
        periodStyle = timeFormat.periodStyle
    }

    /**
     * Applies a short time format.
     *
     * This typically includes an automatic hour format and a padded minute.
     */
    fun short() {
        hour = HourFormat.AUTO
        minute = MinuteFormat.NUMERIC_PADDED
    }

    /**
     * Applies a full time format.
     *
     * This typically includes an automatic hour format, a padded minute, and seconds.
     */
    fun full() {
        hour = HourFormat.AUTO
        minute = MinuteFormat.NUMERIC_PADDED
        second = SecondFormat.NUMERIC_PADDED
    }
}

/**
 * Creates a [TimeFormat] using a DSL.
 *
 * This function provides a convenient way to construct a [TimeFormat] instance
 * by applying a configuration block to a [TimeFormatBuilder].
 *
 * @param base An optional base [TimeFormat] to build upon.
 * @param block The configuration block for the [TimeFormatBuilder].
 * @return The newly created [TimeFormat].
 */
fun time(
    base: TimeFormat? = null,
    block: TimeFormatBuilder.() -> Unit
): TimeFormat {
    val builder = TimeFormatBuilder()
    base?.also { builder.from(it) }
    return builder.apply(block).build()
}
