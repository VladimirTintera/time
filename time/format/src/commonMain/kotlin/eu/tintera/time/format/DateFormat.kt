package eu.tintera.time.format

import kotlinx.datetime.LocalDate


class DateFormat internal constructor(
    block: DateFormatScope<LocalDate>.() -> Unit
) : BaseDateFormat<LocalDate>(block) {
    companion object {
        operator fun invoke(
            block: DateFormatScope<LocalDate>.() -> Unit = DateFormatScope.defaultConfig()
        ): BaseDateFormat<LocalDate> = DateFormat(block)
    }
}

abstract class BaseDateFormat<T : Any> internal constructor(
    internal val block: DateFormatScope<T>.() -> Unit
)
