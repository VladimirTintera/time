package eu.tintera.time.format


class DatePeriodFormat(
    internal val block: DatePeriodFormatScope.() -> Unit = DatePeriodFormatScope.defaultConfig
) {
    companion object {
        operator fun invoke(
            block: DatePeriodFormatScope.() -> Unit = DatePeriodFormatScope.defaultConfig
        ): DatePeriodFormat = DatePeriodFormat(block)
    }
}
