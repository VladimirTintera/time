package eu.tintera.time

import kotlinx.datetime.LocalDateTime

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