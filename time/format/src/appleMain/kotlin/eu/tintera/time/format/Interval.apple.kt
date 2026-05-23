package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlinx.cinterop.UnsafeNumber
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toNSDate
import kotlinx.datetime.toNSTimeZone
import platform.Foundation.NSDateInterval
import platform.Foundation.NSDateIntervalFormatter
import kotlin.time.Instant

@OptIn(UnsafeNumber::class)
internal actual fun platformIntervalFormat(
    from: Instant,
    to: Instant,
    format: DateTimeFormat,
    locale: AppLocale,
    timeZone: TimeZone
): String {

    val formatter = NSDateIntervalFormatter().apply {
        this.locale = locale
        dateTemplate = format.toDateTimeCldrSkeleton()
        this.timeZone = timeZone.toNSTimeZone()
    }

    return formatter.stringFromDateInterval(NSDateInterval(from.toNSDate(), to.toNSDate())) ?: ""
}