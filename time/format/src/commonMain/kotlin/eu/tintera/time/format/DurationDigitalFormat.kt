package eu.tintera.time.format

interface DurationDigitalFormat {
    val day: FormatStyle?
    val hour: HourFormat.Digital24h?
    val minute: MinuteFormat?
    val second: SecondFormat?
    val fractionalSecond: FractionalSecondFormat?
    val separator: String
}

internal class DurationDigitalFormatImpl(
    override val day: FormatStyle?,
    override val hour: HourFormat.Digital24h?,
    override val minute: MinuteFormat?,
    override val second: SecondFormat?,
    override val fractionalSecond: FractionalSecondFormat?,
    override val separator: String = " "
) : DurationDigitalFormat

@FormatDslMarker
class DurationDigitalFormatBuilder {
    var day: FormatStyle? = null
    var hour: HourFormat.Digital24h? = null
    var minute: MinuteFormat? = null
    var second: SecondFormat? = null
    var fractionalSecond: FractionalSecondFormat? = null
    var separator: String = " "

    fun stopwatch() {
        hour = HourFormat.Digital24h.Padded
        minute = MinuteFormat.Padded
        second = SecondFormat.Padded
    }

    fun build(): DurationDigitalFormat = DurationDigitalFormatImpl(
        day = day,
        hour = hour,
        minute = minute,
        second = second,
        fractionalSecond = fractionalSecond
    )
}