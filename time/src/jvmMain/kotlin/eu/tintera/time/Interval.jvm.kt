package eu.tintera.time

import kotlinx.datetime.LocalDateTime

internal actual fun formatPlatformInterval(
    from: LocalDateTime,
    to: LocalDateTime,
    format: DateTimeFormat
): String {
    // Jednoduchý, bezpečný fallback pro JVM, který využívá tvůj stávající dokonalý formátovač
    val startStr = formatDateTime(from, format)

    if (from.date == to.date) {
        // Pokud je to stejný den, stačí nám zformátovat jen konečný čas
        if (format.timeFormat != null) {
            val endTimeStr = formatDateTime(
                date = to,
                format = dateTimeFormat {
                    time {
                        format.timeFormat?.also {
                            from(it)
                        }
                    }
                }
            )
            return "$startStr – $endTimeStr"
        }
    }

    val endStr = formatDateTime(to, format)
    return "$startStr – $endStr"
}