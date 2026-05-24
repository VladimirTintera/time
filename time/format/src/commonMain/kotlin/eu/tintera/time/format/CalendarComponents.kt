package eu.tintera.time.format

interface CalendarComponents {
    val years: UnitVisibility?
    val months: UnitVisibility?
    val days: UnitVisibility?
}

internal data class CalendarComponentsImpl(
    override val years: UnitVisibility? = null,
    override val months: UnitVisibility? = null,
    override val days: UnitVisibility? = null,
) : CalendarComponents

@FormatDslMarker
open class CalendarComponentsBuilder {

    var years: UnitVisibility? = null
    var months: UnitVisibility? = null
    var days: UnitVisibility? = null

    fun from(components: CalendarComponents) {
        years = components.years
        months = components.months
        days = components.days
    }

    open fun build(): CalendarComponents = CalendarComponentsImpl(
        years = years,
        months = months,
        days = days
    )
}

fun CalendarComponents(
    block: CalendarComponentsBuilder.() -> Unit
): CalendarComponents = CalendarComponentsBuilder().apply(block).build()