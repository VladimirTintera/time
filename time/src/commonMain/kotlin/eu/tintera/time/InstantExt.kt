package eu.tintera.time

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

fun Instant.format(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    format: DateTimeFormat
) = formatDateTime(
    date = toLocalDateTime(timeZone),
    format = format
)

fun Instant.format(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    block: DateTimeFormatBuilder.() -> Unit
) = formatDateTime(
    date = toLocalDateTime(timeZone),
    format = dateTimeFormat(base = null, block = block)
)

fun Instant.formatRelative(
    now: Instant = Clock.System.now(),
    style: RelativeUnitStyle = RelativeUnitStyle.Full
): String = formatRelativeTime(this, now, style)

fun Instant.formatInterval(
    to: Instant,
    format: DateTimeFormat,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
) = formatInterval(
    from = toLocalDateTime(timeZone),
    to = to.toLocalDateTime(timeZone),
    format = format
)

fun Instant.formatInterval(
    to: Instant,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    block: DateTimeFormatBuilder.() -> Unit
) = formatInterval(
    from = toLocalDateTime(timeZone),
    to = to.toLocalDateTime(timeZone),
    format = dateTimeFormat(base = null, block = block)
)