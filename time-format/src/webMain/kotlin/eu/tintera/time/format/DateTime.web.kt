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
        LibYearFormat.FOUR_DIGITS -> YearFormat.numeric
        LibYearFormat.TWO_DIGITS -> YearFormat.twoDigit
        null -> null
    }?.also { year = it }

    when (dateFormat?.month) {
        LibMonthFormat.FULL_NAME -> MonthFormat.long
        LibMonthFormat.SHORT_NAME -> MonthFormat.short
        LibMonthFormat.NUMBER_PADDED -> MonthFormat.twoDigit
        LibMonthFormat.NUMBER -> MonthFormat.numeric
        null -> null
    }?.also { month = it }

    when (dateFormat?.day) {
        LibDayFormat.NUMERIC -> DayFormat.numeric
        LibDayFormat.NUMERIC_PADDED -> DayFormat.twoDigit
        null -> null
    }?.also { day = it }

    when (timeFormat?.hour) {
        LibHourFormat.AUTO, LibHourFormat.NUMERIC_24_H, LibHourFormat.NUMERIC_12_H -> HourFormat.numeric
        LibHourFormat.AUTO_PADDED, LibHourFormat.NUMERIC_24_H_PADDED, LibHourFormat.NUMERIC_12_H_PADDED -> HourFormat.twoDigit
        null -> null
    }?.also { hour = it }


    when (timeFormat?.minute) {
        LibMinuteFormat.NUMERIC_PADDED -> MinuteFormat.twoDigit
        LibMinuteFormat.NUMERIC -> MinuteFormat.numeric
        null -> null
    }?.also { minute = it }


    when (timeFormat?.second) {
        LibSecondFormat.NUMERIC_PADDED -> SecondFormat.twoDigit
        LibSecondFormat.NUMERIC -> SecondFormat.numeric
        null -> null
    }?.also { second = it }

    if (timeFormat?.second != null) {
        timeFormat?.fractionalSecond?.also {
            fractionalSecondDigits = it.digits
        }
    }

    when (dateFormat?.weekDay) {
        WeekDayFormat.FULL_NAME -> WeekdayFormat.long
        WeekDayFormat.SHORT_NAME -> WeekdayFormat.short
        null -> null
    }?.also { weekday = it }


    when (timeFormat?.periodStyle) {
        DayPeriodStyle.REQUIRED -> true
        DayPeriodStyle.NONE -> false
        else -> null
    }?.also { hour12 = it }

    this.timeZone = timeZone
}