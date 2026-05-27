package eu.tintera.locale


/**
 * Represents a locale in the application.
 *
 * This expect class is mapped to target-specific platform types:
 * - JVM: `java.util.Locale`
 * - Android: `android.icu.util.ULocale`
 * - iOS/macOS (Apple): `platform.Foundation.NSLocale`
 * - Web/JS: `String` (representing language/locale tag)
 */
expect class AppLocale

/**
 * The language code representing the primary language of this [AppLocale].
 *
 * Returns the ISO 639-1 language code (e.g., "en", "cs").
 */
expect val AppLocale.languageCode: String

// 👑 Unikátní identifikátor (např. "en-US", "zh-Hans-HK")
expect val AppLocale.languageTag: String

// Volitelný kód země/regionu (např. "US", "CZ") - na platformách může být prázdný
expect val AppLocale.regionCode: String
expect val AppLocale.displayName: String


/**
 * Creates an [AppLocale] instance for the specified language or locale code.
 *
 * @param tag The language code or locale identifier (e.g., "en", "cs", "en_US", "cs-CZ").
 * @return The corresponding [AppLocale].
 */
expect fun localeForLanguageTag(tag: String): AppLocale

/**
 * Returns the current active locale of the system or application.
 *
 * @return The current default [AppLocale].
 */
expect val currentLocale: AppLocale

expect fun availableLocales(): List<AppLocale>