package eu.tintera.time.format

interface DatePeriodFormat : CalendarComponents {
    val style: FormatStyle
    val maxUnitsCount: Int?
}

internal data class DatePeriodFormatImpl(
    override val style: FormatStyle,
    private val calendar: CalendarComponents,
    override val maxUnitsCount: Int?
) : DatePeriodFormat, CalendarComponents by calendar

@FormatDslMarker
class DatePeriodFormatBuilder : CalendarComponentsBuilder() {
    private var style: FormatStyle = FormatStyle.Full
    var maxUnitsCount: Int? = null

    override fun build(): DatePeriodFormat = DatePeriodFormatImpl(
        style = style,
        calendar = super.build(),
        maxUnitsCount = maxUnitsCount
    )
}

fun DatePeriodFormat(
    block: DatePeriodFormatBuilder.() -> Unit
): DatePeriodFormat = DatePeriodFormatBuilder().apply(block).build()