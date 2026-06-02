package eu.tintera.time.format


/**
 * Configuration for formatting [kotlin.time.Duration] values into localized text.
 *
 * Extends [ClockComponents] to control visibility of time components (hours, minutes, seconds).
 *
 * Example:
 * ```kotlin
 * val format = DurationFormat {
 *     width = FormatStyle.Full
 *     hours = UnitVisibility.Always
 * }
 * ```
 */
class DurationFormat internal constructor(
    internal val block: DurationFormatScope.() -> Unit = DurationFormatScope.defaultConfig
) {
    companion object {
        operator fun invoke(
            block: DurationFormatScope.() -> Unit = DurationFormatScope.defaultConfig
        ): DurationFormat = DurationFormat(block)
    }
}
