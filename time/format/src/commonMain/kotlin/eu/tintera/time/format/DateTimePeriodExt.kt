package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.locale.getCurrentLocale
import kotlinx.datetime.DateTimePeriod

fun DateTimePeriod.format(
    format: DateTimePeriodFormat,
    locale: AppLocale = getCurrentLocale()
) = platformPeriodFormat(
    period = this,
    clock = format,
    calendar = format,
    locale = locale,
    style = format.style,
    maxUnitsCount = format.maxUnitsCount
)

fun DateTimePeriod.format(
    locale: AppLocale = getCurrentLocale(),
    block: DateTimePeriodFormatBuilder.() -> Unit
) = format(
    format = DateTimePeriodFormat(block),
    locale = locale,
)