package eu.tintera.time.format

import eu.tintera.locale.*
import kotlinx.datetime.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class LocaleAndTimeZoneFormattingTest {

    private val locales = listOf(localeForLanguageTag("cs"), localeForLanguageTag("en"))
    private val zones = listOf(
        TimeZone.of("Europe/Prague"),
        TimeZone.of("Asia/Kolkata"),
        TimeZone.of("Australia/Sydney")
    )

    private val instant = Instant.fromEpochMilliseconds(1672531200000L) // 2023-01-01T00:00:00Z

    private fun String.clean(): String {
        return this.replace('\u00A0', ' ')
            .replace('\u202F', ' ')
            .replace('\u2009', ' ')
            .replace('\u2013', '-')
            .replace(" ", "")
    }

    @Test
    fun testInstantFormatting() {
        for (locale in locales) {
            for (zone in zones) {
                val formatted = instant.format(zone, locale) {
                    date { medium() }
                    time { short() }
                }.clean()
                
                if (locale.languageTag.startsWith("cs")) {
                    when (zone.id) {
                        "Europe/Prague" -> assertEquals("1.1.20231:00", formatted)
                        "Asia/Kolkata" -> assertEquals("1.1.20235:30", formatted)
                        "Australia/Sydney" -> assertEquals("1.1.202311:00", formatted)
                    }
                } else {
                    when (zone.id) {
                        "Europe/Prague" -> assertEquals("1/1/2023,1:00AM", formatted)
                        "Asia/Kolkata" -> assertEquals("1/1/2023,5:30AM", formatted)
                        "Australia/Sydney" -> assertEquals("1/1/2023,11:00AM", formatted)
                    }
                }
            }
        }
    }

    @Test
    fun testInstantRelativeFormatting() {
        val now = instant
        val target = instant + 15.minutes
        for (locale in locales) {
            for (zone in zones) {
                val formatted = target.formatRelative(now, zone, locale) {
                    minutes()
                }.clean()
                
                if (locale.languageTag.startsWith("cs")) {
                    assertEquals("za15minut", formatted)
                } else {
                    assertEquals("in15minutes", formatted)
                }
            }
        }
    }

    @Test
    fun testInstantIntervalFormatting() {
        val start = instant
        val end = instant + 2.hours
        for (locale in locales) {
            for (zone in zones) {
                val formatted = start.formatInterval(end, zone, locale) {
                    date { medium() }
                    time { short() }
                }.clean()
                
                if (locale.languageTag.startsWith("cs")) {
                    when (zone.id) {
                        "Europe/Prague" -> assertEquals("1.1.20231:00-3:00", formatted)
                        "Asia/Kolkata" -> assertEquals("1.1.20235:30-7:30", formatted)
                        "Australia/Sydney" -> assertEquals("1.1.202311:00-13:00", formatted)
                    }
                } else {
                    when (zone.id) {
                        "Europe/Prague" -> assertEquals("1/1/2023,1:00-3:00AM", formatted)
                        "Asia/Kolkata" -> assertEquals("1/1/2023,5:30-7:30AM", formatted)
                        "Australia/Sydney" -> assertEquals("1/1/2023,11:00AM-1:00PM", formatted)
                    }
                }
            }
        }
    }

    @Test
    fun testLocalDateTimeFormatting() {
        val ldt = LocalDateTime(2023, 5, 15, 14, 30, 0, 0)
        for (locale in locales) {
            val formatted = ldt.format(locale) {
                date { long() }
                time { short() }
            }.clean()
            
            if (locale.languageTag.startsWith("cs")) {
                assertEquals("15.května2023v14:30", formatted)
            } else {
                assertEquals("May15,2023at2:30PM", formatted)
            }
        }
    }

    @Test
    fun testLocalDateFormatting() {
        val date = LocalDate(2023, 5, 15)
        for (locale in locales) {
            val monthNameFull = date.formatMonthName(MonthFormat.Name.Full, locale).clean()
            val monthNameShort = date.formatMonthName(MonthFormat.Name.Short, locale).clean()
            val weekDayNameFull = date.formatWeekDayName(WeekDayFormat.FullName, locale).clean()
            val weekDayNameShort = date.formatWeekDayName(WeekDayFormat.ShortName, locale).clean()

            if (locale.languageTag.startsWith("cs")) {
                assertEquals("květen", monthNameFull)
                assertEquals("kvě", monthNameShort)
                assertEquals("pondělí", weekDayNameFull)
                assertEquals("po", weekDayNameShort)
            } else {
                assertEquals("May", monthNameFull)
                assertEquals("May", monthNameShort)
                assertEquals("Monday", weekDayNameFull)
                assertEquals("Mon", weekDayNameShort)
            }
        }
    }

    @Test
    fun testLocalTimeFormatting() {
        val time = LocalTime(14, 30, 45, 0)
        for (locale in locales) {
            val formatted = time.format(locale) {
                full()
            }.clean()
            
            if (locale.languageTag.startsWith("cs")) {
                assertEquals("14:30:45", formatted)
            } else {
                assertEquals("2:30:45PM", formatted)
            }
        }
    }

    @Test
    fun testDurationFormatting() {
        val duration = 1.hours + 30.minutes
        for (locale in locales) {
            val formatted = duration.format(locale) {
                hours = UnitVisibility.Required
                minutes = UnitVisibility.Required
            }.clean()
            
            val formattedDigital = duration.formatDigital(locale) {
                stopwatch()
            }.clean()
            
            if (locale.languageTag.startsWith("cs")) {
                assertEquals("1hodina,30minut", formatted)
                assertEquals("01:30:00", formattedDigital)
            } else {
                assertEquals("1hour,30minutes", formatted)
                assertEquals("01:30:00", formattedDigital)
            }
        }
    }
}
