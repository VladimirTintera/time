package eu.tintera.time.format

import eu.tintera.time.core.TimeDslMarker

@TimeDslMarker
open class ClockComponentsScope internal constructor() {
    /**
     * Visibility setting for the hours unit.
     */
    var hours: UnitVisibility? = null

    /**
     * Visibility setting for the minutes unit.
     */
    var minutes: UnitVisibility? = null

    /**
     * Visibility setting for the seconds unit.
     */
    var seconds: UnitVisibility? = null

    /**
     * Copies settings from another [ClockComponents] instance.
     *
     * Example:
     * ```kotlin
     * val source = ClockComponents { hours = UnitVisibility.Always }
     * val builder = ClockComponentsBuilder().apply {
     *     from(source)
     * }
     * ```
     *
     * @param clock The source clock components configuration to copy.
     */
    internal fun from(clock: ClockComponents) {
        hours = clock.hours
        minutes = clock.minutes
        seconds = clock.seconds
    }

    internal fun full(unitVisibility: UnitVisibility = UnitVisibility.Auto) {
        hours = unitVisibility
        minutes = unitVisibility
        seconds = unitVisibility
    }

    internal fun fullAuto() = full(UnitVisibility.Auto)
    internal fun fullRequired() = full(UnitVisibility.Required)

    internal open fun build(): ClockComponents = ClockComponentsImpl(
        hours = hours,
        minutes = minutes,
        seconds = seconds
    )

    companion object {
        /**
         * The default configuration block for [ClockComponentsScope].
         *
         * By default, it sets all clock components to auto visibility (e.g. [UnitVisibility.Auto]).
         *
         * Example:
         * ```kotlin
         * val config = ClockComponentsBuilder.defaultConfig
         * ```
         */
        val defaultConfig: ClockComponentsScope.() -> Unit = {
            fullAuto()
        }
    }
}