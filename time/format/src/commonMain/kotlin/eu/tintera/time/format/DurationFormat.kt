package eu.tintera.time.format


interface DurationFormat : ClockComponents {
    val style: FormatStyle
    val days: UnitVisibility?
    val fractionalSeconds: UnitVisibility?
}

internal data class DurationFormatImpl(
    override val style: FormatStyle,
    private val clock: ClockComponents,
    override val days: UnitVisibility?,
    override val fractionalSeconds: UnitVisibility?
) : DurationFormat, ClockComponents by clock

@FormatDslMarker
class DurationFormatBuilder : ClockComponentsBuilder() {

    var width: FormatStyle = FormatStyle.Full
    var days: UnitVisibility? = null
    var fractionalSeconds: UnitVisibility? = null

    fun full() {
        width = FormatStyle.Full
        days = UnitVisibility.Auto
        hours = UnitVisibility.Auto
        minutes = UnitVisibility.Auto
        seconds = null
        fractionalSeconds = null
    }

    fun short() {
        width = FormatStyle.Short
        days = UnitVisibility.Auto
        hours = UnitVisibility.Auto
        minutes = UnitVisibility.Auto
        seconds = null
        fractionalSeconds = null
    }

    override fun build(): DurationFormat = DurationFormatImpl(
        style = width,
        clock = super.build(),
        days = days,
        fractionalSeconds = fractionalSeconds
    )
}

fun DurationFormat(
    block: DurationFormatBuilder.() -> Unit
) = DurationFormatBuilder().apply(block).build()