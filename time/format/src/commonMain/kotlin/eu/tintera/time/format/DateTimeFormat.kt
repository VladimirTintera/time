package eu.tintera.time.format


interface DateTimeFormat : DateFormat, TimeFormat

internal fun DateTimeFormat.isDateTimeFormatEmpty() = isDateFormatEmpty() && isTimeFormatEmpty()

/**
 * Implementation of [DateTimeFormat].
 */
internal data class DateTimeFormatImpl(
    val dateFormat: DateFormat,
    val timeFormat: TimeFormat
) : DateTimeFormat, DateFormat by dateFormat, TimeFormat by timeFormat

/**
 * Converts the format to a CLDR skeleton string.
 */
internal fun DateTimeFormat.toDateTimeCldrSkeleton(): String = buildString {
    toDateCldrSkeleton().takeIf { it.isNotEmpty() }?.also { append(it) }
    toTimeCldrSkeleton().takeIf { it.isNotEmpty() }?.also { append(it) }
}

/**
 * Builder for creating [DateTimeFormat] instances using a DSL.
 *
 * This builder provides a structured way to construct a [DateTimeFormat] by
 * independently configuring its date and time components.
 */
@FormatDslMarker
class DateTimeFormatBuilder {
    internal var dateFormat: DateFormat? = null
    internal var timeFormat: TimeFormat? = null

    /**
     * Configures the date portion of the format using a DSL.
     *
     * @param block The configuration block for the [DateFormatBuilder].
     */
    fun date(block: DateFormatBuilder.() -> Unit) {
        dateFormat = DateFormatBuilder().apply(block).build()
    }

    /**
     * Configures the time portion of the format using a DSL.
     *
     * @param block The configuration block for the [TimeFormatBuilder].
     */
    fun time(block: TimeFormatBuilder.() -> Unit) {
        timeFormat = TimeFormatBuilder().apply(block).build()
    }

    /**
     * Copies the configuration from an existing [DateTimeFormat].
     *
     * @param dateTimeFormat The format to copy from.
     */
    fun from(
        dateTimeFormat: DateTimeFormat
    ) {
        dateFormat = dateTimeFormat
        timeFormat = dateTimeFormat
    }

    /**
     * Builds and returns a [DateTimeFormat] instance.
     *
     * @return The configured [DateTimeFormat].
     * @throws IllegalArgumentException if no date or time components have been configured.
     */
    fun build(): DateTimeFormat {
        val format = DateTimeFormatImpl(
            dateFormat = dateFormat ?: DateFormatImpl(),
            timeFormat = timeFormat ?: TimeFormatImpl()
        )

        if (format.isDateTimeFormatEmpty()) {
            throw IllegalArgumentException(
                "DateTimeFormat cannot be empty. You must configure at least one date or time component " +
                        "(e.g., call dateFormat { ... } or timeFormat { ... } with valid properties)."
            )
        }

        return format
    }
}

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
): DateTimeFormat = DateTimeFormatBuilder().apply {
    base?.also { from(it) }
    block()
}.build()