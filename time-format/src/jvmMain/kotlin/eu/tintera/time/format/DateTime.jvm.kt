package eu.tintera.time.format

import com.ibm.icu.text.DateTimePatternGenerator
import com.ibm.icu.util.ULocale
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
import java.time.format.DateTimeFormatter

internal actual fun formatDateTime(
    date: LocalDateTime,
    locale: AppLocale?,
    format: DateTimeFormat
): String {

    val currentLocale = locale?.let {
        ULocale.forLanguageTag(locale.languageTag)
    } ?: ULocale.getDefault()

    val skeleton = format.toCldrSkeleton()

    // ICU4J vygeneruje lokalizovaný pattern (stejně jako Android's getBestDateTimePattern)
    val generator = DateTimePatternGenerator.getInstance(currentLocale)
    val localizedPattern = generator.getBestPattern(skeleton)

    val formatter = DateTimeFormatter.ofPattern(localizedPattern)
    val javaDate = date.toJavaLocalDateTime()

    return javaDate.format(formatter)
}