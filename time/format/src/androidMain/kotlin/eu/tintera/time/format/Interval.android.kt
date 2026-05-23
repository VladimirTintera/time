package eu.tintera.time.format

import android.icu.util.DateInterval
import eu.tintera.locale.AppLocale
import java.text.FieldPosition
import kotlin.time.Instant

internal actual fun platformIntervalFormat(
    from: Instant,
    to: Instant,
    format: DateTimeFormat,
    locale: AppLocale
): String {
    val formatter = android.icu.text.DateIntervalFormat.getInstance(format.toDateTimeCldrSkeleton(), locale)
    return formatter.format(
        DateInterval(from.toEpochMilliseconds(), to.toEpochMilliseconds()),
        StringBuffer(),
        FieldPosition(0)
    ).toString()
}