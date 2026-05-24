package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.locale.getCurrentLocale
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimePeriod
import kotlin.math.max

fun DatePeriod.format(
    format: DatePeriodFormat,
    locale: AppLocale = getCurrentLocale()
): String = platformPeriodFormat(
    period = DateTimePeriod(
        years = this.years,
        months = this.months,
        days = this.days,
        hours = 0,
        minutes = 0,
        seconds = 0,
        nanoseconds = 0
    ),
    calendar = format,
    clock = null,
    style = format.style,
    locale = locale,
    maxUnitsCount = format.maxUnitsCount
)

fun DatePeriod.formatCalendar(
    locale: AppLocale = getCurrentLocale(),
    block: DatePeriodFormatBuilder.() -> Unit
) = format(
    locale = locale,
    format = DatePeriodFormat(block)
)