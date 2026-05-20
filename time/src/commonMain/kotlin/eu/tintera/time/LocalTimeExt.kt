package eu.tintera.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

fun LocalTime.format(format: TimeFormat): String = formatDateTime(
    date = LocalDateTime(
        year = 1970,
        month = 1,
        day = 1,
        hour = hour,
        minute = minute,
        second = second,
        nanosecond = nanosecond
    ),
    format = DateTimeFormatImpl(dateFormat = null, timeFormat = format)
)

fun LocalTime.format(
    block: TimeFormatBuilder.() -> Unit
) = format(
    format = time(base = null, block = block)
)

fun LocalDateTime.formatInterval(
    to: LocalDateTime,
    format: DateTimeFormat
) = formatInterval(
    from = this,
    to = to,
    format = format
)

fun LocalDateTime.formatInterval(
    to: LocalDateTime,
    block: DateTimeFormatBuilder.() -> Unit
) = formatInterval(
    from = this,
    to = to,
    format = dateTimeFormat(base = null, block = block)
)