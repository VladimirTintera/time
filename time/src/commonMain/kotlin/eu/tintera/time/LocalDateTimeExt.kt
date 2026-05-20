package eu.tintera.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

fun LocalDateTime.format(format: DateTimeFormat): String {
    return formatDateTime(
        date = this,
        format = format
    )
}

fun LocalDateTime.format(block: DateTimeFormatBuilder.() -> Unit) = formatDateTime(
    date = this,
    format = dateTimeFormat(base = null, block = block)
)

fun LocalDateTime.formatRelative(
    now: LocalDateTime,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    style: RelativeUnitStyle = RelativeUnitStyle.Full
): String = formatRelativeTime(
    target = this.toInstant(timeZone),
    now = now.toInstant(timeZone),
    style = style
)