package eu.tintera.time.format

import kotlinx.cinterop.UnsafeNumber
import platform.Foundation.*
import kotlin.time.Duration

@OptIn(UnsafeNumber::class)
internal actual fun formatDuration(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale?
): String {
    // Pokud je styl digitální, musíme si to spočítat ručně (stopky Apple nativně s ms neumí)
    if (format.style == DurationFormatStyle.DIGITAL) {
        return formatDigitalWithMillis(duration, format)
    }


    // Pro Full, Short, Narrow použijeme NSMeasurementFormatter
    val targetLocale = locale?.let { NSLocale.localeWithLocaleIdentifier(it.languageTag) } ?: NSLocale.currentLocale

    val formatter = NSMeasurementFormatter().apply {
        this.locale = targetLocale
        unitStyle = when (format.style) {
            DurationFormatStyle.FULL -> NSFormattingUnitStyleLong
            DurationFormatStyle.SHORT -> NSFormattingUnitStyleMedium
            DurationFormatStyle.NARROW, DurationFormatStyle.DIGITAL -> NSFormattingUnitStyleShort
        }
        // Vypneme automatické převody (nechceme, aby z 60 minut udělal 1 hodinu, pokud hodiny nechceme)
        unitOptions = NSMeasurementFormatterUnitOptionsProvidedUnit
    }

    val parts = buildList {
        duration.toComponents { days, hours, minutes, seconds, nanoseconds ->
            val millis = nanoseconds / 1_000_000

            if (format.includeDays && days > 0) {
                val dayFormatter = NSDateComponentsFormatter().apply {
                    unitsStyle = when (format.style) {
                        DurationFormatStyle.FULL -> NSDateComponentsFormatterUnitsStyleFull
                        DurationFormatStyle.SHORT -> NSDateComponentsFormatterUnitsStyleShort
                        DurationFormatStyle.NARROW, DurationFormatStyle.DIGITAL -> NSDateComponentsFormatterUnitsStyleAbbreviated
                    }
                    allowedUnits = NSCalendarUnitDay
                    calendar = (NSCalendar.currentCalendar.copy() as? NSCalendar)?.apply {
                        this.locale = targetLocale
                    }
                }
                // Vyrobí např. "1 den", "3 dny", "5 dní" nebo "1 d." podle zvoleného stylu a locale
                dayFormatter.stringFromTimeInterval(days * 86400.0)?.also {
                    add(it)
                }
            }
            if (format.includeHours && hours > 0) {
                val measurement = NSMeasurement(hours.toDouble(), NSUnitDuration.hours())
                add(formatter.stringFromMeasurement(measurement))
            }
            if (format.includeMinutes && minutes > 0) {
                val measurement = NSMeasurement(minutes.toDouble(), NSUnitDuration.minutes())
                add(formatter.stringFromMeasurement(measurement))
            }
            if (format.includeSeconds && seconds > 0) {
                val measurement = NSMeasurement(seconds.toDouble(), NSUnitDuration.seconds())
                add(formatter.stringFromMeasurement(measurement))
            }
            if (format.includeMilliseconds && millis > 0) {
                val measurement = NSMeasurement(millis.toDouble(), NSUnitDuration.milliseconds())
                add(formatter.stringFromMeasurement(measurement))
            }
        }
    }

    return NSListFormatter().apply {
        this.locale = targetLocale
    }.stringFromItems(parts) ?: ""
}

// Pomocná funkce pro digitální stopky (např. 02:05:09.500)
private fun formatDigitalWithMillis(duration: Duration, format: DurationFormat): String {
    return duration.toComponents { days, hours, minutes, seconds, nanoseconds ->
        val millis = nanoseconds / 1_000_000

        buildString {
            if (format.includeDays && days > 0) append("${days}:")
            if (format.includeHours) append("${hours.toString().padStart(2, '0')}:")
            if (format.includeMinutes) append("${minutes.toString().padStart(2, '0')}:")
            if (format.includeSeconds) append(seconds.toString().padStart(2, '0'))

            if (format.includeMilliseconds) {
                append(".${millis.toString().padStart(3, '0')}")
            }
        }
    }
}