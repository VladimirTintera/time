package eu.tintera.time.format

import eu.tintera.time.core.TimeDslMarker

/**
 * Configuration for formatting [kotlinx.datetime.DateTimePeriod]s containing both calendar and clock units.
 *
 * Extends [CalendarComponents] and [ClockComponents] to control visibility of fields.
 *
 * Example:
 * ```kotlin
 * val format = DateTimePeriodFormat {
 *     width = FormatStyle.Full
 *     calendar { years = UnitVisibility.Always }
 *     clock { hours = UnitVisibility.Always }
 * }
 * ```
 */
interface DateTimePeriodFormat : CalendarComponents, ClockComponents {
    /**
     * The style to use for formatting units (e.g., "1 hour" vs "1 hr" vs "1h").
     */
    val style: FormatStyle

    /**
     * The maximum number of units to output. For example, if maxUnitsCount is 2,
     * "2 years, 3 months, 4 hours" would be formatted as "2 years, 3 months".
     */
    val maxUnitsCount: Int?
}

internal data class DateTimePeriodFormatImpl(
    private val calendarComponents: CalendarComponents,
    private val clockComponents: ClockComponents,
    override val style: FormatStyle,
    override val maxUnitsCount: Int?,
) : DateTimePeriodFormat, CalendarComponents by calendarComponents, ClockComponents by clockComponents

/**
 * Builder for constructing [DateTimePeriodFormat] instances using a DSL.
 *
 * Example:
 * ```kotlin
 * val builder = DateTimePeriodFormatBuilder().apply {
 *     width = FormatStyle.Short
 * }
 * val format = builder.build()
 * ```
 */
@TimeDslMarker
class DateTimePeriodFormatBuilder internal constructor() {

    /**
     * The formatting style to use for units (full, short, narrow). Defaults to [FormatStyle.Full].
     */
    var style: FormatStyle = FormatStyle.Full

    /**
     * The maximum number of units to format. If null, all configured units are formatted.
     */
    var maxUnitsCount: Int? = null
    private var calendar: CalendarComponents? = null
    private var clock: ClockComponents? = null

    /**
     * Sets the visibility of all calendar and clock components to the specified [unitVisibility].
     *
     * Example:
     * ```kotlin
     * val format = DateTimePeriodFormat {
     *     full(UnitVisibility.Always)
     * }
     * ```
     *
     * @param unitVisibility The visibility setting to apply to all calendar and clock components.
     */
    fun full(unitVisibility: UnitVisibility) {
        calendar { full(unitVisibility) }
        clock { full(unitVisibility) }
    }

    /**
     * Sets the visibility of all calendar and clock components to [UnitVisibility.Auto].
     *
     * Example:
     * ```kotlin
     * val format = DateTimePeriodFormat {
     *     fullAuto()
     * }
     * ```
     */
    fun fullAuto() {
        full(UnitVisibility.Auto)
    }

    /**
     * Sets the visibility of all calendar and clock components to [UnitVisibility.Required].
     *
     * Example:
     * ```kotlin
     * val format = DateTimePeriodFormat {
     *     fullRequired()
     * }
     * ```
     */
    fun fullRequired() {
        full(UnitVisibility.Required)
    }

    /**
     * Configures the visibility of calendar components (years, months, days).
     *
     * Example:
     * ```kotlin
     * val format = DateTimePeriodFormat {
     *     calendar {
     *         years = UnitVisibility.Always
     *     }
     * }
     * ```
     *
     * @param block The configuration block applied to [CalendarComponentsBuilder].
     */
    fun calendar(block: CalendarComponentsBuilder.() -> Unit) {
        calendar = CalendarComponents(block)
    }

    /**
     * Configures the visibility of clock components (hours, minutes, seconds).
     *
     * Example:
     * ```kotlin
     * val format = DateTimePeriodFormat {
     *     clock {
     *         hours = UnitVisibility.Always
     *     }
     * }
     * ```
     *
     * @param block The configuration block applied to [ClockComponentsBuilder].
     */
    fun clock(block: ClockComponentsBuilder.() -> Unit) {
        clock = ClockComponents(block)
    }

    internal fun build(): DateTimePeriodFormat = DateTimePeriodFormatImpl(
        calendarComponents = calendar ?: CalendarComponents {},
        clockComponents = clock ?: ClockComponents {},
        style = style,
        maxUnitsCount = maxUnitsCount,
    )

    companion object {
        /**
         * The default configuration block for [DateTimePeriodFormatBuilder].
         *
         * By default, it sets all date-time period components to auto visibility (e.g. [fullAuto]).
         *
         * Example:
         * ```kotlin
         * val config = DateTimePeriodFormatBuilder.defaultConfig
         * ```
         */
        val defaultConfig: DateTimePeriodFormatBuilder.() -> Unit = {
            fullAuto()
        }
    }
}

/**
 * Creates a [DateTimePeriodFormat] instance using a DSL configuration block.
 *
 * Example:
 * ```kotlin
 * val format = DateTimePeriodFormat {
 *     calendar {
 *         years = UnitVisibility.Always
 *     }
 * }
 * ```
 *
 * @param block The configuration block applied to the [DateTimePeriodFormatBuilder].
 * @return The configured [DateTimePeriodFormat].
 */
fun DateTimePeriodFormat(
    block: DateTimePeriodFormatBuilder.() -> Unit = DateTimePeriodFormatBuilder.defaultConfig
): DateTimePeriodFormat = DateTimePeriodFormatBuilder().apply(block).build()