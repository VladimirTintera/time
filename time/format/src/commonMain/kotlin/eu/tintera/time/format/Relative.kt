package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlin.time.Instant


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
    style: FormatStyle,
    locale: AppLocale
): String
