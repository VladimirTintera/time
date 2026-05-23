package eu.tintera.time.format

import com.ibm.icu.text.DateIntervalFormat
import com.ibm.icu.util.DateInterval
import eu.tintera.locale.AppLocale
import jdk.jfr.internal.Utils.formatDateTime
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
    val formatter = DateIntervalFormat.getInstance(format.toDateTimeCldrSkeleton(), locale)
    formatter.timeZone = com.ibm.icu.util.TimeZone.getTimeZone(timeZone.id)
    return formatter.format(
        DateInterval(from.toEpochMilliseconds(), to.toEpochMilliseconds()),
        StringBuffer(),
        FieldPosition(0)
    ).toString()
}
