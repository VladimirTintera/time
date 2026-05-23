package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.locale.getCurrentLocale
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.isoDayNumber

/**
 * Returns the first day of the week based on the current locale.
 *
 * This function provides a platform-specific implementation to determine whether
 * the week starts on Sunday, Monday, or another day.
 *
 * Example:
 * ```kotlin
 * val firstDay = getFirstDayOfWeek()
 * // firstDay will be DayOfWeek.SUNDAY in the US, DayOfWeek.MONDAY in the UK
 * ```
 *
 * @return The [DayOfWeek] representing the first day of the week.
 */
expect fun getFirstDayOfWeek(): DayOfWeek

/**
 * Formats the name of this [kotlinx.datetime.Month] into a localized string.
 *
 * This extension function leverages the formatting capabilities of [LocalDate] to
 * provide a human-readable representation of the month.
 *
 * Example:
 * ```kotlin
 * val month = Month.JANUARY
 * val fullName = month.formatName() // "January"
 * val shortName = month.formatName(abbrev = true) // "Jan"
 * ```
 *
 * @param abbrev Whether to return the abbreviated month name (e.g., "Jan") or the full name (e.g., "January").
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @return The formatted month name.
 */
fun Month.formatName(
    format: MonthFormat.Name = MonthFormat.Name.Full,
    locale: AppLocale = getCurrentLocale()
): String {
    val dummyDate = LocalDate(year = 2026, month = this, day = 1)
    return dummyDate.formatMonthName(format = format, locale = locale)
}

/**
 * Formats the name of this [DayOfWeek] into a localized string.
 *
 * This extension function calculates a dummy date that falls on the specified day of the week
 * and then uses the formatting capabilities of [LocalDate] to get its name.
 *
 * Example:
 * ```kotlin
 * val day = DayOfWeek.MONDAY
 * val fullName = day.formatName() // "Monday"
 * val shortName = day.formatName(abbrev = true) // "Mon"
 * ```
 *
 * @param abbrev Whether to return the abbreviated day name (e.g., "Mon") or the full name (e.g., "Monday").
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @return The formatted day of the week name.
 */
fun DayOfWeek.formatName(
    format: WeekDayFormat = WeekDayFormat.FullName,
    locale: AppLocale = getCurrentLocale()
): String {
    // January 1, 2026, was a Thursday (DayOfWeek.THURSDAY = 4).
    // We calculate an offset from Thursday to the target day to hit the correct day of the week.
    val safeDay = 10 + (this.isoDayNumber - 4)

    val dummyDate = LocalDate(year = 2026, month = 1, day = safeDay)
    return dummyDate.formatWeekDayName(
        format = format,
        locale = locale
    )
}

expect fun getDecimalSeparator(locale: AppLocale = getCurrentLocale()): String