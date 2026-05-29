package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlinx.datetime.LocalDateTime

internal fun interface DateTimeFormatter {
    fun format(date: LocalDateTime): String
}

internal interface DateTimeFormatterFactory<T> {
    fun pattern(skeleton: String, dateFormat: DateFormat?, timeFormat: TimeFormat?): T
    fun formatter(pattern: T): DateTimeFormatter

    val isCacheAllowed: Boolean get() = true
}

internal expect fun createDateTimeFormatterFactory(
    locale: AppLocale
): DateTimeFormatterFactory<*>

internal fun String.localizedPatternFix(skeleton: String): String {
    var result = this

    if (skeleton.contains("HH") && result.contains("H") && !result.contains("HH")) {
        result = result.replace("H", "HH")
    }

    if (skeleton.contains("hh") && result.contains("h") && !result.contains("hh")) {
        result = result.replace("h", "hh")
    }

    if (skeleton.contains("jj")) {
        if (result.contains("H") && !result.contains("HH")) result = result.replace("H", "HH")
        if (result.contains("h") && !result.contains("hh")) result = result.replace("h", "hh")
    }

    return result
}