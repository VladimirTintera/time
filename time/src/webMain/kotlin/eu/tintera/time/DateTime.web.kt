package eu.tintera.time

import js.date.Date
import js.intl.*
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import web.navigator.navigator
import kotlin.js.ExperimentalWasmJsInterop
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
        YearFormat.FOUR_DIGITS -> js.intl.YearFormat.numeric
        YearFormat.TWO_DIGITS -> js.intl.YearFormat.twoDigit
        null -> null
    }?.also { year = it }

    when (dateFormat?.month) {
        MonthFormat.FULL_NAME -> js.intl.MonthFormat.long
        MonthFormat.SHORT_NAME -> js.intl.MonthFormat.short
        MonthFormat.NUMBER_PADDED -> js.intl.MonthFormat.twoDigit
        MonthFormat.NUMBER -> js.intl.MonthFormat.numeric
        null -> null
    }?.also { month = it }

    when (dateFormat?.day) {
        DayFormat.NUMERIC -> js.intl.DayFormat.numeric
        DayFormat.NUMERIC_PADDED -> js.intl.DayFormat.twoDigit
        null -> null
    }?.also { day = it }

    when (timeFormat?.hour) {
        HourFormat.AUTO, HourFormat.NUMERIC_24_H, HourFormat.NUMERIC_12_H -> js.intl.HourFormat.numeric
        HourFormat.AUTO_PADDED, HourFormat.NUMERIC_24_H_PADDED, HourFormat.NUMERIC_12_H_PADDED -> js.intl.HourFormat.twoDigit
        null -> null
    }?.also { hour = it }


    when (timeFormat?.minute) {
        MinuteFormat.NUMERIC_PADDED -> js.intl.MinuteFormat.twoDigit
        MinuteFormat.NUMERIC -> js.intl.MinuteFormat.numeric
        null -> null
    }?.also { minute = it }


    when (timeFormat?.second) {
        SecondFormat.NUMERIC_PADDED -> js.intl.SecondFormat.twoDigit
        SecondFormat.NUMERIC -> js.intl.SecondFormat.numeric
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


    when (timeFormat?.hour) {
        HourFormat.NUMERIC_12_H, HourFormat.NUMERIC_12_H_PADDED -> true
        HourFormat.NUMERIC_24_H, HourFormat.NUMERIC_24_H_PADDED -> false
        else -> null
    }?.also { hour12 = it }

    this.timeZone = timeZone
}