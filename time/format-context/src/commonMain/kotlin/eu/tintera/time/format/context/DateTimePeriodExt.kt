package eu.tintera.time.format.context

import eu.tintera.locale.AppLocale
import eu.tintera.time.format.DateTimePeriodFormat
import eu.tintera.time.format.DateTimePeriodFormatBuilder
import eu.tintera.time.format.format
import kotlinx.datetime.DateTimePeriod

/**
 * Formats this [DateTimePeriod] into a localized string representation,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun DateTimePeriod.format(
    format: DateTimePeriodFormat
): String = format(format, locale)

/**
 * Formats this [DateTimePeriod] into a localized string using a DSL-configured format,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun DateTimePeriod.format(
    block: DateTimePeriodFormatBuilder.() -> Unit
): String = format(locale, block)
