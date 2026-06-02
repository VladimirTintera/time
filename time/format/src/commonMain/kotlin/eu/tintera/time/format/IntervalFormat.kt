package eu.tintera.time.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime


class IntervalFormat internal constructor(
    block: DateTimeFormatScope<OpenEndRange<LocalDateTime>, OpenEndRange<LocalDate>, OpenEndRange<LocalTime>>.() -> Unit
) : BaseDateTimeFormat<OpenEndRange<LocalDateTime>, OpenEndRange<LocalDate>, OpenEndRange<LocalTime>>(block) {

    companion object {
        operator fun invoke(
            block: DateTimeFormatScope<OpenEndRange<LocalDateTime>, OpenEndRange<LocalDate>, OpenEndRange<LocalTime>>.() -> Unit = DateTimeFormatScope.defaultConfig()
        ): IntervalFormat = IntervalFormat(block)
    }
}

class IntervalDateFormat internal constructor(
    block: DateFormatScope<OpenEndRange<LocalDate>>.() -> Unit = DateFormatScope.defaultConfig()
) : BaseDateFormat<OpenEndRange<LocalDate>>(block) {
    companion object {
        operator fun invoke(
            block: DateFormatScope<OpenEndRange<LocalDate>>.() -> Unit = DateFormatScope.defaultConfig()
        ) : IntervalDateFormat = IntervalDateFormat(block)
    }
}