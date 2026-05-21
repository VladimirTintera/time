package eu.tintera.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.js.Date

internal actual fun formatDateTime(
    date: LocalDateTime,
    locale: AppLocale?,
    format: DateTimeFormat
): String {

    val jsDate = Date(date.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds())

    val options = dateLocaleOptions {
        format.dateFormat?.also {
            when (it.year) {
                YearFormat.FourDigits -> year = "numeric"
                YearFormat.TwoDigits -> year = "2-digit"
                null -> {}
            }

            when (it.month) {
                MonthFormat.FullName -> month = "long"
                MonthFormat.ShortName -> month = "short"
                MonthFormat.PaddedNumber -> month = "2-digit"
                MonthFormat.Number -> month = "numeric"
                null -> {}
            }

            when (it.day) {
                DayFormat.Normal -> day = "numeric"
                DayFormat.Padded -> day = "2-digit"
                null -> {}
            }

            when (it.weekDay) {
                WeekDayFormat.FullName -> weekday = "long"
                WeekDayFormat.ShortName -> weekday = "short"
                null -> {}
            }
        }

        format.timeFormat?.also {
            when (it.hour) {
                HourFormat.Auto -> {
                    hour = "numeric"
                    // hour12 necháme na systému
                }
                HourFormat.AutoPadded -> {
                    hour = "2-digit"
                    // hour12 necháme na systému
                }
                HourFormat.TwentyFourHour -> {
                    hour = "numeric"
                    this.asDynamic().hour12 = false
                }
                HourFormat.TwentyFourHourPadded -> {
                    hour = "2-digit"
                    this.asDynamic().hour12 = false
                }
                HourFormat.TwelveHour -> {
                    hour = "numeric"
                    this.asDynamic().hour12 = true
                }
                HourFormat.TwelveHourPadded -> {
                    hour = "2-digit"
                    this.asDynamic().hour12 = true
                }
                null -> {}
            }

            this.hour12 = false

            when (it.minute) {
                MinuteFormat.Padded -> minute = "2-digit"
                MinuteFormat.Normal -> minute = "numeric"
                null -> {}
            }

            if (it.includeSeconds)
                second = "2-digit"

            if (it.includeMilliseconds) {
                // Aby milisekundy fungovaly, JavaScript vyžaduje,
                // aby byly zapnuté i sekundy (jinak by to nedávalo smysl)
                second = "2-digit"

                // Zde obejdeme chybějící deklaraci v Kotlinu a nastavíme
                // JavaScriptu, že chceme 3 desetinná místa (tisíciny = ms)
                this.asDynamic().fractionalSecondDigits = 3
            }
        }
    }

    return jsDate.toLocaleString(
        locales =  locale?.let { arrayOf(it.languageTag) } ?: arrayOf("default"),
        options = options
    )
}