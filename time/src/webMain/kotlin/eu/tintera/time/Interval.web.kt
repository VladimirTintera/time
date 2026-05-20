package eu.tintera.time

import js.date.Date
import js.intl.DateTimeFormatOptions
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

internal actual fun formatPlatformInterval(
    from: LocalDateTime,
    to: LocalDateTime,
    format: DateTimeFormat
): String {
    val sysZone = TimeZone.currentSystemDefault()
    val startJsDate = Date(from.toInstant(sysZone).toEpochMilliseconds().toDouble())
    val endJsDate = Date(to.toInstant(sysZone).toEpochMilliseconds().toDouble())

    val jsOptions = format.toOptions()


    return jsFormatRange(startJsDate, endJsDate, jsOptions)
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun jsFormatRange(start: Date, end: Date, options: DateTimeFormatOptions): String = js("""
    {
        const formatter = new Intl.DateTimeFormat(undefined, options);
        return formatter.formatRange(start, end);
    }
""")