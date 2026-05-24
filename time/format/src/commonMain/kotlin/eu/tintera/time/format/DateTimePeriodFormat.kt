package eu.tintera.time.format

interface DateTimePeriodFormat : CalendarComponents, ClockComponents {
    val style: FormatStyle
}

internal data class DateTimePeriodFormatImpl(
    private val calendarComponents: CalendarComponents,
    private val clockComponents: ClockComponents,
    override val style: FormatStyle,
) : DateTimePeriodFormat, CalendarComponents by calendarComponents, ClockComponents by clockComponents

@FormatDslMarker
class DateTimePeriodFormatBuilder {

    var width: FormatStyle = FormatStyle.Full
    private var calendar: CalendarComponents? = null
    private var clock: ClockComponents? = null

    fun calendar(block: CalendarComponentsBuilder.() -> Unit) {
        calendar = CalendarComponents(block)
    }

    fun clock(block: ClockComponentsBuilder.() -> Unit) {
        clock = ClockComponents(block)
    }

    fun build(): DateTimePeriodFormat = DateTimePeriodFormatImpl(
        calendarComponents = calendar ?: CalendarComponents {},
        clockComponents = clock ?: ClockComponents {},
        style = width
    )
}

fun DateTimePeriodFormat(
    block: DateTimePeriodFormatBuilder.() -> Unit
): DateTimePeriodFormat = DateTimePeriodFormatBuilder().apply(block).build()