package eu.tintera.time.format

import eu.tintera.locale.AppLocale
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
internal actual fun platformDateTimeFormat(
    date: LocalDateTime,
    locale: AppLocale,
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
    locale.toJsString(),
    format.toOptions("UTC")
)

private fun DateTimeFormat.toOptions(
    timeZone: String
): DateTimeFormatOptions = jsObject {
    when (this@toOptions.year) {
        LibYearFormat.FourDigits -> YearFormat.numeric
        LibYearFormat.TwoDigits -> YearFormat.twoDigit
        null -> null
    }?.also { year = it }

    when (this@toOptions.month) {
        LibMonthFormat.Name.Full -> MonthFormat.long
        LibMonthFormat.Name.Short -> MonthFormat.short
        LibMonthFormat.Digital.Padded -> MonthFormat.twoDigit
        LibMonthFormat.Digital.Numeric -> MonthFormat.numeric
        null -> null
    }?.also { month = it }

    when (this@toOptions.day) {
        LibDayFormat.Numeric -> DayFormat.numeric
        LibDayFormat.Padded -> DayFormat.twoDigit
        null -> null
    }?.also { day = it }

    when (this@toOptions.hour) {
        LibHourFormat.Auto.Numeric, LibHourFormat.Digital12.Numeric, LibHourFormat.Digital24h.Numeric -> HourFormat.numeric
        LibHourFormat.Auto.Padded, LibHourFormat.Digital12.Padded, LibHourFormat.Digital24h.Padded -> HourFormat.twoDigit
        null -> null
    }?.also { hour = it }


    when (this@toOptions.minute) {
        LibMinuteFormat.Padded -> MinuteFormat.twoDigit
        LibMinuteFormat.Numeric -> MinuteFormat.numeric
        null -> null
    }?.also { minute = it }


    when (this@toOptions.second) {
        LibSecondFormat.Padded -> SecondFormat.twoDigit
        LibSecondFormat.Numeric -> SecondFormat.numeric
        null -> null
    }?.also { second = it }

    if (this@toOptions.second != null) {
        this@toOptions.fractionalSecond?.also {
            fractionalSecondDigits = it.digits
        }
    }

    when (this@toOptions.weekDay) {
        WeekDayFormat.FullName -> WeekdayFormat.long
        WeekDayFormat.ShortName -> WeekdayFormat.short
        null -> null
    }?.also { weekday = it }


    when (this@toOptions.periodStyle) {
        DayPeriodStyle.Required -> true
        DayPeriodStyle.None -> false
        else -> null
    }?.also { hour12 = it }

    this.timeZone = timeZone
}