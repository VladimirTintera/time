package eu.tintera.time

import eu.tintera.time.DurationFormatStyle.*
import js.intl.*
import js.intl.DurationFormatStyle
import js.numbers.JsNumbers.toJsInt
import js.objects.buildReadonlyRecord
import web.navigator.navigator
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.toJsString
import kotlin.time.Duration

@OptIn(ExperimentalWasmJsInterop::class)
internal actual fun formatDuration(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale?
): String {

    val tag = locale?.languageTag ?: navigator.language

    val style = when (format.style) {
        FULL -> DurationFormatStyle.long
        SHORT -> DurationFormatStyle.short
        NARROW -> DurationFormatStyle.narrow
        DIGITAL -> DurationFormatStyle.digital
    }

    val options = formatOptions(style)

    val formatter = DurationFormat(tag.toJsString(), options)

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

internal expect fun formatOptions(style: DurationFormatStyle): DurationFormatOptions