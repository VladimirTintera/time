package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.convert
import kotlinx.datetime.number
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class)
internal actual fun createDateTimeFormatterFactory(locale: AppLocale): DateTimeFormatterFactory<*> {

    val utcZone = NSTimeZone.timeZoneWithName("UTC")
    val utcCalendar = NSCalendar.calendarWithIdentifier(NSCalendarIdentifierGregorian)?.apply {
        utcZone?.also { timeZone = it }
    }

    return object : DateTimeFormatterFactory<NSDateFormatter> {

        override fun pattern(skeleton: String, dateFormat: DateFormat?, timeFormat: TimeFormat?): NSDateFormatter {
            val template = skeleton.toDateTimeTemplate(locale)
            return NSDateFormatter().apply {
                this.locale = locale
                utcZone?.also { timeZone = it }
                template?.also {
                    setLocalizedDateFormatFromTemplate(it)
                    val iosPattern = this.dateFormat
                    this.dateFormat = iosPattern.localizedPatternFix(skeleton)
                }
            }
        }

        override fun formatter(pattern: NSDateFormatter): DateTimeFormatter {
            return DateTimeFormatter { date ->

                val components = NSDateComponents().apply {
                    year = date.year.convert()
                    month = date.month.number.convert()
                    day = date.day.convert()
                    hour = date.hour.convert()
                    minute = date.minute.convert()
                    second = date.second.convert()
                    nanosecond = date.nanosecond.convert()
                }

                val nsDate = utcCalendar?.dateFromComponents(components) ?: NSDate()
                (pattern.copy() as NSDateFormatter).stringFromDate(nsDate)
            }
        }

    }
}