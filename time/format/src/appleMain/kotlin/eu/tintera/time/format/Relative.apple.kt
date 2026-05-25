package eu.tintera.time.format


import eu.tintera.locale.AppLocale
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UnsafeNumber
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
internal actual fun nativeRelativeTimeFormat(
    unit: MeasureUnit?,
    value: Int?,
    style: FormatStyle,
    locale: AppLocale
): String {

    val components = NSDateComponents()

    if (unit != null && value != null) {
        when (unit) {
            MeasureUnit.YEARS -> components.year = value.toLong()
            MeasureUnit.MONTHS -> components.month = value.toLong()
            MeasureUnit.DAYS -> components.day = value.toLong()
            MeasureUnit.HOURS -> components.hour = value.toLong()
            MeasureUnit.MINUTES -> components.minute = value.toLong()
            MeasureUnit.SECOND -> components.second = value.toLong()
        }
    }

    val formatter = NSRelativeDateTimeFormatter().apply {
        this.locale = locale
        unitsStyle = when (style) {
            FormatStyle.Full -> NSRelativeDateTimeFormatterUnitsStyleFull
            FormatStyle.Short -> NSRelativeDateTimeFormatterUnitsStyleShort
            FormatStyle.Narrow -> NSRelativeDateTimeFormatterUnitsStyleAbbreviated
        }

        dateTimeStyle = NSRelativeDateTimeFormatterStyleNamed
    }

    return formatter.localizedStringFromDateComponents(dateComponents = components)
}