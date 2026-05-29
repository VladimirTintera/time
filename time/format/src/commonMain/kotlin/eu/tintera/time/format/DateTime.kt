package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.locale.languageTag
import kotlinx.datetime.LocalDateTime

private data class FormatterKey(
    val skeleton: String,
    val localeKey: String
)

private val formatterCache = Cache<FormatterKey, DateTimeFormatter>()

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

    val factory = createDateTimeFormatterFactory(locale)

    val formatter = if (factory.isCacheAllowed) formatterCache.getOrPut(
        FormatterKey(
            skeleton = skeleton,
            localeKey = locale.languageTag
        )
    ) {
        factory.executePipeline(skeleton, dateFormat, timeFormat)
    } else factory.executePipeline(skeleton, dateFormat, timeFormat)

    return formatter.format(date)
}

private fun <P> DateTimeFormatterFactory<P>.executePipeline(
    skeleton: String, dateFormat: DateFormat?, timeFormat: TimeFormat?
): DateTimeFormatter {
    val pattern = this.pattern(skeleton, dateFormat, timeFormat)
    return formatter(pattern)
}


private fun DateFormat.isEmpty() = weekDay == null && day == null && month == null && year == null
