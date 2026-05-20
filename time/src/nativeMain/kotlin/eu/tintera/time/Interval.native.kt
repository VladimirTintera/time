package eu.tintera.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toNSDate
import platform.Foundation.NSDateIntervalFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.timeZoneWithName

internal actual fun formatPlatformInterval(
    from: LocalDateTime,
    to: LocalDateTime,
    format: DateTimeFormat
): String {
    val sysZone = TimeZone.currentSystemDefault()
    val startDate = from.toInstant(sysZone).toNSDate()
    val endDate = to.toInstant(sysZone).toNSDate()

    val intervalFormatter = NSDateIntervalFormatter().apply {
        locale = NSLocale.currentLocale
        timeZone = platform.Foundation.NSTimeZone.timeZoneWithName(sysZone.id)!!

        // Magie: NSDateIntervalFormatter umí přímo sežrat CLDR skeleton!
        // Vyrobíme skeleton z tvé existující metody
        dateTemplate = format.toCldrSkeleton()
    }

    return intervalFormatter.stringFromDate(startDate, toDate = endDate)
}