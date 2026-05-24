package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import js.date.Date
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

internal actual fun platformIntervalFormat(
    from: Instant,
    to: Instant,
    format: DateTimeFormat,
    locale: AppLocale,
    timeZone: TimeZone
): String {
    val formatter = js.intl.DateTimeFormat(locales = locale, options = format.dateTimeFormatOptions(timeZone.toJsTimeZoneString()))
    return formatter.formatRange(Date(from.toEpochMilliseconds().toDouble()), Date(to.toEpochMilliseconds().toDouble()))
}