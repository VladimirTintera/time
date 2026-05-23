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
    format.dateTimeFormatOptions("UTC")
)

