package eu.tintera.time.format

import js.date.Date
import js.intl.*
import js.intl.DayFormat
import js.intl.HourFormat
import js.intl.MinuteFormat
import js.intl.MonthFormat
import js.intl.SecondFormat
import js.intl.YearFormat
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import web.navigator.navigator
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.toJsString
import eu.tintera.time.format.DayFormat as LibDayFormat
import eu.tintera.time.format.HourFormat as LibHourFormat
import eu.tintera.time.format.MinuteFormat as LibMinuteFormat
import eu.tintera.time.format.MonthFormat as LibMonthFormat
import eu.tintera.time.format.SecondFormat as LibSecondFormat
import eu.tintera.time.format.YearFormat as LibYearFormat

@OptIn(ExperimentalWasmJsInterop::class)
internal actual fun formatDateTime(
    date: LocalDateTime,
    locale: AppLocale?,
    format: DateTimeFormat
): String = Date(
    Date.UTC(
        date.year,
        date.month.number - 1,
        date.day,
        date.hour,
        date.minute,
        date.second,
        date.nanosecond / 1_000_000
    )
).toLocaleString(
    (locale?.languageTag ?: navigator.language).toJsString(),
    format.toOptions("UTC")
)

private fun DateTimeFormat.toOptions(
    timeZone: String
): DateTimeFormatOptions = jsObject {
    when (dateFormat?.year) {
        LibYearFormat.FourDigits -> YearFormat.numeric
        LibYearFormat.TwoDigits -> YearFormat.twoDigit
        null -> null
    }?.also { year = it }

    when (dateFormat?.month) {
        LibMonthFormat.FullName -> MonthFormat.long
        LibMonthFormat.ShortName -> MonthFormat.short
        LibMonthFormat.Padded -> MonthFormat.twoDigit
        LibMonthFormat.Numeric -> MonthFormat.numeric
        null -> null
    }?.also { month = it }

    when (dateFormat?.day) {
        LibDayFormat.Numeric -> DayFormat.numeric
        LibDayFormat.Padded -> DayFormat.twoDigit
        null -> null
    }?.also { day = it }

    when (timeFormat?.hour) {
        LibHourFormat.Auto.Numeric, LibHourFormat.Digital12.Numeric, LibHourFormat.Digital24h.Numeric -> HourFormat.numeric
        LibHourFormat.Auto.Padded, LibHourFormat.Digital12.Padded, LibHourFormat.Digital24h.Padded -> HourFormat.twoDigit
        null -> null
    }?.also { hour = it }


    when (timeFormat?.minute) {
        LibMinuteFormat.Padded -> MinuteFormat.twoDigit
        LibMinuteFormat.Numeric -> MinuteFormat.numeric
        null -> null
    }?.also { minute = it }


    when (timeFormat?.second) {
        LibSecondFormat.Padded -> SecondFormat.twoDigit
        LibSecondFormat.Numeric -> SecondFormat.numeric
        null -> null
    }?.also { second = it }

    if (timeFormat?.second != null) {
        timeFormat?.fractionalSecond?.also {
            fractionalSecondDigits = it.digits
        }
    }

    when (dateFormat?.weekDay) {
        WeekDayFormat.FullName -> WeekdayFormat.long
        WeekDayFormat.ShortName -> WeekdayFormat.short
        null -> null
    }?.also { weekday = it }


    when (timeFormat?.periodStyle) {
        DayPeriodStyle.Required -> true
        DayPeriodStyle.None -> false
        else -> null
    }?.also { hour12 = it }

    this.timeZone = timeZone
}