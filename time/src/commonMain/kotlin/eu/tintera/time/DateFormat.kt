package eu.tintera.time

interface DateFormat {
    val weekDay: WeekDayFormat?
    val day: DayFormat?
    val month: MonthFormat?
    val year: YearFormat?
}

internal fun DateFormat.isEmpty() = weekDay == null && day == null && month == null && year == null

internal data class DateFormatImpl(
    override val weekDay: WeekDayFormat?,
    override val day: DayFormat?,
    override val month: MonthFormat?,
    override val year: YearFormat?,
) : DateFormat

internal fun DateFormat.toCldrSkeleton() = buildString {
    weekDay?.let { append(it.pattern) }
    day?.let { append(it.pattern) }
    month?.let { append(it.pattern) }
    year?.let { append(it.pattern) }
}

@DateTimeDslMarker
class DateFormatBuilder {
    var weekDay: WeekDayFormat? = null
    var day: DayFormat? = null
    var month: MonthFormat? = null
    var year: YearFormat? = null

    fun from(dateFormat: DateFormat) {
        weekDay = dateFormat.weekDay
        day = dateFormat.day
        month = dateFormat.month
        year = dateFormat.year
    }

    fun short() {
        day = DayFormat.Padded
        month = MonthFormat.Number
        year = YearFormat.TwoDigits
    }

    fun medium() {
        day = DayFormat.Normal
        month = MonthFormat.Number
        year = YearFormat.FourDigits
    }

    fun long() {
        day = DayFormat.Normal
        month = MonthFormat.FullName
        year = YearFormat.FourDigits
        weekDay = null
    }

    fun full() {
        day = DayFormat.Normal
        month = MonthFormat.FullName
        year = YearFormat.FourDigits
        weekDay = WeekDayFormat.FullName // Tohle dělá "Full" skutečným Fullem
    }

    fun build(): DateFormat {
        val format = DateFormatImpl(
            weekDay = weekDay,
            day = day,
            month = month,
            year = year
        )

        if (format.isEmpty()) {
            throw IllegalArgumentException(
                "TimeFormat cannot be empty. You must configure at least one date component"
            )
        }

        return format
    }
}

fun dateFormat(
    base: DateFormat? = null,
    block: DateFormatBuilder.() -> Unit
): DateFormat {

    val builder = DateFormatBuilder()
    base?.also {
        builder.from(it)
    }

    return builder.apply(block).build()
}