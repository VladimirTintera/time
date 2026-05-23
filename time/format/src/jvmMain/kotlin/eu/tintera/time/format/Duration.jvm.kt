package eu.tintera.time.format

import com.ibm.icu.text.MeasureFormat
import com.ibm.icu.util.Measure
import com.ibm.icu.util.MeasureUnit
import eu.tintera.locale.AppLocale
import kotlin.time.Duration

internal actual fun platformDurationFormat(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale
): String {

    val measures = mutableListOf<Measure>()

    duration.toComponents { days, hours, minutes, seconds, millis ->
        if (format.includeDays && days > 0) measures.add(Measure(days, MeasureUnit.DAY))
        if (format.includeHours && hours > 0) measures.add(Measure(hours, MeasureUnit.HOUR))
        if (format.includeMinutes && minutes > 0) measures.add(Measure(minutes, MeasureUnit.MINUTE))
        if (format.includeSeconds && seconds > 0) measures.add(Measure(seconds, MeasureUnit.SECOND))
        if (format.includeMilliseconds && millis > 0) measures.add(Measure(millis, MeasureUnit.MILLISECOND))
    }

    val androidWidth = when (format.style) {
        DurationFormatStyle.FULL -> MeasureFormat.FormatWidth.WIDE
        DurationFormatStyle.SHORT -> MeasureFormat.FormatWidth.SHORT
        DurationFormatStyle.NARROW -> MeasureFormat.FormatWidth.NARROW
    }

    val formatter = MeasureFormat.getInstance(locale, androidWidth)
    return formatter.formatMeasures(*measures.toTypedArray())
}