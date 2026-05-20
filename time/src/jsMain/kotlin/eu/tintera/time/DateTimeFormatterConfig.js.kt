package eu.tintera.time

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.js.Date

internal actual fun formatDateTime(
    date: kotlinx.datetime.LocalDateTime,
    config: DateTimeFormatterConfig
): String {
    // Převod Kotlin data na JS Date
    val jsDate = Date(date.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds())

    val options = dateLocaleOptions {
        when (config.year) {
            YearFormat.FourDigits -> year = "numeric"
            YearFormat.TwoDigits -> year = "2-digit"
            null -> {}
        }

        when (config.month) {
            MonthFormat.FullName -> month = "long"
            MonthFormat.ShortName -> month = "short"
            MonthFormat.PaddedNumber -> month = "2-digit"
            MonthFormat.Number -> month = "numeric"
            null -> {}
        }

        when (config.day) {
            DayFormat.Normal -> day = "numeric"
            DayFormat.Padded -> day = "2-digit"
            null -> {}
        }

        when (config.weekDay) {
            WeekDayFormat.FullName -> weekday = "long"
            WeekDayFormat.ShortName -> weekday = "short"
            null -> {}
        }

        when (config.hour) {
            HourFormat.AutoPadded -> hour = "2-digit"
            HourFormat.Auto -> hour = "numeric"
            // Pro vynucení 12h/24h režimu lze přidat i vlastnost hour12 = true/false
            else -> if (config.hour != null) hour = "numeric"
        }

        when (config.minute) {
            MinuteFormat.Padded -> minute = "2-digit"
            MinuteFormat.Normal -> minute = "numeric"
            null -> {}
        }

        if (config.includeSeconds)
            second = "2-digit"

        if (config.includeMilliseconds) {
            // Aby milisekundy fungovaly, JavaScript vyžaduje,
            // aby byly zapnuté i sekundy (jinak by to nedávalo smysl)
            second = "2-digit"

            // Zde obejdeme chybějící deklaraci v Kotlinu a nastavíme
            // JavaScriptu, že chceme 3 desetinná místa (tisíciny = ms)
            this.asDynamic().fractionalSecondDigits = 3
        }
    }

    return jsDate.toLocaleString(
        locales = arrayOf(),
        options = options
    )
}