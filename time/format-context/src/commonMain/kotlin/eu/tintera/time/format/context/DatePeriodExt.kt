package eu.tintera.time.format.context

import eu.tintera.locale.AppLocale
import eu.tintera.time.format.DatePeriodFormat
import eu.tintera.time.format.DatePeriodFormatBuilder
import eu.tintera.time.format.format
import eu.tintera.time.format.formatCalendar
import kotlinx.datetime.DatePeriod

/**
 * Formats this [DatePeriod] into a localized string representation,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun DatePeriod.format(
    format: DatePeriodFormat
): String = format(format, locale)

/**
 * Formats this [DatePeriod] into a localized string using a DSL-configured format,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun DatePeriod.formatCalendar(
    block: DatePeriodFormatBuilder.() -> Unit
): String = formatCalendar(locale, block)
