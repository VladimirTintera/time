package eu.tintera.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*


internal actual fun formatDateTime(
    date: LocalDateTime,
    locale: AppLocale?,
    format: DateTimeFormat,
): String {
    val currentLocale = locale?.let {
        Locale.forLanguageTag(it.languageTag)
    } ?: Locale.getDefault()

    val pattern = android.text.format.DateFormat.getBestDateTimePattern(currentLocale, format.toCldrSkeleton())
    val formatter = DateTimeFormatter.ofPattern(pattern, currentLocale)
    return date.toJavaLocalDateTime().format(formatter)
}