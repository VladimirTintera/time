package eu.tintera.time.format

interface DatePeriodFormat {
    val style: PeriodFormatStyle?
}

internal data class DatePeriodFormatImpl(
    override val style: PeriodFormatStyle?
) : DatePeriodFormat

class DatePeriodFormatBuilder {
    var style: PeriodFormatStyle? = null

    fun build(): DatePeriodFormat = DatePeriodFormatImpl(
        style = style
    )
}

fun periodFormat(
    block: DatePeriodFormatBuilder.() -> Unit
): DatePeriodFormat = DatePeriodFormatBuilder().apply(block).build()