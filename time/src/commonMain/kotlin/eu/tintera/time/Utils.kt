package eu.tintera.time

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber

expect fun getFirstDayOfWeek(): DayOfWeek

fun kotlinx.datetime.Month.formatName(abbrev: Boolean = false): String {
    val dummyDate = kotlinx.datetime.LocalDate(year = 2026, month = this, day = 1)
    return dummyDate.formatMonthName(abbrev)
}

fun DayOfWeek.formatName(abbrev: Boolean = false): String {
    // 1. ledna 2026 byl čtvrtek (DayOfWeek.THURSDAY = 4).
    // Uděláme rychlý posun z čtvrtka na požadovaný den, abychom trefili správný den v týdnu.
    val targetDay = 1 + (this.isoDayNumber - 4)
    // Abychom nešli do záporných čísel, posuneme to o týden dál, např. od 10. ledna 2026
    val safeDay = 10 + (this.isoDayNumber - 4)

    val dummyDate = LocalDate(year = 2026, month = 1, day = safeDay)
    return dummyDate.formatWeekDayName(abbrev)
}