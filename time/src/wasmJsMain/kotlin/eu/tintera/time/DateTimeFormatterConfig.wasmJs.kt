package eu.tintera.time

import js.date.Date
import js.intl.DateTimeFormatOptions
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

@OptIn(ExperimentalWasmJsInterop::class)
internal actual fun formatDateTime(
    date: kotlinx.datetime.LocalDateTime,
    format: DateTimeFormat
): String {
    val epoch = date.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds().toDouble()
    val jsDate = Date(epoch)

    val options = createOptions(
        yearOpt = when (format.dateFormat?.year) {
            YearFormat.FourDigits -> "numeric"
            YearFormat.TwoDigits -> "2-digit"
            null -> null
        },
        monthOpt = when (format.dateFormat?.month) {
            MonthFormat.FullName -> "long"
            MonthFormat.ShortName -> "short"
            MonthFormat.PaddedNumber -> "2-digit"
            MonthFormat.Number -> "numeric"
            null -> null
        },
        dayOpt = when (format.dateFormat?.day) {
            DayFormat.Normal -> "numeric"
            DayFormat.Padded -> "2-digit"
            null -> null
        },
        hourOpt = when (format.timeFormat?.hour) {
            HourFormat.AutoPadded -> "2-digit"
            HourFormat.Auto -> "numeric"
            else -> if (format.timeFormat?.hour != null) "numeric" else null
        },
        minuteOpt = when (format.timeFormat?.minute) {
            MinuteFormat.Padded -> "2-digit"
            MinuteFormat.Normal -> "numeric"
            null -> null
        },
        secondOpt = if (format.timeFormat?.includeMilliseconds == true || format.timeFormat?.includeSeconds == true) "2-digit" else null,
        fractionalDigits = if (format.timeFormat?.includeMilliseconds == true) 3 else 0,
        weekDayOpt = when (format.dateFormat?.weekDay) {
            WeekDayFormat.FullName -> "long"
            WeekDayFormat.ShortName -> "short"
            null -> null
        }
    )



    return jsDate.toLocaleString(locales = "default".toJsString(), options = options)
}

// Magická Wasm funkce: Vezme Kotlin parametry a vrátí čistý JS objekt
@OptIn(ExperimentalWasmJsInterop::class)
private fun createOptions(
    yearOpt: String?,
    monthOpt: String?,
    dayOpt: String?,
    weekDayOpt: String?,
    hourOpt: String?,
    minuteOpt: String?,
    secondOpt: String?,
    fractionalDigits: Int
): DateTimeFormatOptions = js(
    """
    {
        const opts = {};
        if (yearOpt !== null) opts.year = yearOpt;
        if (monthOpt !== null) opts.month = monthOpt;
        if (dayOpt !== null) opts.day = dayOpt;
        if (weekDayOpt !== null) opts.weekday = weekDayOpt;
        if (hourOpt !== null) opts.hour = hourOpt;
        if (minuteOpt !== null) opts.minute = minuteOpt;
        if (secondOpt !== null) opts.second = secondOpt;
        if (fractionalDigits > 0) opts.fractionalSecondDigits = fractionalDigits;
        return opts;
    }
"""
)