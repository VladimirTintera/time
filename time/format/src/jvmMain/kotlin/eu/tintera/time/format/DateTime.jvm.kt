package eu.tintera.time.format

import com.ibm.icu.text.DateTimePatternGenerator
import com.ibm.icu.util.ULocale
import eu.tintera.locale.AppLocale
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
import java.time.format.DateTimeFormatter

internal actual fun platformDateTimeFormat(
    date: LocalDateTime,
    locale: AppLocale,
    format: DateTimeFormat
): String {

    val skeleton = format.toDateTimeCldrSkeleton()

    val generator = DateTimePatternGenerator.getInstance(locale)
    val localizedPattern = generator.getBestPattern(skeleton)

    val formatter = DateTimeFormatter.ofPattern(localizedPattern)
    val javaDate = date.toJavaLocalDateTime()

    return javaDate.format(formatter)
}