package eu.tintera.time.format

import kotlinx.datetime.LocalDateTime

/**
 * Creates a [DateTimeFormat] using a DSL.
 *
 * This function provides a convenient way to construct a [DateTimeFormat] instance
 * by applying a configuration block to a [DateTimeFormatBuilder].
 *
 * @param base An optional base [DateTimeFormat] to build upon.
 * @param block The configuration block for the [DateTimeFormatBuilder].
 * @return The newly created [DateTimeFormat].
 */
fun dateTimeFormat(
    base: DateTimeFormat? = null,
    block: DateTimeFormatBuilder.() -> Unit = {}
): DateTimeFormat {
    val builder = DateTimeFormatBuilder()
    base?.also { builder.from(it) }
    return builder.apply(block).build()
}


/**
 * Platform-specific implementation for formatting a [LocalDateTime].
 *
 * @param date The [LocalDateTime] to format.
 * @param locale An optional [AppLocale] to use for formatting. If null, the system default locale is used.
 * @param format The [DateTimeFormat] configuration to apply.
 * @return The formatted date-time string.
 */
internal expect fun formatDateTime(
    date: LocalDateTime,
    locale: AppLocale?,
    format: DateTimeFormat
): String
