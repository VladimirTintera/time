package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.time.core.TimeDslMarker
import kotlinx.datetime.LocalDateTime

class DateTimeFormat(
    internal val block: DateTimeFormatScope.() -> Unit,
) {
    companion object {
        operator fun invoke(
            block: DateTimeFormatScope.() -> Unit = DateTimeFormatScope.defaultConfig
        ): DateTimeFormat = DateTimeFormat(block)
    }
}


@TimeDslMarker
class DateTimeFormatScope internal constructor(
    override val value: LocalDateTime,
    override val locale: AppLocale
) : FormatScope<LocalDateTime> {

    internal var dateFormatScope: DateFormatScope = DateFormatScope(value.date, locale)
    internal var timeFormatScope: TimeFormatScope = TimeFormatScope(value.time, locale)

    fun DateTimeFormatScope.date(block: DateFormatScope.() -> Unit = DateFormatScope.defaultConfig) {
        dateFormatScope.block()
    }

    fun DateTimeFormatScope.time(block: TimeFormatScope.() -> Unit = TimeFormatScope.defaultConfig) {
        timeFormatScope.block()
    }

    fun DateTimeFormatScope.from(
        dateTimeFormat: DateTimeFormat
    ) {
        dateTimeFormat.block(this)
    }

    internal fun cldrSkeleton(): String = buildString {
        dateFormatScope.cldrSkeleton().takeIf { it.isNotEmpty() }?.also { append(it) }
        timeFormatScope.cldrSkeleton().takeIf { it.isNotEmpty() }?.also { append(it) }
    }

    companion object {
        val defaultConfig: DateTimeFormatScope.() -> Unit = {
            date()
            time()
        }
    }
}