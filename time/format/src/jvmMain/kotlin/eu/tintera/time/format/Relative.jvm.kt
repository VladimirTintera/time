package eu.tintera.time.format

import com.ibm.icu.text.DisplayContext
import com.ibm.icu.text.RelativeDateTimeFormatter
import com.ibm.icu.util.ULocale
import eu.tintera.locale.AppLocale
import kotlin.math.absoluteValue

internal actual fun nativeRelativeTimeFormat(
    unit: MeasureUnit?,
    value: Int?,
    style: FormatStyle,
    locale: AppLocale
): String {
    val icuStyle = when (style) {
        FormatStyle.Full -> RelativeDateTimeFormatter.Style.LONG
        FormatStyle.Short -> RelativeDateTimeFormatter.Style.SHORT
        FormatStyle.Narrow -> RelativeDateTimeFormatter.Style.NARROW
    }

    val formatter = RelativeDateTimeFormatter.getInstance(
        ULocale.forLocale(locale),
        null,
        icuStyle,
        DisplayContext.CAPITALIZATION_NONE
    )

    if (unit == null || value == null)
        return formatter.format(RelativeDateTimeFormatter.Direction.THIS, RelativeDateTimeFormatter.AbsoluteUnit.NOW)

    val direction =
        if (value < 0) RelativeDateTimeFormatter.Direction.LAST else RelativeDateTimeFormatter.Direction.NEXT

    return formatter.format(
        value.toDouble().absoluteValue, direction, when (unit) {
            MeasureUnit.YEARS -> RelativeDateTimeFormatter.RelativeUnit.YEARS
            MeasureUnit.MONTHS -> RelativeDateTimeFormatter.RelativeUnit.MONTHS
            MeasureUnit.DAYS -> RelativeDateTimeFormatter.RelativeUnit.DAYS
            MeasureUnit.HOURS -> RelativeDateTimeFormatter.RelativeUnit.HOURS
            MeasureUnit.MINUTES -> RelativeDateTimeFormatter.RelativeUnit.MINUTES
            MeasureUnit.SECOND -> RelativeDateTimeFormatter.RelativeUnit.SECONDS
        }
    )
}