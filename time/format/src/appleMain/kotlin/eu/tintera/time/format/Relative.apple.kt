package eu.tintera.time.format


import eu.tintera.locale.AppLocale
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UnsafeNumber
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
internal actual fun platformRelativeTimeFormat(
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

        // 1. Nastavení délky slov (Full, Short, Narrow)
        unitsStyle = when (style) {
            FormatStyle.Full -> NSRelativeDateTimeFormatterUnitsStyleFull
            FormatStyle.Short -> NSRelativeDateTimeFormatterUnitsStyleShort
            FormatStyle.Narrow -> NSRelativeDateTimeFormatterUnitsStyleAbbreviated // iOS používá název Abbreviated
        }

        // 2. Nastavení magických slov jako "včera" / "dnes"
        // Většinou chceme 'Named', aby to psalo "yesterday" místo "1 day ago".
        // Pokud bys chtěl striktně jen čísla, dal bys NSRelativeDateTimeFormatterStyleNumeric.
        dateTimeStyle = NSRelativeDateTimeFormatterStyleNamed
    }

    return formatter.localizedStringFromDateComponents(dateComponents = components)
}