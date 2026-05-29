package eu.tintera.time.format

import android.text.format.DateFormat
import eu.tintera.locale.AppLocale
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
import java.util.*

internal actual fun createDateTimeFormatterFactory(
    locale: AppLocale
): DateTimeFormatterFactory<*> = DateTimeFormatterFactoryImpl(locale.toLocale())

private class DateTimeFormatterFactoryImpl(
    private val locale: Locale
) : DateTimeFormatterFactory<String> {

    override fun pattern(
        skeleton: String,
        dateFormat: eu.tintera.time.format.DateFormat?,
        timeFormat: TimeFormat?
    ): String {
        return DateFormat.getBestDateTimePattern(locale, skeleton).localizedPatternFix(skeleton)
    }

    override fun formatter(
        pattern: String
    ) = object : DateTimeFormatter {
        private val formatter = java.time.format.DateTimeFormatter.ofPattern(pattern, locale)

        override fun format(date: LocalDateTime): String {
            return date.toJavaLocalDateTime().format(formatter)
        }
    }
}