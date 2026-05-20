package eu.tintera.time

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number

fun LocalDate.format(format: DateFormat): String = formatDateTime(
    LocalDateTime(
        year = year,
        month = month.number,
        day = day,
        hour = 0, minute = 0, second = 0, nanosecond = 0
    ),
    format = DateTimeFormatImpl(dateFormat = format, timeFormat = null)
)

fun LocalDate.format(block: DateFormatBuilder.() -> Unit) = format(
    format = dateFormat(
        base = null,
        block = block
    )
)

// Vrátí např. "duben" nebo "April" podle locale zařízení
fun LocalDate.formatMonthName(abbrev: Boolean = false): String = format(
    dateFormat {
        day = null
        year = null
        weekDay = null
        month = if (abbrev) MonthFormat.ShortName else MonthFormat.FullName
    }
)

// Vrátí např. "středa" nebo "Wednesday" podle locale zařízení
fun LocalDate.formatWeekDayName(abbrev: Boolean = false): String = format(
    dateFormat {
        day = null
        year = null
        month = null
        weekDay = if (abbrev) WeekDayFormat.ShortName else WeekDayFormat.FullName
    }
)