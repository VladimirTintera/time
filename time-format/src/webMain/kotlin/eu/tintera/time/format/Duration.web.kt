package eu.tintera.time.format

import js.intl.*
import js.intl.DurationFormat
import js.intl.DurationFormatStyle
import js.numbers.JsNumbers.toJsInt
import js.objects.buildReadonlyRecord
import web.navigator.navigator
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.toJsString
import kotlin.time.Duration
import eu.tintera.time.format.DurationFormat as LibDurationFormat

@OptIn(ExperimentalWasmJsInterop::class)
internal actual fun formatDuration(
    duration: Duration,
    format: LibDurationFormat,
    locale: AppLocale?
): String {

    val tag = locale?.languageTag ?: navigator.language

    val formatter = DurationFormat(
        locales = tag.toJsString(),
        options = jsObject {
            style = when (format.style) {
                eu.tintera.time.format.DurationFormatStyle.FULL -> DurationFormatStyle.long
                eu.tintera.time.format.DurationFormatStyle.SHORT -> DurationFormatStyle.short
                eu.tintera.time.format.DurationFormatStyle.NARROW -> DurationFormatStyle.narrow
            }
        }
    )

    return duration.toComponents { days, hours, minutes, seconds, nanoseconds ->
        val millis = nanoseconds / 1_000_000

        val record = buildReadonlyRecord {
            if (format.includeDays && days > 0) set(DurationFormatUnit.days, days.toInt().toJsInt())
            if (format.includeHours && hours > 0) set(DurationFormatUnit.hours, hours.toJsInt())
            if (format.includeMinutes && minutes > 0) set(DurationFormatUnit.minutes, minutes.toJsInt())
            if (format.includeSeconds && seconds > 0) set(DurationFormatUnit.seconds, seconds.toJsInt())
            if (format.includeMilliseconds && millis > 0) set(DurationFormatUnit.milliseconds, millis.toJsInt())
        }

        formatter.format(record)
    }
}