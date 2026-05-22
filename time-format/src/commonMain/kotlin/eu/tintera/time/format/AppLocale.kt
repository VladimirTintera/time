package eu.tintera.time.format

import kotlin.jvm.JvmInline

/**
 * Represents a locale for formatting dates and times.
 *
 * This class is a wrapper around a language tag string (e.g., "en-US", "cs-CZ").
 * It is used to provide locale-specific formatting for dates and times.
 *
 * @param languageTag The IETF BCP 47 language tag string.
 */
@JvmInline
value class AppLocale(val languageTag: String)
