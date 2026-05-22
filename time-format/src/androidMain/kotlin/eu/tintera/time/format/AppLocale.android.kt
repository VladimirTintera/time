package eu.tintera.time.format

import android.icu.util.ULocale
import java.util.*

actual typealias AppLocale = ULocale

actual val AppLocale.languageCode: String
    get() = this.language

actual fun localeForLangCode(code: String): AppLocale = ULocale(code)
actual fun getCurrentLocale(): AppLocale = ULocale.getDefault()