package eu.tintera.time.format

interface DatePeriodFormat : CalendarComponents {
    val style: FormatStyle
}

internal data class DatePeriodFormatImpl(
    override val style: FormatStyle,
    private val calendar: CalendarComponents
) : DatePeriodFormat, CalendarComponents by calendar

@FormatDslMarker
class DatePeriodFormatBuilder : CalendarComponentsBuilder() {
    private var width: FormatStyle = FormatStyle.Full

    override fun build(): DatePeriodFormat = DatePeriodFormatImpl(
        style = width,
        calendar = super.build()
    )
}

fun DatePeriodFormat(
    block: DatePeriodFormatBuilder.() -> Unit
): DatePeriodFormat = DatePeriodFormatBuilder().apply(block).build()