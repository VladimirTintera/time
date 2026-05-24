package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlinx.cinterop.UnsafeNumber
import platform.Foundation.*

@OptIn(UnsafeNumber::class)
internal actual fun platformPeriodFormat(
    style: FormatStyle,
    items: List<Pair<MeasureUnit, Int>>,
    locale: AppLocale
): String {
    val components = NSDateComponents()
    var allowedUnitsMask = 0u

    items.forEach { (unit, value) ->
        when (unit) {
            MeasureUnit.YEARS -> {
                allowedUnitsMask = allowedUnitsMask or NSCalendarUnitYear.toUInt()
                components.year = value.toLong()
            }

            MeasureUnit.MONTHS -> {
                allowedUnitsMask = allowedUnitsMask or NSCalendarUnitMonth.toUInt()
                components.month = value.toLong()
            }

            MeasureUnit.DAYS -> {
                allowedUnitsMask = allowedUnitsMask or NSCalendarUnitDay.toUInt()
                components.day = value.toLong()
            }

            MeasureUnit.HOURS -> {
                allowedUnitsMask = allowedUnitsMask or NSCalendarUnitHour.toUInt()
                components.hour = value.toLong()
            }

            MeasureUnit.MINUTES -> {
                allowedUnitsMask = allowedUnitsMask or NSCalendarUnitMinute.toUInt()
                components.minute = value.toLong()
            }

            MeasureUnit.SECOND -> {
                allowedUnitsMask = allowedUnitsMask or NSCalendarUnitSecond.toUInt()
                components.second = value.toLong()
            }
        }
    }

    val formatter = NSDateComponentsFormatter().apply {
        unitsStyle = when (style) {
            FormatStyle.Full -> NSDateComponentsFormatterUnitsStyleFull
            FormatStyle.Short -> NSDateComponentsFormatterUnitsStyleShort
            FormatStyle.Narrow -> NSDateComponentsFormatterUnitsStyleAbbreviated // "h" "m" "s"
        }
        allowedUnits = allowedUnitsMask.toULong()

        calendar = (NSCalendar.currentCalendar.copy() as NSCalendar).apply {
            this.locale = locale
        }
        zeroFormattingBehavior = NSDateComponentsFormatterZeroFormattingBehaviorNone
    }

    return formatter.stringFromDateComponents(components) ?: ""
}