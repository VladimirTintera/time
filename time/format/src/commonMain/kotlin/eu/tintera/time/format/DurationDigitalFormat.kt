package eu.tintera.time.format

interface DurationDigitalFormat {
    val day: FormatStyle?
    val hour: HourFormat.Digital24h?
    val minute: MinuteFormat?
    val second: SecondFormat?
    val fractionalSecond: FractionalSecondFormat?
    val separator: String
}

@FormatDslMarker
class DurationDigitalFormatBuilder internal constructor() : DurationDigitalFormat {
    override var day: FormatStyle? = null
    override var hour: HourFormat.Digital24h? = null
    override var minute: MinuteFormat? = null
    override var second: SecondFormat? = null
    override var fractionalSecond: FractionalSecondFormat? = null
    override var separator: String = " "

    fun stopwatch() {
        hour = HourFormat.Digital24h.Padded
        minute = MinuteFormat.Padded
        second = SecondFormat.Padded
    }

    fun build(): DurationDigitalFormat = this
}

fun DurationDigitalFormat(
    block: DurationDigitalFormatBuilder.() -> Unit
) = DurationDigitalFormatBuilder().apply(block).build()