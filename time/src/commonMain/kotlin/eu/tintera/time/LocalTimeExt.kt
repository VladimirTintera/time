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
    format = timeFormat(base = null, block = block)
)