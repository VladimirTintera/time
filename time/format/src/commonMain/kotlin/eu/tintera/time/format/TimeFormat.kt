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

internal fun TimeFormat.isTimeFormatEmpty() = hour == null && minute == null && second == null

internal data class TimeFormatImpl(
    override val hour: HourFormat? = null,
    override val minute: MinuteFormat? = null,
    override val second: SecondFormat? = null,
    override val fractionalSecond: FractionalSecondFormat? = null,
    override val periodStyle: DayPeriodStyle? = null
) : TimeFormat

internal fun TimeFormat.toTimeCldrSkeleton(): String = buildString {

    when (periodStyle) {
        DayPeriodStyle.Required -> {
            when (hour) {
                HourFormat.Auto.Numeric -> append(HourFormat.Digital12.Numeric.pattern)
                HourFormat.Auto.Padded -> append(HourFormat.Digital12.Padded.pattern)
                else -> hour?.also { append(it.pattern) }
            }
            append("a")
        }

        DayPeriodStyle.None -> hour?.also {
            when (it) {
                HourFormat.Auto.Numeric, HourFormat.Digital12.Numeric -> append(HourFormat.Digital24h.Numeric.pattern)
                HourFormat.Auto.Padded, HourFormat.Digital12.Padded -> append(HourFormat.Digital24h.Padded.pattern)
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
@FormatDslMarker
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

        if (format.isTimeFormatEmpty()) {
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
        hour = HourFormat.Auto.Numeric
        minute = MinuteFormat.Padded
    }

    /**
     * Applies a full time format.
     *
     * This typically includes an automatic hour format, a padded minute, and seconds.
     */
    fun full() {
        hour = HourFormat.Auto.Numeric
        minute = MinuteFormat.Padded
        second = SecondFormat.Padded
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
fun timeFormat(
    base: TimeFormat? = null,
    block: TimeFormatBuilder.() -> Unit
): TimeFormat {
    val builder = TimeFormatBuilder()
    base?.also { builder.from(it) }
    return builder.apply(block).build()
}
