package eu.tintera.time

import js.date.Date
import js.intl.*
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import web.navigator.navigator
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js
import kotlin.js.toJsString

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
) : DateTimeFormatOptions = jsObject {
    when (dateFormat?.year) {
        YearFormat.FourDigits -> js.intl.YearFormat.numeric
        YearFormat.TwoDigits -> js.intl.YearFormat.twoDigit
        null -> null
    }?.also { year = it }

    when (dateFormat?.month) {
        MonthFormat.FullName -> js.intl.MonthFormat.long
        MonthFormat.ShortName -> js.intl.MonthFormat.short
        MonthFormat.PaddedNumber -> js.intl.MonthFormat.twoDigit
        MonthFormat.Number -> js.intl.MonthFormat.numeric
        null -> null
    }?.also { month = it }

    when (dateFormat?.day) {
        DayFormat.Normal -> js.intl.DayFormat.numeric
        DayFormat.Padded -> js.intl.DayFormat.twoDigit
        null -> null
    }?.also { day = it }

    when (timeFormat?.hour) {
        HourFormat.Auto, HourFormat.TwentyFourHour, HourFormat.TwelveHour -> js.intl.HourFormat.numeric
        HourFormat.AutoPadded, HourFormat.TwentyFourHourPadded, HourFormat.TwelveHourPadded -> js.intl.HourFormat.twoDigit
        null -> null
    }?.also { hour = it }


    when (timeFormat?.minute) {
        MinuteFormat.Padded -> js.intl.MinuteFormat.twoDigit
        MinuteFormat.Normal -> js.intl.MinuteFormat.numeric
        null -> null
    }?.also { minute = it }


    if (timeFormat?.includeMilliseconds == true || timeFormat?.includeSeconds == true) second = SecondFormat.twoDigit

    if (timeFormat?.includeMilliseconds == true) fractionalSecondDigits = 3

    when (dateFormat?.weekDay) {
        WeekDayFormat.FullName -> WeekdayFormat.long
        WeekDayFormat.ShortName -> WeekdayFormat.short
        null -> null
    }?.also { weekday = it }


    when (timeFormat?.hour) {
        HourFormat.TwelveHour, HourFormat.TwelveHourPadded -> true
        HourFormat.TwentyFourHour, HourFormat.TwentyFourHourPadded -> false
        else -> null
    }?.also { hour12 = it }

    this.timeZone = timeZone
}