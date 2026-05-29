package eu.tintera.time.format

import eu.tintera.time.core.TimeDslMarker

/**
 * Configuration that determines the visibility and formatting of calendar-based date components
 * (years, months, days).
 *
 * Example:
 * ```kotlin
 * val components = CalendarComponents {
 *     years = UnitVisibility.Always
 *     months = UnitVisibility.IfNotEmpty
 * }
 * ```
 */
interface CalendarComponents {
    /**
     * Visibility setting for the years unit. If null, the years unit is omitted from formatting.
     */
    val years: UnitVisibility?

    /**
     * Visibility setting for the months unit. If null, the months unit is omitted from formatting.
     */
    val months: UnitVisibility?

    /**
     * Visibility setting for the days unit. If null, the days unit is omitted from formatting.
     */
    val days: UnitVisibility?
}

internal data class CalendarComponentsImpl(
    override val years: UnitVisibility? = null,
    override val months: UnitVisibility? = null,
    override val days: UnitVisibility? = null,
) : CalendarComponents

/**
 * Builder for constructing [CalendarComponents] configurations using a DSL style.
 *
 * Example:
 * ```kotlin
 * val builder = CalendarComponentsBuilder().apply {
 *     years = UnitVisibility.Always
 * }
 * val components = builder.build()
 * ```
 */
@TimeDslMarker
open class CalendarComponentsBuilder internal constructor() {

    /**
     * Visibility setting for the years unit.
     */
    var years: UnitVisibility? = null

    /**
     * Visibility setting for the months unit.
     */
    var months: UnitVisibility? = null

    /**
     * Visibility setting for the days unit.
     */
    var days: UnitVisibility? = null

    /**
     * Copies settings from another [CalendarComponents] instance.
     *
     * Example:
     * ```kotlin
     * val source = CalendarComponents { years = UnitVisibility.Always }
     * val builder = CalendarComponentsBuilder().apply {
     *     from(source)
     * }
     * ```
     *
     * @param components The source components configuration to copy.
     */
    fun from(components: CalendarComponents) {
        years = components.years
        months = components.months
        days = components.days
    }

    /**
     * Sets the visibility of all calendar components (years, months, days) to the specified [visibility].
     *
     * Example:
     * ```kotlin
     * val components = CalendarComponents {
     *     full(UnitVisibility.Always)
     * }
     * ```
     *
     * @param visibility The visibility setting to apply to all calendar components.
     */
    fun full(
        visibility: UnitVisibility
    ) {
        years = visibility
        months = visibility
        days = visibility
    }

    /**
     * Sets the visibility of all calendar components to [UnitVisibility.Auto].
     *
     * Example:
     * ```kotlin
     * val components = CalendarComponents {
     *     fullAuto()
     * }
     * ```
     */
    fun fullAuto() = full(UnitVisibility.Auto)

    /**
     * Sets the visibility of all calendar components to [UnitVisibility.Required].
     *
     * Example:
     * ```kotlin
     * val components = CalendarComponents {
     *     fullRequired()
     * }
     * ```
     */
    fun fullRequired() = full(UnitVisibility.Required)

    internal open fun build(): CalendarComponents = CalendarComponentsImpl(
        years = years,
        months = months,
        days = days
    )

    companion object {
        /**
         * The default configuration block for [CalendarComponentsBuilder].
         *
         * By default, it sets all calendar components to auto visibility (e.g. [UnitVisibility.Auto]).
         *
         * Example:
         * ```kotlin
         * val config = CalendarComponentsBuilder.defaultConfig
         * ```
         */
        val defaultConfig: CalendarComponentsBuilder.() -> Unit = {
            fullAuto()
        }
    }
}

/**
 * Creates a new [CalendarComponents] configuration using a DSL configuration block.
 *
 * Example:
 * ```kotlin
 * val components = CalendarComponents {
 *     days = UnitVisibility.Always
 * }
 * ```
 *
 * @param block The configuration block applied to the [CalendarComponentsBuilder].
 * @return The configured [CalendarComponents] instance.
 */
fun CalendarComponents(
    block: CalendarComponentsBuilder.() -> Unit = CalendarComponentsBuilder.defaultConfig
): CalendarComponents = CalendarComponentsBuilder().apply(block).build()