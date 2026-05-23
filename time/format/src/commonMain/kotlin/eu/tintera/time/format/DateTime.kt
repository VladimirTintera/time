package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlinx.datetime.LocalDateTime




/**
 * Platform-specific implementation for formatting a [LocalDateTime].
 *
 * @param date The [LocalDateTime] to format.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @param format The [DateTimeFormat] configuration to apply.
 * @return The formatted date-time string.
 */
internal expect fun platformDateTimeFormat(
    date: LocalDateTime,
    locale: AppLocale,
    format: DateTimeFormat
): String
