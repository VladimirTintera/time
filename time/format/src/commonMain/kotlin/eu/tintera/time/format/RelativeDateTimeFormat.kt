package eu.tintera.time.format

interface RelativeDateTimeFormat {
    val style: FormatStyle

    val years: UnitThreshold?
    val months: UnitThreshold?
    val days: UnitThreshold?
    val hours: UnitThreshold?
    val minutes: UnitThreshold?
    val seconds: Boolean
}

interface UnitThreshold {
    val lowerBound: Int
}

internal data class RelativeDateTimeFormatImpl(
    override val style: FormatStyle,
    override val years: UnitThreshold?,
    override val months: UnitThreshold?,
    override val days: UnitThreshold?,
    override val hours: UnitThreshold?,
    override val minutes: UnitThreshold?,
    override val seconds: Boolean
) : RelativeDateTimeFormat

internal data class UnitThresholdImpl(
    override val lowerBound: Int = 1

) : UnitThreshold

@FormatDslMarker
class RealRelativeDateTimeFormatBuilder internal constructor() {
    var style: FormatStyle = FormatStyle.Full
    private var years: UnitThreshold? = UnitThresholdImpl()
    private var months: UnitThreshold? = UnitThresholdImpl()
    private var days: UnitThreshold? = UnitThresholdImpl()
    private var hours: UnitThreshold? = UnitThresholdImpl()
    private var minutes: UnitThreshold? = UnitThresholdImpl()
    var seconds: Boolean = false

    fun years(lowerBound: Int = 1) {
        years = UnitThresholdImpl(lowerBound)
    }
    fun months(lowerBound: Int = 1) {
        months = UnitThresholdImpl(lowerBound)
    }
    fun days(lowerBound: Int = 1) {
        days = UnitThresholdImpl(lowerBound)
    }
    fun hours(lowerBound: Int = 1) {
        hours = UnitThresholdImpl(lowerBound)
    }
    fun minutes(lowerBound: Int = 1) {
        minutes = UnitThresholdImpl(lowerBound)
    }

    fun build(): RelativeDateTimeFormat = RelativeDateTimeFormatImpl(
        style = style,
        years = years,
        months = months,
        days = days,
        hours = hours,
        minutes = minutes,
        seconds = seconds
    )
}

fun RelativeDateTimeFormat(
    block: RealRelativeDateTimeFormatBuilder.() -> Unit
) = RealRelativeDateTimeFormatBuilder().apply(block).build()