package eu.tintera.time.format

import android.icu.text.MeasureFormat
import eu.tintera.locale.AppLocale

internal actual fun nativeDurationFormat(
    measurables: List<Measurable>,
    format: DurationFormat,
    locale: AppLocale
): String {

    val androidWidth = when (format.style) {
        FormatStyle.Full -> MeasureFormat.FormatWidth.WIDE
        FormatStyle.Short -> MeasureFormat.FormatWidth.SHORT
        FormatStyle.Narrow -> MeasureFormat.FormatWidth.NARROW
    }

    val formatter = MeasureFormat.getInstance(locale, androidWidth)
    return formatter.formatMeasures(*measurables.map {
        it.toMeasure()
    }.toTypedArray())
}

