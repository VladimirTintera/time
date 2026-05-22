package eu.tintera.time.format

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UnsafeNumber
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
internal actual fun formatDateTime(
    date: LocalDateTime,
    locale: AppLocale?,
    format: DateTimeFormat
): String {
    val currentLocale = locale?.let {
        NSLocale.localeWithLocaleIdentifier(it.languageTag)
    } ?: NSLocale.currentLocale

    // 1. Vytvoříme surové komponenty
    val components = NSDateComponents().apply {
        year = date.year
        month = date.month.number
        day = date.day
        hour = date.hour
        minute = date.minute
        second = date.second
        nanosecond = date.nanosecond
    }

    val utcZone = NSTimeZone.timeZoneWithName("UTC")
    val utcCalendar = NSCalendar.calendarWithIdentifier(NSCalendarIdentifierGregorian)?.apply {
        utcZone?.also { timeZone = it }
    }
    val nsDate = utcCalendar?.dateFromComponents(components) ?: NSDate()

    val nsTemplate = NSDateFormatter.dateFormatFromTemplate(
        tmplate = format.toCldrSkeleton(),
        options = 0u,
        locale = currentLocale
    )

    val formatter = NSDateFormatter().apply {
        this.locale = currentLocale
        utcZone?.also {
            timeZone = it
        }
        nsTemplate?.also {
            setLocalizedDateFormatFromTemplate(nsTemplate)
        }
    }

    return formatter.stringFromDate(nsDate)
}