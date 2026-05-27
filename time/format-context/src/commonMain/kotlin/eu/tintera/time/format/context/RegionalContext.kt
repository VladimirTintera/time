package eu.tintera.time.format.context

import eu.tintera.locale.AppLocale
import eu.tintera.locale.currentLocale
import kotlinx.datetime.TimeZone

inline fun <R> withRegionalContext(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    locale: AppLocale = currentLocale,
    block: context(TimeZone, AppLocale) () -> R
): R {
    return block(timeZone, locale)
}