package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import js.intl.DurationFormat
import js.intl.DurationFormatStyle
import js.intl.DurationFormatUnit
import js.intl.days
import js.intl.hours
import js.intl.long
import js.intl.milliseconds
import js.intl.minutes
import js.intl.months
import js.intl.narrow
import js.intl.seconds
import js.intl.short
import js.intl.years
import js.numbers.JsNumbers.toJsInt
import js.objects.buildReadonlyRecord
import kotlin.js.toJsString

internal actual fun platformPeriodFormat(
    style: FormatStyle,
    items: List<Pair<MeasureUnit, Int>>,
    locale: AppLocale
): String {
    val formatter = DurationFormat(
        locales = locale.toJsString(),
        options = jsObject {
            this.style = when (style) {
                FormatStyle.Full -> DurationFormatStyle.long
                FormatStyle.Short -> DurationFormatStyle.short
                FormatStyle.Narrow -> DurationFormatStyle.narrow
            }
        }
    )

    val record = buildReadonlyRecord {
        items.forEach { (unit, value) ->
            set(
                key = when(unit) {
                    MeasureUnit.YEARS -> DurationFormatUnit.years
                    MeasureUnit.MONTHS -> DurationFormatUnit.months
                    MeasureUnit.DAYS -> DurationFormatUnit.days
                    MeasureUnit.HOURS -> DurationFormatUnit.hours
                    MeasureUnit.MINUTES -> DurationFormatUnit.minutes
                    MeasureUnit.SECOND -> DurationFormatUnit.seconds
                },
                value = value.toJsInt()
            )
        }
    }

    return formatter.format(record)
}