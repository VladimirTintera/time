package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlinx.datetime.LocalDateTime

internal expect fun platformDateTimeFormat(
    date: LocalDateTime,
    locale: AppLocale,
    format: DateTimeFormat
): String
