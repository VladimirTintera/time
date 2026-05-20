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
    format = date(
        base = null,
        block = block
    )
)

// Vrátí např. "duben" nebo "April" podle locale zařízení
fun LocalDate.formatMonthName(abbrev: Boolean = false): String = format(
    date {
        day = null
        year = null
        weekDay = null
        month = if (abbrev) MonthFormat.ShortName else MonthFormat.FullName
    }
)

// Vrátí např. "středa" nebo "Wednesday" podle locale zařízení
fun LocalDate.formatWeekDayName(abbrev: Boolean = false): String = format(
    date {
        day = null
        year = null
        month = null
        weekDay = if (abbrev) WeekDayFormat.ShortName else WeekDayFormat.FullName
    }
)

fun LocalDate.formatInterval(
    to: LocalDate,
    format: DateFormat
) = formatInterval(
    from = LocalDateTime(
        year = year,
        month = month.number,
        day = day,
        hour = 0, minute = 0, second = 0, nanosecond = 0
    ),
    to = LocalDateTime(
        year = to.year,
        month = to.month.number,
        day = to.day,
        hour = 0, minute = 0, second = 0, nanosecond = 0
    ),
    format = dateTimeFormat {
        date {
            from(format)
        }
    }
)

fun LocalDate.formatInterval(
    to: LocalDate,
    block: DateFormatBuilder.() -> Unit
) = formatInterval(
    to = to,
    format = date(
        base = null,
        block = block
    )
)