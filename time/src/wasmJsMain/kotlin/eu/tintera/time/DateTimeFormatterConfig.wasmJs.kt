package eu.tintera.time

import js.date.Date
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

@OptIn(ExperimentalWasmJsInterop::class)
internal actual fun formatDateTime(
    date: LocalDateTime,
    locale: AppLocale?,
    format: DateTimeFormat
): String {
    val epoch = date.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds().toDouble()
    val jsDate = Date(epoch)

    val options = format.toOptions()

    return jsDate.toLocaleString(
        locales = (locale?.languageTag ?: "default").toJsString(),
        options = options
    )
}