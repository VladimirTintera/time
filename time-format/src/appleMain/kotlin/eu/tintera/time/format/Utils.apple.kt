package eu.tintera.time.format

import kotlinx.cinterop.UnsafeNumber
import kotlinx.datetime.DayOfWeek
import platform.Foundation.NSCalendar
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleDecimalSeparator
import platform.Foundation.currentLocale
import platform.Foundation.localeWithLocaleIdentifier

@OptIn(UnsafeNumber::class)
actual fun getFirstDayOfWeek(): DayOfWeek {
    val firstWeekday = NSCalendar.currentCalendar.firstWeekday.toInt()

    val isoDayNumber = if (firstWeekday == 1) 7 else firstWeekday - 1

    return DayOfWeek(isoDayNumber)
}

actual fun getDecimalSeparator(locale: AppLocale?): String {
    val targetLocale = locale?.let { NSLocale.localeWithLocaleIdentifier(it.languageTag) } ?: NSLocale.currentLocale
    return targetLocale.objectForKey(NSLocaleDecimalSeparator) as? String ?: "."
}