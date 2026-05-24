package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.yearsUntil
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.DurationUnit
import kotlin.time.Instant


internal fun platformRelativeTimeFormat(
    target: Instant,
    now: Instant,
    timeZone: TimeZone,
    format: RelativeDateTimeFormat,
    locale: AppLocale,
): String {

    val unit = computeRelativeUnit(
        target = target,
        now = now,
        zone = timeZone,
        format = format,
    )

    return platformRelativeTimeFormat(
        unit = unit?.first,
        value = unit?.second,
        style = format.style,
        locale = locale
    )
}

internal expect fun platformRelativeTimeFormat(
    unit: MeasureUnit?,
    value: Int?,
    style: FormatStyle,
    locale: AppLocale
): String

internal fun computeRelativeUnit(
    target: Instant,
    now: Instant,
    zone: TimeZone,
    format: RelativeDateTimeFormat
): Pair<MeasureUnit, Int>? {

    // 1. ROKY
    format.years?.let { threshold ->
        val years = now.yearsUntil(target, zone)
        // Pokud napočítáme dost let na to, abychom překročili práh (např. 1 rok)
        if (abs(years) >= threshold.lowerBound) return MeasureUnit.YEARS to years
    }

    // 2. MĚSÍCE
    format.months?.let { threshold ->
        val months = now.monthsUntil(target, zone)
        if (abs(months) >= threshold.lowerBound) return MeasureUnit.MONTHS to months
    }

    // 3. DNY
    format.days?.let { threshold ->
        val days = now.daysUntil(target, zone)
        if (abs(days) >= threshold.lowerBound) return MeasureUnit.DAYS to days
    }

    // Pro časové složky už můžeme bezpečně použít Duration
    val duration = target - now

    // 4. HODINY
    format.hours?.let { threshold ->
        val hours = duration.toDouble(DurationUnit.HOURS).roundToInt()
        if (abs(hours) >= threshold.lowerBound) return MeasureUnit.HOURS to hours
    }

    // 5. MINUTY
    format.minutes?.let { threshold ->
        val minutes = duration.toDouble(DurationUnit.MINUTES).roundToInt()
        if (abs(minutes) >= threshold.lowerBound) return MeasureUnit.MINUTES to minutes
    }

    // 6. SEKUNDY (Fallback / dno osy)
    return if (format.seconds) {
        MeasureUnit.SECOND to duration.toDouble(DurationUnit.SECONDS).roundToInt()
    } else {
        null
    }
}
