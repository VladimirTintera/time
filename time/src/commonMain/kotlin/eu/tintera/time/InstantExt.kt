package eu.tintera.time

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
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