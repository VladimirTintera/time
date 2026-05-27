package eu.tintera.locale.context

import eu.tintera.locale.AppLocale
import eu.tintera.locale.getCurrentLocale

/**
 * A context that holds the active [AppLocale] for formatting operations.
 */
interface AppLocale {
    val locale: AppLocale
}

internal data class AppLocaleImpl(
    override val locale: AppLocale
) : AppLocale

/**
 * Creates a [AppLocale] instance with the specified [locale].
 */
fun AppLocaleOf(locale: AppLocale): AppLocale = AppLocaleImpl(locale)

/**
 * Creates a [AppLocale] instance with the current active locale of the system.
 */
fun currentAppLocale(): AppLocale = AppLocaleOf(getCurrentLocale())


inline fun <R> withCurrentLocale(block: context(AppLocale) () -> R): R {
    return block(currentAppLocale())
}
