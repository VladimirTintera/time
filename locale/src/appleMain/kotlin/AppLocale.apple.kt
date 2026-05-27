package eu.tintera.locale

import platform.Foundation.*
import platform.Foundation.languageCode

actual typealias AppLocale = NSLocale

actual val AppLocale.languageCode: String
    get() = this.languageCode

actual fun localeForLangCode(code: String): AppLocale = NSlocaleWithLocaleIdentifier(code)
actual fun getCurrentLocale() = NSLocale.currentLocale
actual fun availableLocales(): List<AppLocale> =
    NSLocale.availableLocaleIdentifiers.map { NSlocaleWithLocaleIdentifier(it) }

actual val AppLocale.languageTag: String
    get() = NSLocale.canonicalLanguageIdentifierFromString(this.localeIdentifier)

actual val AppLocale.regionCode: String
    get() = countryCode ?: ""