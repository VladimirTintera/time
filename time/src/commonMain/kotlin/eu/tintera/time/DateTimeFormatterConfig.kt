package eu.tintera.time

import kotlinx.datetime.LocalDateTime

data class DateTimeFormatterConfig(
    val weekDay: WeekDayFormat? = null,
    val day: DayFormat? = DayFormat.Normal,
    val month: MonthFormat? = MonthFormat.FullName,
    val year: YearFormat? = YearFormat.FourDigits,

    val hour: HourFormat? = null,
    val minute: MinuteFormat? = null,
    val includeSeconds: Boolean = false,
    val includeMilliseconds: Boolean = false,
    val includeAmPm: Boolean = false
) {
    fun toCldrSkeleton(): String = buildString {
        weekDay?.let { append(it.pattern) }
        day?.let { append(it.pattern) }
        month?.let { append(it.pattern) }
        year?.let { append(it.pattern) }

        hour?.let { append(it.pattern) }
        minute?.let { append(it.pattern) }
        if (includeSeconds) append("ss")
        if (includeMilliseconds) append("SSS")
    }
    
    companion object {
        val DateOnly = DateTimeFormatterConfig()

        val DateShort = DateTimeFormatterConfig(
            month = MonthFormat.Number,
            year = YearFormat.TwoDigits
        )

        val TimeOnly = DateTimeFormatterConfig(
            day = null, month = null, year = null,
            hour = HourFormat.Auto, minute = MinuteFormat.Padded
        )

        val DateTimeFull = DateTimeFormatterConfig(
            hour = HourFormat.Auto, minute = MinuteFormat.Padded
        )
    }
}

internal expect fun formatDateTime(
    date: LocalDateTime,
    config: DateTimeFormatterConfig
): String