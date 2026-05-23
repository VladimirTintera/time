package eu.tintera.time.format

import android.icu.util.DateInterval
import eu.tintera.locale.AppLocale
import kotlinx.datetime.TimeZone
import java.text.FieldPosition
import kotlin.time.Instant

internal actual fun platformIntervalFormat(
    from: Instant,
    to: Instant,
    format: DateTimeFormat,
    locale: AppLocale,
    timeZone: TimeZone
): String {
    val formatter = android.icu.text.DateIntervalFormat.getInstance(format.toDateTimeCldrSkeleton(), locale)
    formatter.timeZone = android.icu.util.TimeZone.getTimeZone(timeZone.id)
    return formatter.format(
        DateInterval(from.toEpochMilliseconds(), to.toEpochMilliseconds()),
        StringBuffer(),
        FieldPosition(0)
    ).toString()
}