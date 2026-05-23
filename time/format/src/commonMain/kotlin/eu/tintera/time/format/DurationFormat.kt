package eu.tintera.time.format


enum class TimeUnitStyle {
    Auto,
    Required
}

interface DurationFormat {
    val style: DurationFormatStyle

    val days: TimeUnitStyle?
    val hours: TimeUnitStyle?
    val minutes: TimeUnitStyle?
    val seconds: TimeUnitStyle?
    val fractionalSeconds: TimeUnitStyle?
}

internal data class DurationFormatImpl(
    override val style: DurationFormatStyle,
    override val days: TimeUnitStyle?,
    override val hours: TimeUnitStyle?,
    override val minutes: TimeUnitStyle?,
    override val seconds: TimeUnitStyle?,
    override val fractionalSeconds: TimeUnitStyle?
) : DurationFormat

@FormatDslMarker
class DurationFormatBuilder {
    var style: DurationFormatStyle? = null

    var days: TimeUnitStyle? = null
    var hours: TimeUnitStyle? = null
    var minutes: TimeUnitStyle? = null
    var seconds: TimeUnitStyle? = null
    var fractionalSeconds: TimeUnitStyle? = null

    fun full() {
        style = DurationFormatStyle.FULL
        days = TimeUnitStyle.Auto
        hours = TimeUnitStyle.Auto
        minutes = TimeUnitStyle.Auto
        seconds = null
        fractionalSeconds = null
    }

    fun short() {
        style = DurationFormatStyle.SHORT
        days = TimeUnitStyle.Auto
        hours = TimeUnitStyle.Auto
        minutes = TimeUnitStyle.Auto
        seconds = null
        fractionalSeconds = null
    }

    fun build(): DurationFormat = DurationFormatImpl(
        style = style ?: DurationFormatStyle.FULL,
        days = days,
        hours = hours,
        minutes = minutes,
        seconds = seconds,
        fractionalSeconds = fractionalSeconds
    )
}

fun durationFormat(
    block: DurationFormatBuilder.() -> Unit
) = DurationFormatBuilder().apply(block).build()