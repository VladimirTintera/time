package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlin.time.Instant

internal expect fun platformRelativeTimeFormat(
    target: Instant,
    now: Instant,
    style: FormatStyle,
    locale: AppLocale
): String
