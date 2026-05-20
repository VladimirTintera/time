package eu.tintera.time

import kotlinx.datetime.LocalDateTime

interface DateTimeFormat {
    val dateFormat: DateFormat?
    val timeFormat: TimeFormat?
}

internal fun DateTimeFormat.isEmpty() = (dateFormat?.isEmpty() ?: true) && (timeFormat?.isEmpty() ?: true)

internal data class DateTimeFormatImpl(
    override val dateFormat: DateFormat?,
    override val timeFormat: TimeFormat?
) : DateTimeFormat

internal fun DateTimeFormat.toCldrSkeleton(): String = buildString {
    dateFormat?.toCldrSkeleton()?.let { append(it) }
    timeFormat?.toCldrSkeleton()?.let { append(it) }
}

@DateTimeDslMarker
class DateTimeFormatBuilder {
    internal var dateFormat: DateFormat? = null
    internal var timeFormat: TimeFormat? = null

    fun dateFormat(block: DateFormatBuilder.() -> Unit) {
        dateFormat = DateFormatBuilder().apply(block).build()
    }

    fun timeFormat(block: TimeFormatBuilder.() -> Unit) {
        timeFormat = TimeFormatBuilder().apply(block).build()
    }

    fun from(
        dateTimeFormat: DateTimeFormat
    ) {
        dateFormat = dateTimeFormat.dateFormat
        timeFormat = dateTimeFormat.timeFormat
    }

    fun build(): DateTimeFormat {
        val format = DateTimeFormatImpl(
            dateFormat = dateFormat,
            timeFormat = timeFormat
        )

        if (format.isEmpty()) {
            throw IllegalArgumentException(
                "DateTimeFormat cannot be empty. You must configure at least one date or time component " +
                        "(e.g., call dateFormat { ... } or timeFormat { ... } with valid properties)."
            )
        }

        return format
    }
}

fun dateTimeFormat(
    base: DateTimeFormat? = null,
    block: DateTimeFormatBuilder.() -> Unit = {}
): DateTimeFormat {
    val builder = DateTimeFormatBuilder()
    base?.also { builder.from(it) }
    return builder.apply(block).build()
}


internal expect fun formatDateTime(
    date: LocalDateTime,
    format: DateTimeFormat
): String