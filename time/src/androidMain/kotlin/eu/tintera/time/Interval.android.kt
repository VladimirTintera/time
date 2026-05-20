package eu.tintera.time

import android.icu.text.DateIntervalFormat
import android.icu.util.Calendar
import android.icu.util.TimeZone as IcuTimeZone
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import java.text.FieldPosition
import java.time.format.DateTimeFormatter
import java.util.Locale

internal actual fun formatPlatformInterval(
    from: LocalDateTime,
    to: LocalDateTime,
    format: DateTimeFormat
): String {
    val sysZone = TimeZone.currentSystemDefault()
    val startMs = from.toInstant(sysZone).toEpochMilliseconds()
    val endMs = to.toInstant(sysZone).toEpochMilliseconds()

    // 1. Získáme formátovač přímo pro aktuální Locale a tvůj CLDR skeleton
    val skeleton = format.toCldrSkeleton().also {
        println("Skeleton = $it")
    }
    val icuFormatter = DateIntervalFormat.getInstance(skeleton, Locale.getDefault()).apply {
        // Nastavíme správnou časovou zónu pro interní kalendář
        timeZone = IcuTimeZone.getTimeZone(sysZone.id)
    }

    // 2. ICU vyžaduje objekty třídy android.icu.util.Calendar
    val startCal = Calendar.getInstance().apply { timeInMillis = startMs }
    val endCal = Calendar.getInstance().apply { timeInMillis = endMs }

    // 3. Formátovač sám pozná duplicity a vrátí dokonale zredukovaný rozsah
    return icuFormatter.format(startCal, endCal, StringBuffer(), FieldPosition(0)).toString()
}