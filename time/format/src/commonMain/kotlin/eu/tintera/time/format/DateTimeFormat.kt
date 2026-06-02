package eu.tintera.time.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

class DateTimeFormat internal constructor(
    block: DateTimeFormatScope<LocalDateTime, LocalDate, LocalTime>.() -> Unit
) : BaseDateTimeFormat<LocalDateTime, LocalDate, LocalTime>(block) {
    companion object {
        operator fun invoke(
            block: DateTimeFormatScope<LocalDateTime, LocalDate, LocalTime>.() -> Unit = DateTimeFormatScope.defaultConfig()
        ): DateTimeFormat = DateTimeFormat(block)
    }
}

abstract class BaseDateTimeFormat<T : Any, TDate : Any, TTime : Any> internal constructor(
    internal val block: DateTimeFormatScope<T, TDate, TTime>.() -> Unit,
)