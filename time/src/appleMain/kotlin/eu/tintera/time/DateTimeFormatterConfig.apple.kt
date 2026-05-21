package eu.tintera.time

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UnsafeNumber
import kotlinx.cinterop.convert
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toNSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.localeWithLocaleIdentifier

@OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
internal actual fun formatDateTime(
    date: LocalDateTime,
    locale: AppLocale?,
    format: DateTimeFormat
): String {
    val currentLocale = locale?.let {
        NSLocale.localeWithLocaleIdentifier(it.languageTag)
    } ?: NSLocale.currentLocale

    val d = date.toInstant(TimeZone.currentSystemDefault()).toNSDate()

    val nsTemplate = NSDateFormatter.dateFormatFromTemplate(
        tmplate = format.toCldrSkeleton(),
        options = 0u.convert(),
        locale = currentLocale
    )

    val formatter = NSDateFormatter().apply {
        this.locale = NSLocale.currentLocale
        nsTemplate?.also {
            setLocalizedDateFormatFromTemplate(nsTemplate)
        }
    }

    return formatter.stringFromDate(d)
}