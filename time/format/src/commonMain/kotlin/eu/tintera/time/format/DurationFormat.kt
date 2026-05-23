package eu.tintera.time.format

interface DurationFormat {
    val style: DurationFormatStyle

    val includeDays: Boolean
    val includeHours: Boolean
    val includeMinutes: Boolean
    val includeSeconds: Boolean
    val includeMilliseconds: Boolean
}

internal data class DurationFormatImpl(
    override val style: DurationFormatStyle,
    override val includeDays: Boolean,
    override val includeHours: Boolean,
    override val includeMinutes: Boolean,
    override val includeSeconds: Boolean,
    override val includeMilliseconds: Boolean
) : DurationFormat

@FormatDslMarker
class DurationFormatBuilder {
    var style: DurationFormatStyle? = null

    var includeDays: Boolean = false
    var includeHours: Boolean = false
    var includeMinutes: Boolean = false
    var includeSeconds: Boolean = false
    var includeMilliseconds: Boolean = false

    fun full() {
        style = DurationFormatStyle.FULL
        includeDays = true
        includeHours = true
        includeMinutes = true
        includeSeconds = false
        includeMilliseconds = false
    }

    fun short() {
        style = DurationFormatStyle.SHORT
        includeDays = true
        includeHours = true
        includeMinutes = true
        includeSeconds = false
        includeMilliseconds = false
    }

    fun build(): DurationFormat = DurationFormatImpl(
        style = style ?: DurationFormatStyle.FULL,
        includeDays = includeDays,
        includeHours = includeHours,
        includeMinutes = includeMinutes,
        includeSeconds = includeSeconds,
        includeMilliseconds = includeMilliseconds
    )
}

fun durationFormat(
    block: DurationFormatBuilder.() -> Unit
) = DurationFormatBuilder().apply(block).build()