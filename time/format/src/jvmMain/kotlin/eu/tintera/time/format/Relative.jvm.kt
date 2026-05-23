package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import java.util.*
import kotlin.time.Instant

internal actual fun platformRelativeTimeFormat(
    target: Instant,
    now: Instant,
    style: RelativeUnitStyle,
    locale: AppLocale
): String {
    val p = org.ocpsoft.prettytime.PrettyTime(locale)
    return p.format(Date(target.toEpochMilliseconds()))
}