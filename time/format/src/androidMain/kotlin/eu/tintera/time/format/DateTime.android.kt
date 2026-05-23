package eu.tintera.time.format

import android.text.format.DateFormat
import eu.tintera.locale.AppLocale
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
import java.time.format.DateTimeFormatter


internal actual fun platformDateTimeFormat(
    date: LocalDateTime,
    locale: AppLocale,
    format: DateTimeFormat,
): String {
    val currentLocale = locale.toLocale()
    val pattern = DateFormat.getBestDateTimePattern(currentLocale, format.toDateTimeCldrSkeleton())
    val formatter = DateTimeFormatter.ofPattern(pattern, currentLocale)
    return date.toJavaLocalDateTime().format(formatter)
}