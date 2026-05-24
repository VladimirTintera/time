package eu.tintera.time.format

interface CalendarComponents {
    val year: UnitVisibility?
    val month: UnitVisibility?
    val day: UnitVisibility?
}

internal data class CalendarComponentsImpl(
    override val year: UnitVisibility? = null,
    override val month: UnitVisibility? = null,
    override val day: UnitVisibility? = null,
) : CalendarComponents

@FormatDslMarker
open class CalendarComponentsBuilder {

    var style: FormatStyle? = null
    var year: UnitVisibility? = null
    var month: UnitVisibility? = null
    var day: UnitVisibility? = null

    open fun build(): CalendarComponents = CalendarComponentsImpl(
        year = year,
        month = month,
        day = day
    )
}

fun CalendarComponents(
    block: CalendarComponentsBuilder.() -> Unit
): CalendarComponents = CalendarComponentsBuilder().apply(block).build()