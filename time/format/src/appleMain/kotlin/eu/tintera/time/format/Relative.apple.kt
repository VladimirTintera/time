package eu.tintera.time.format


import eu.tintera.locale.AppLocale
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UnsafeNumber
import platform.Foundation.*
import kotlin.time.Instant

@OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
internal actual fun platformRelativeTimeFormat(
    target: Instant,
    now: Instant,
    style: RelativeUnitStyle,
    locale: AppLocale
): String {

    val formatter = NSRelativeDateTimeFormatter().apply {
        this.locale = locale

        // 1. Nastavení délky slov (Full, Short, Narrow)
        unitsStyle = when (style) {
            RelativeUnitStyle.FULL -> NSRelativeDateTimeFormatterUnitsStyleFull
            RelativeUnitStyle.SHORT -> NSRelativeDateTimeFormatterUnitsStyleShort
            RelativeUnitStyle.NARROW -> NSRelativeDateTimeFormatterUnitsStyleAbbreviated // iOS používá název Abbreviated
        }

        // 2. Nastavení magických slov jako "včera" / "dnes"
        // Většinou chceme 'Named', aby to psalo "yesterday" místo "1 day ago".
        // Pokud bys chtěl striktně jen čísla, dal bys NSRelativeDateTimeFormatterStyleNumeric.
        dateTimeStyle = NSRelativeDateTimeFormatterStyleNamed
    }

    // Spočítáme rozdíl v sekundách (převod na Double pro NSTimeInterval)
    val timeInterval = (target.toEpochMilliseconds() - now.toEpochMilliseconds()) / 1000.0

    return formatter.localizedStringFromTimeInterval(timeInterval)
}