package eu.tintera.time.format

import eu.tintera.time.core.TimeDslMarker

/**
 * Configuration for formatting relative date-time differences (e.g., "3 days ago", "in 2 hours").
 *
 * Each unit can have an optional [UnitThreshold] specifying when it should start being used.
 *
 * Example:
 * ```kotlin
 * val format = RelativeDateTimeFormat {
 *     style = FormatStyle.Full
 *     days(2)
 * }
 * ```
 */
interface RelativeDateTimeFormat {
    /**
     * The style to use for formatting the unit names (full, short, narrow).
     */
    val style: FormatStyle

    val display: RelativeDisplay

    /** Threshold for formatting differences in years. If null, years are not used. */
    val years: UnitThreshold?

    /** Threshold for formatting differences in months. If null, months are not used. */
    val months: UnitThreshold?

    /** Threshold for formatting differences in days. If null, days are not used. */
    val days: UnitThreshold?

    /** Threshold for formatting differences in hours. If null, hours are not used. */
    val hours: UnitThreshold?

    /** Threshold for formatting differences in minutes. If null, minutes are not used. */
    val minutes: UnitThreshold?

    /** Threshold for formatting differences in seconds. If null, seconds are not used. */
    val seconds: UnitThreshold?
}

/**
 * Defines a threshold for when a time unit should be used for relative formatting.
 *
 * Example:
 * ```kotlin
 * val threshold = UnitThreshold(5)
 * ```
 */
interface UnitThreshold {
    /**
     * The minimum difference in this unit required to format the difference using this unit.
     */
    val min: Int
}

/**
 * Creates a [UnitThreshold] instance with the specified minimum value.
 *
 * Example:
 * ```kotlin
 * val threshold = UnitThreshold(min = 5)
 * ```
 *
 * @param min The minimum absolute value required to trigger this unit.
 * @return The configured [UnitThreshold].
 */
fun UnitThreshold(min: Int): UnitThreshold = UnitThresholdImpl(min = min)

internal data class UnitThresholdImpl(
    override val min: Int = 1
) : UnitThreshold

/**
 * Builder for constructing [RelativeDateTimeFormat] configurations using a DSL.
 *
 * Example:
 * ```kotlin
 * val builder = RelativeDateTimeFormatBuilder().apply {
 *     style = FormatStyle.Short
 *     hours(2)
 * }
 * val format = builder.build()
 * ```
 */
@TimeDslMarker
class RelativeDateTimeFormatBuilder internal constructor() : RelativeDateTimeFormat {
    /** The style to use for formatting. Defaults to [FormatStyle.Full]. */
    override var style: FormatStyle = FormatStyle.Full

    override val display: RelativeDisplay = RelativeDisplay.Idiomatic

    /** Threshold for formatting differences in years. */
    override var years: UnitThreshold? = null

    /** Threshold for formatting differences in months. */
    override var months: UnitThreshold? = null

    /** Threshold for formatting differences in days. */
    override var days: UnitThreshold? = null

    /** Threshold for formatting differences in hours. */
    override var hours: UnitThreshold? = null

    /** Threshold for formatting differences in minutes. */
    override var minutes: UnitThreshold? = null

    /** Threshold for formatting differences in seconds. Defaults to null (disabled). */
    override var seconds: UnitThreshold? = null

    /**
     * Configures all main relative units (years, months, days, hours, minutes) with a default threshold of 1.
     *
     * Example:
     * ```kotlin
     * val format = RelativeDateTimeFormat {
     *     full()
     * }
     * ```
     */
    fun full() {
        years = UnitThreshold(1)
        months = UnitThreshold(1)
        days = UnitThreshold(1)
        hours = UnitThreshold(1)
        minutes = UnitThreshold(1)
        seconds = null
    }

    /**
     * Configures the threshold for the years unit.
     *
     * Example:
     * ```kotlin
     * val format = RelativeDateTimeFormat {
     *     years(2)
     * }
     * ```
     *
     * @param min The minimum number of years, or null to disable relative years.
     */
    fun years(min: Int? = 1) {
        years = min?.let { UnitThresholdImpl(min) }
    }

    /**
     * Configures the threshold for the months unit.
     *
     * Example:
     * ```kotlin
     * val format = RelativeDateTimeFormat {
     *     months(2)
     * }
     * ```
     *
     * @param min The minimum number of months, or null to disable relative months.
     */
    fun months(min: Int? = 1) {
        months = min?.let { UnitThresholdImpl(min) }
    }

    /**
     * Configures the threshold for the days unit.
     *
     * Example:
     * ```kotlin
     * val format = RelativeDateTimeFormat {
     *     days(2)
     * }
     * ```
     *
     * @param min The minimum number of days, or null to disable relative days.
     */
    fun days(min: Int? = 1) {
        days = min?.let { UnitThresholdImpl(min) }
    }

    /**
     * Configures the threshold for the hours unit.
     *
     * Example:
     * ```kotlin
     * val format = RelativeDateTimeFormat {
     *     hours(2)
     * }
     * ```
     *
     * @param min The minimum number of hours, or null to disable relative hours.
     */
    fun hours(min: Int? = 1) {
        hours = min?.let { UnitThresholdImpl(min) }
    }

    /**
     * Configures the threshold for the minutes unit.
     *
     * Example:
     * ```kotlin
     * val format = RelativeDateTimeFormat {
     *     minutes(2)
     * }
     * ```
     *
     * @param min The minimum number of minutes, or null to disable relative minutes.
     */
    fun minutes(min: Int? = 1) {
        minutes = min?.let { UnitThresholdImpl(min) }
    }

    /**
     * Configures the threshold for the seconds unit.
     *
     * Example:
     * ```kotlin
     * val format = RelativeDateTimeFormat {
     *     seconds(10)
     * }
     * ```
     *
     * @param min The minimum number of seconds, or null to disable relative seconds.
     */
    fun seconds(min: Int? = 1) {
        seconds = min?.let { UnitThresholdImpl(min) }
    }

    internal fun build(): RelativeDateTimeFormat = this

    companion object {
        /**
         * The default configuration block for [RelativeDateTimeFormatBuilder].
         *
         * By default, it enables all relative units (years, months, days, hours, minutes) with a threshold of 1.
         *
         * Example:
         * ```kotlin
         * val config = RelativeDateTimeFormatBuilder.defaultConfig
         * ```
         */
        val defaultConfig: RelativeDateTimeFormatBuilder.() -> Unit = {
            full()
        }
    }
}

/**
 * Creates a [RelativeDateTimeFormat] instance using a DSL configuration block.
 *
 * Example:
 * ```kotlin
 * val format = RelativeDateTimeFormat {
 *     style = FormatStyle.Full
 *     days(2)
 * }
 * ```
 *
 * @param block The configuration block applied to [RelativeDateTimeFormatBuilder].
 * @return The configured [RelativeDateTimeFormat].
 */
fun RelativeDateTimeFormat(
    block: RelativeDateTimeFormatBuilder.() -> Unit = RelativeDateTimeFormatBuilder.defaultConfig
) = RelativeDateTimeFormatBuilder().apply(block).build()