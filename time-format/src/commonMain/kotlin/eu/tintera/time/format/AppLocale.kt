package eu.tintera.time.format


expect class AppLocale
expect val AppLocale.languageCode: String
expect fun localeForLangCode(code: String) : AppLocale
expect fun getCurrentLocale() : AppLocale