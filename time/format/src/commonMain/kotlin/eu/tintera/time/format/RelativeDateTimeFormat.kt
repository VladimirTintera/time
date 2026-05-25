package eu.tintera.time.format

interface RelativeDateTimeFormat {
    val style: FormatStyle

    val years: UnitThreshold?
    val months: UnitThreshold?
    val days: UnitThreshold?
    val hours: UnitThreshold?
    val minutes: UnitThreshold?
    val seconds: UnitThreshold?
}

interface UnitThreshold {
    val min: Int
}

fun UnitThreshold(min: Int): UnitThreshold = UnitThresholdImpl(min = min)

internal data class UnitThresholdImpl(
    override val min: Int = 1
) : UnitThreshold

@FormatDslMarker
class RealRelativeDateTimeFormatBuilder internal constructor() : RelativeDateTimeFormat {
    override var style: FormatStyle = FormatStyle.Full
    override var years: UnitThreshold? = UnitThreshold(1)
    override var months: UnitThreshold? = UnitThreshold(1)
    override var days: UnitThreshold? = UnitThreshold(1)
    override var hours: UnitThreshold? = UnitThreshold(1)
    override var minutes: UnitThreshold? = UnitThreshold(1)
    override var seconds: UnitThreshold? = null

    fun years(min: Int? = 1) {
        years = min?.let { UnitThresholdImpl(min) }
    }

    fun months(min: Int? = 1) {
        months = min?.let { UnitThresholdImpl(min) }
    }

    fun days(min: Int? = 1) {
        days = min?.let { UnitThresholdImpl(min) }
    }

    fun hours(min: Int? = 1) {
        hours = min?.let { UnitThresholdImpl(min) }
    }

    fun minutes(min: Int? = 1) {
        minutes = min?.let { UnitThresholdImpl(min) }
    }

    fun seconds(min: Int? = 1) {
        seconds = min?.let { UnitThresholdImpl(min) }
    }

    fun build(): RelativeDateTimeFormat = this
}

fun RelativeDateTimeFormat(
    block: RealRelativeDateTimeFormatBuilder.() -> Unit
) = RealRelativeDateTimeFormatBuilder().apply(block).build()