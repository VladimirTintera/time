package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlin.time.Instant

/**
 * Defines the style of relative time units used for formatting.
 */
enum class RelativeUnitStyle {
    /**
     * Full textual representation of relative time (e.g., "5 minutes ago", "yesterday").
     */
    FULL,

    /**
     * Shortened textual representation of relative time (e.g., "5 mins ago").
     */
    SHORT,

    /**
     * Extremely shortened textual representation of relative time, suitable for small displays (e.g., "5m ago").
     */
    NARROW
}

/**
 * Platform-specific implementation for formatting relative time.
 *
 * @param target The target [Instant] to format.
 * @param now The reference [Instant] representing the current time.
 * @param style The desired [RelativeUnitStyle].
 * @return A string representing the relative time difference.
 */
internal expect fun platformRelativeTimeFormat(
    target: Instant,
    now: Instant,
    style: RelativeUnitStyle,
    locale: AppLocale
): String
