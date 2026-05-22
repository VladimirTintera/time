package eu.tintera.time.format

import android.icu.text.DecimalFormatSymbols
import android.icu.util.ULocale
import kotlinx.datetime.DayOfWeek
import java.time.temporal.WeekFields
import java.util.Locale

actual fun getFirstDayOfWeek(): DayOfWeek {
    val javaDayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek
    return DayOfWeek(javaDayOfWeek.value)
}

actual fun getDecimalSeparator(locale: AppLocale?): String {
    val javaLocale = locale?.let { ULocale.forLanguageTag(it.languageTag) } ?: ULocale.getDefault()
    val symbols = DecimalFormatSymbols.getInstance(javaLocale)
    return symbols.decimalSeparator.toString()
}