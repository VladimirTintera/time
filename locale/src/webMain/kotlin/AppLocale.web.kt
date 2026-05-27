package eu.tintera.locale

import js.string.JsStrings.toKotlinString
import web.navigator.navigator
import kotlin.js.toList

actual typealias AppLocale = String

actual val AppLocale.languageCode: String
    get() = this.split("-").first().split("_").first()

actual fun localeForLangCode(code: String) = code
actual fun getCurrentLocale() = navigator.language
actual fun availableLocales(): List<AppLocale> = navigator.languages.toList().map { it.toKotlinString() }