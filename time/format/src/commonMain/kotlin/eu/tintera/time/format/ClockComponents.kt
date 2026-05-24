package eu.tintera.time.format

interface ClockComponents {
    val hours: UnitVisibility?
    val minutes: UnitVisibility?
    val seconds: UnitVisibility?
}

internal data class ClockComponentsImpl(
    override val hours: UnitVisibility? = null,
    override val minutes: UnitVisibility? = null,
    override val seconds: UnitVisibility? = null
) : ClockComponents

@FormatDslMarker
open class ClockComponentsBuilder {
    var hours: UnitVisibility? = null
    var minutes: UnitVisibility? = null
    var seconds: UnitVisibility? = null

    fun from(clock: ClockComponents) {
        hours = clock.hours
        minutes = clock.minutes
        seconds = clock.seconds
    }

    open fun build(): ClockComponents = ClockComponentsImpl(
        hours = hours,
        minutes = minutes,
        seconds = seconds
    )
}

fun ClockComponents(
    block: ClockComponentsBuilder.() -> Unit
): ClockComponents = ClockComponentsBuilder().apply(block).build()