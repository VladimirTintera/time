package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlinx.datetime.LocalDateTime

internal fun platformDateTimeFormat(
    date: LocalDateTime,
    locale: AppLocale,
    format: DateTimeFormat,
    dateFormat: DateFormat?,
    timeFormat: TimeFormat?
): String {

    dateFormat?.also {
        if (format.isDateFormatEmpty()) throw EmptyFormatConfigurationException("Date format cannot be empty. At least one date component must be configured.")
    }

    timeFormat?.also {
        if (format.isTimeFormatEmpty()) throw EmptyFormatConfigurationException("Time format cannot be empty. At least one time component must be configured.")
    }

    if (format.isDateFormatEmpty() && format.isTimeFormatEmpty()) throw EmptyFormatConfigurationException("Date and time formats cannot be empty. At least one date or time component must be configured.")

    return nativeDateTimeFormat(
        date = date,
        locale = locale,
        format = format
    )
}

internal expect fun nativeDateTimeFormat(
    date: LocalDateTime,
    locale: AppLocale,
    format: DateTimeFormat
): String
