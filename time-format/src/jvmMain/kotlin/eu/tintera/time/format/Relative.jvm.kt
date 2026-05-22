package eu.tintera.time.format

import java.util.*
import kotlin.time.Instant

internal actual fun formatRelativeTime(
    target: Instant,
    now: Instant,
    style: RelativeUnitStyle,
    locale: AppLocale?
): String {

    val p = org.ocpsoft.prettytime.PrettyTime(
        locale?.let { Locale.forLanguageTag(it.languageTag) } ?: Locale.getDefault()
    )
    return p.format(Date(target.toEpochMilliseconds()))
}