package eu.tintera.time

import kotlinx.datetime.LocalDateTime

// Veřejná funkce pro vývojáře
fun formatIntervalx(
    from: LocalDateTime,
    to: LocalDateTime,
    format: DateTimeFormat
): String {
    // Rychlá pojistka: pokud by vývojář otočil platnost, prohodíme je
    val start = if (from <= to) from else to
    val end = if (from <= to) to else from

    return formatPlatformInterval(
        from = start,
        to = end,
        format = format
    )
}

internal expect fun formatPlatformInterval(
    from: LocalDateTime,
    to: LocalDateTime,
    format: DateTimeFormat
): String

fun formatInterval(
    from: LocalDateTime,
    to: LocalDateTime,
    format: DateTimeFormat
): String {
    val start = if (from <= to) from else to
    val end = if (from <= to) to else from

    if (start == end) {
        return formatDateTime(start, format)
    }

    val dateCfg = format.dateFormat

    // --- SCÉNÁŘ: Stejný měsíc a rok ---
    if (start.year == end.year && start.month == end.month) {

        // 1. Stejný den, liší se jen čas (např. 19. 5. 2026 14:00 – 16:30)
        if (start.day == end.day) {
            val datePart = formatDateTime(start, dateTimeFormat { date { from(dateCfg ?: return@date) }; timeFormat = null })
            val timeStartPart = formatDateTime(start, dateTimeFormat { dateFormat = null; time { from(format.timeFormat ?: return@time) } })
            val timeEndPart = formatDateTime(end, dateTimeFormat { dateFormat = null; time { from(format.timeFormat ?: return@time) } })

            return if (datePart.isEmpty()) {
                "$timeStartPart – $timeEndPart"
            } else {
                "$datePart, $timeStartPart – $timeEndPart"
            }
        }

        // 2. Různé dny v rámci stejného měsíce (tvůj případ s úterým a středou)
        if (dateCfg != null) {
            // Koncová část dostane plný formát (např. "středa 20. května 2026")
            val endPart = formatDateTime(end, format)

            // Počáteční část: chceme pouze den v týdnu a den v měsíci (např. "úterý 19.")
            val startFormat = dateTimeFormat {
                date {
                    day = dateCfg.day
                    weekDay = dateCfg.weekDay
                    month = null // Vymažeme měsíc i rok, ať se neopakují
                    year = null
                }
            }
            var startPart = formatDateTime(start, startFormat).trim()

            // Drobný český/slovenský fix: Pokud formát končí číslem (např. "úterý 19"),
            // ale vývojář měl v původním formátu tečku za dnem, tak ji tam ručně vrátíme,
            // protože platforma ji bez měsíce mohla umazat.
            if (startPart.isNotEmpty() && startPart.last().isDigit() && dateCfg.day == DayFormat.Normal) {
                startPart += "."
            }

            // Výsledek: "úterý 19. – středa 20. května 2026"
            return "$startPart – $endPart"
        }
    }

    // --- SCÉNÁŘ: Různé měsíce nebo různé roky ---
    // Tady se složky chtě nechtě opakovat musí (např. "31. května – 2. června 2026").
    // Spojení dvou plných formátů je nejbezpečnější a vizuálně stoprocentní na všech OS.
    val startFull = formatDateTime(start, format)
    val endFull = formatDateTime(end, format)
    return "$startFull – $endFull"
}