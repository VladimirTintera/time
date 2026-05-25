package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import js.intl.*
import kotlin.js.toJsString

internal actual fun nativeRelativeTimeFormat(
    unit: MeasureUnit?,
    value: Int?,
    style: FormatStyle,
    locale: AppLocale
): String = RelativeTimeFormat(
    locales = locale.toJsString(),
    options = jsObject {
        numeric = RelativeTimeFormatNumeric.auto
        this.style = when (style) {
            FormatStyle.Full -> RelativeTimeFormatStyle.long
            FormatStyle.Short -> RelativeTimeFormatStyle.short
            FormatStyle.Narrow -> RelativeTimeFormatStyle.narrow
        }
    }
).format(
    value = value?.toDouble() ?: 0.0,
    unit = when (unit) {
        MeasureUnit.YEARS -> RelativeTimeFormatUnit.years
        MeasureUnit.MONTHS -> RelativeTimeFormatUnit.months
        MeasureUnit.DAYS -> RelativeTimeFormatUnit.days
        MeasureUnit.HOURS -> RelativeTimeFormatUnit.hour
        MeasureUnit.MINUTES -> RelativeTimeFormatUnit.minute
        MeasureUnit.SECOND -> RelativeTimeFormatUnit.seconds
        null -> RelativeTimeFormatUnit.seconds
    }
)