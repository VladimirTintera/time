package eu.tintera.time.format

interface DateTimePeriodFormat : CalendarComponents, ClockComponents {
    val style: FormatStyle
    val maxUnitsCount: Int?
}

internal data class DateTimePeriodFormatImpl(
    private val calendarComponents: CalendarComponents,
    private val clockComponents: ClockComponents,
    override val style: FormatStyle,
    override val maxUnitsCount: Int?,
) : DateTimePeriodFormat, CalendarComponents by calendarComponents, ClockComponents by clockComponents

@FormatDslMarker
class DateTimePeriodFormatBuilder {

    var width: FormatStyle = FormatStyle.Full
    var maxUnitsCount: Int? = null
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
        style = width,
        maxUnitsCount = maxUnitsCount,
    )
}

fun DateTimePeriodFormat(
    block: DateTimePeriodFormatBuilder.() -> Unit
): DateTimePeriodFormat = DateTimePeriodFormatBuilder().apply(block).build()