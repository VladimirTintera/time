package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.locale.languageTag
import kotlinx.datetime.LocalDateTime

internal data class FormatterKey(
    val skeleton: String,
    val localeKey: String
)

internal expect val formatterCache: Cache<FormatterKey, DateTimeFormatter>

internal fun platformDateTimeFormat(
    date: LocalDateTime,
    locale: AppLocale,
    dateFormat: DateFormat?,
    timeFormat: TimeFormat?
): String {
    when {
        dateFormat == null && timeFormat == null -> throw EmptyFormatConfigurationException("Date and time format cannot be empty.")
        dateFormat != null && timeFormat != null -> {
            if (dateFormat.isEmpty() && timeFormat.isEmpty())
                throw EmptyFormatConfigurationException("Time format cannot be empty. At least one time component must be configured.")
        }

        dateFormat != null -> if (dateFormat.isEmpty()) throw EmptyFormatConfigurationException("Date format cannot be empty. At least one date component must be configured.")
        timeFormat != null -> if (timeFormat.isEmpty()) throw EmptyFormatConfigurationException("Time format cannot be empty. At least one time component must be configured.")
    }

    val skeleton = cldrSkeleton(
        dateFormat = dateFormat,
        timeFormat = timeFormat
    )


    val formatter = formatterCache.getOrPut(
        FormatterKey(
            skeleton = skeleton,
            localeKey = locale.languageTag
        )
    ) {
        createDateTimeFormatterFactory(
            locale = locale
        ).formatter(skeleton, dateFormat, timeFormat)
    }

    return formatter.format(date)
}

private fun DateFormat.isEmpty() = weekDay == null && day == null && month == null && year == null
