package eu.tintera.time.format.context

import eu.tintera.locale.AppLocale
import eu.tintera.locale.getCurrentLocale
import kotlinx.datetime.TimeZone

inline fun <R> withRegionalContext(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    locale: AppLocale = getCurrentLocale(),
    block: context(TimeZone, AppLocale) () -> R
): R {
    return block(timeZone, locale)
}