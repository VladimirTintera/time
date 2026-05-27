package eu.tintera.time.format.context

import eu.tintera.locale.AppLocale
import eu.tintera.time.format.*
import kotlin.time.Duration

/**
 * Formats this [Duration] into a localized text representation,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun Duration.format(
    format: DurationFormat
): String = format(format, locale)

/**
 * Formats this [Duration] into a localized text representation using a DSL-configured format,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun Duration.format(
    block: DurationFormatBuilder.() -> Unit
): String = format(locale, block)

/**
 * Formats this [Duration] into a digital clock-style string representation,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun Duration.formatDigital(
    format: DurationDigitalFormat
): String = formatDigital(format, locale)

/**
 * Formats this [Duration] into a digital clock-style string representation using a DSL-configured format,
 * resolved using the [AppLocale] from the context.
 */
context(locale: AppLocale)
fun Duration.formatDigital(
    block: DurationDigitalFormatBuilder.() -> Unit
): String = formatDigital(locale, block)
