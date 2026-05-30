package eu.tintera.time.format

import android.text.format.DateFormat
import eu.tintera.locale.AppLocale
import kotlinx.datetime.toJavaLocalDateTime

internal actual fun createDateTimeFormatterFactory(
    locale: AppLocale
): DateTimeFormatterFactory = DateTimeFormatterFactory { skeleton, _, _ ->

    val locale = locale.toLocale()
    val pattern = DateFormat.getBestDateTimePattern(locale, skeleton).localizedPatternFix(skeleton)
    val formatter = java.time.format.DateTimeFormatter.ofPattern(pattern, locale)

    DateTimeFormatter {
        it.toJavaLocalDateTime().format(formatter)
    }
}