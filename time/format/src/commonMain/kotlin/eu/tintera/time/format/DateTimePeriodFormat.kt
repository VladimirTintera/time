package eu.tintera.time.format


class DateTimePeriodFormat(
    internal val block: DateTimePeriodFormatScope.() -> Unit = DateTimePeriodFormatScope.defaultConfig
) {
   companion object {
       operator fun invoke(
           block: DateTimePeriodFormatScope.() -> Unit = DateTimePeriodFormatScope.defaultConfig
       ) = DateTimePeriodFormat(block)
   }
}