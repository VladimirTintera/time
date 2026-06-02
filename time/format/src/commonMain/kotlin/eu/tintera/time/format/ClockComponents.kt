package eu.tintera.time.format

import eu.tintera.time.core.TimeDslMarker

/**
 * Configuration that determines the visibility and formatting of clock-based time components
 * (hours, minutes, seconds).
 *
 * Example:
 * ```kotlin
 * val components = ClockComponents {
 *     hours = UnitVisibility.Always
 *     minutes = UnitVisibility.IfNotEmpty
 * }
 * ```
 */
interface ClockComponents {
    /**
     * Visibility setting for the hours unit. If null, the hours unit is omitted from formatting.
     */
    val hours: UnitVisibility?

    /**
     * Visibility setting for the minutes unit. If null, the minutes unit is omitted from formatting.
     */
    val minutes: UnitVisibility?

    /**
     * Visibility setting for the seconds unit. If null, the seconds unit is omitted from formatting.
     */
    val seconds: UnitVisibility?
}

internal data class ClockComponentsImpl(
    override val hours: UnitVisibility? = null,
    override val minutes: UnitVisibility? = null,
    override val seconds: UnitVisibility? = null
) : ClockComponents



/**
 * Creates a new [ClockComponents] configuration using a DSL configuration block.
 *
 * Example:
 * ```kotlin
 * val components = ClockComponents {
 *     seconds = UnitVisibility.Always
 * }
 * ```
 *
 * @param block The configuration block applied to the [ClockComponentsScope].
 * @return The configured [ClockComponents] instance.
 */
fun ClockComponents(
    block: ClockComponentsScope.() -> Unit = ClockComponentsScope.defaultConfig
): ClockComponents = ClockComponentsScope().apply(block).build()