package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.locale.getCurrentLocale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant

/**
 * Formats this [LocalDate] into a string representation using the specified format.
 *
 * This function internally converts the [LocalDate] to a [LocalDateTime] at midnight
 * to apply the [DateFormat].
 *
 * Example:
 * ```kotlin
 * val date = LocalDate(2024, 1, 1)
 * val format = date { year = YearFormat.FourDigits; month = MonthFormat.FullName; day = DayFormat.Normal }
 * val formatted = date.format(format)
 * // formatted will be "January 1, 2024"
 * ```
 *
 * @param format The [DateFormat] configuration to apply.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @return The formatted date string.
 */
fun LocalDate.format(
    format: DateFormat,
    locale: AppLocale = getCurrentLocale()
): String = platformDateTimeFormat(
    LocalDateTime(
        year = year,
        month = month.number,
        day = day,
        hour = 0, minute = 0, second = 0, nanosecond = 0
    ),
    locale = locale,
    format = DateTimeFormat {
        date { from(format) }
    }
)

/**
 * Formats this [LocalDate] into a string representation using a DSL-configured format.
 *
 * This function provides a convenient way to define a [DateFormat] on-the-fly
 * using a DSL and apply it to the [LocalDate].
 *
 * Example:
 * ```kotlin
 * val date = LocalDate(2024, 1, 1)
 * val formatted = date.format {
 *     year = YearFormat.TwoDigits
 *     month = MonthFormat.PaddedNumber
 *     day = DayFormat.Padded
 * }
 * // formatted will be "01/01/24"
 * ```
 *
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @param block The DSL block for configuring the [DateFormat].
 * @return The formatted date string.
 */
fun LocalDate.format(
    locale: AppLocale = getCurrentLocale(),
    block: DateFormatBuilder.() -> Unit
) = format(
    format = dateFormat(
        block = block
    ),
    locale = locale
)

/**
 * Formats this [LocalDate] to return just the localized name of its month.
 *
 * By default, it returns the full month name (e.g., "April", "duben").
 * If `abbrev` is true, it returns the abbreviated name (e.g., "Apr", "dub").
 *
 * Example:
 * ```kotlin
 * val date = LocalDate(2024, 4, 1)
 * val monthName = date.formatMonthName()
 * // monthName will be "April"
 * val monthNameAbbr = date.formatMonthName(abbrev = true)
 * // monthNameAbbr will be "Apr"
 * ```
 *
 * @param abbrev Whether to return the abbreviated month name. Defaults to false.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @return The formatted month name string.
 */
fun LocalDate.formatMonthName(
    format: MonthFormat.Name,
    locale: AppLocale = getCurrentLocale()
): String = format(locale) {
    day = null
    year = null
    weekDay = null
    month = format
}

/**
 * Formats this [LocalDate] to return just the localized name of its day of the week.
 *
 * By default, it returns the full weekday name (e.g., "Wednesday", "středa").
 * If `abbrev` is true, it returns the abbreviated name (e.g., "Wed", "st").
 *
 * Example:
 * ```kotlin
 * val date = LocalDate(2024, 1, 1) // A Monday
 * val dayName = date.formatWeekDayName()
 * // dayName will be "Monday"
 * val dayNameAbbr = date.formatWeekDayName(abbrev = true)
 * // dayNameAbbr will be "Mon"
 * ```
 *
 * @param abbrev Whether to return the abbreviated weekday name. Defaults to false.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @return The formatted weekday name string.
 */
fun LocalDate.formatWeekDayName(
    format: WeekDayFormat = WeekDayFormat.FullName,
    locale: AppLocale = getCurrentLocale()
): String = format(
    dateFormat {
        day = null
        year = null
        month = null
        weekDay = format
    },
    locale = locale
)

/**
 * Formats the interval between this [LocalDate] and another [LocalDate] as a string.
 *
 * This function is useful for displaying a date range, such as the start and end of an event.
 *
 * Example:
 * ```kotlin
 * val start = LocalDate(2024, 1, 10)
 * val end = LocalDate(2024, 1, 20)
 * val format = date { month = MonthFormat.ShortName; day = DayFormat.Normal }
 * val formatted = start.formatInterval(end, format)
 * // formatted will be "Jan 10 – 20"
 * ```
 *
 * @param to The end of the date interval.
 * @param format The [DateFormat] to apply to both the start and end of the interval.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @return The formatted interval string.
 */
fun LocalDate.intervalFormat(
    to: LocalDate,
    format: DateFormat,
    locale: AppLocale = getCurrentLocale(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    onSameDate: SameDayCombiner = defaultSameDayCombiner(),
    onSameMonth: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onSameYear: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onDifferentDate: DifferentDateTimeCombiner = defaultDifferentDateTimeCombiner()
) = intervalFormat(
    from = LocalDateTime(
        year = year,
        month = month.number,
        day = day,
        hour = 0, minute = 0, second = 0, nanosecond = 0
    ).toInstant(timeZone),
    to = LocalDateTime(
        year = to.year,
        month = to.month.number,
        day = to.day,
        hour = 0, minute = 0, second = 0, nanosecond = 0
    ).toInstant(timeZone),
    format = DateTimeFormat {
        date {
            from(format)
        }
    },
    locale = locale,
    timeZone = timeZone,
    onSameDate = onSameDate,
    onSameMonth = onSameMonth,
    onSameYear = onSameYear,
    onDifferentDate = onDifferentDate,
)

/**
 * Formats the interval between this [LocalDate] and another [LocalDate] using a DSL-configured format.
 *
 * This function provides a convenient way to define a [DateFormat] on-the-fly
 * using a DSL and apply it to the date interval.
 *
 * Example:
 * ```kotlin
 * val start = LocalDate(2024, 1, 10)
 * val end = LocalDate(2024, 1, 20)
 * val formatted = start.formatInterval(end) {
 *     month = MonthFormat.ShortName
 *     day = DayFormat.Normal
 * }
 * // formatted will be "Jan 10 – 20"
 * ```
 *
 * @param to The end of the date interval.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @param block The DSL block for configuring the [DateFormat].
 * @return The formatted interval string.
 */
fun LocalDate.intervalFormat(
    to: LocalDate,
    locale: AppLocale = getCurrentLocale(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    onSameDate: SameDayCombiner = defaultSameDayCombiner(),
    onSameMonth: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onSameYear: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onDifferentDate: DifferentDateTimeCombiner = defaultDifferentDateTimeCombiner(),
    block: DateTimeFormatBuilder.() -> Unit
) = intervalFormat(
    to = to,
    format = DateTimeFormat(
        block = block
    ),
    locale = locale,
    timeZone = timeZone,
    onSameDate = onSameDate,
    onSameMonth = onSameMonth,
    onSameYear = onSameYear,
    onDifferentDate = onDifferentDate,
)
