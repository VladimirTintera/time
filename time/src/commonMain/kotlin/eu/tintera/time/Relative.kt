package eu.tintera.time

import kotlin.time.Clock
import kotlin.time.Instant

enum class RelativeUnitStyle {
    Full,   // "před 5 minutami", "včera"
    Short,  // "před 5 min.", "včera"
    Narrow  // "před 5 min" (extrémně zkrácené pro malé displeje)
}

internal expect fun formatRelativeTime(
    target: Instant,
    now: Instant,
    style: RelativeUnitStyle
): String