package eu.tintera.time.format

import com.ibm.icu.text.DateTimePatternGenerator
import eu.tintera.locale.AppLocale
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime

internal actual fun createDateTimeFormatterFactory(locale: AppLocale): DateTimeFormatterFactory<*> {

    return object : DateTimeFormatterFactory<String> {
        override fun pattern(skeleton: String, dateFormat: DateFormat?, timeFormat: TimeFormat?): String {
            return DateTimePatternGenerator.getInstance(locale).getBestPattern(skeleton).localizedPatternFix(skeleton)
        }

        override fun formatter(pattern: String) = object : DateTimeFormatter {
            private val formatter = java.time.format.DateTimeFormatter.ofPattern(pattern, locale)

            override fun format(date: LocalDateTime): String {
                return date.toJavaLocalDateTime().format(formatter)
            }
        }
    }
}