package eu.tintera.time.format

import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.localeWithLocaleIdentifier

actual typealias AppLocale = NSLocale

actual val AppLocale.languageCode: String
    get() = NSLocale.currentLocale.languageCode

actual fun localeForLangCode(code: String): AppLocale = NSLocale.localeWithLocaleIdentifier(code)
actual fun getCurrentLocale() = NSLocale.currentLocale