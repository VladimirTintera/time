package eu.tintera.time

import android.icu.text.DisplayContext
import kotlin.time.Instant

import android.icu.text.RelativeDateTimeFormatter
import android.icu.util.ULocale
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.DurationUnit

internal actual fun formatRelativeTime(
    target: Instant,
    now: Instant,
    style: RelativeUnitStyle,
    locale: AppLocale?
): String {
    // 1. Převedeme na java.util.Locale
    val currentLocale = locale?.let { ULocale.forLanguageTag(it.languageTag) } ?: ULocale.getDefault()

    // 2. Namapujeme styl na ICU styl
    val icuStyle = when (style) {
        RelativeUnitStyle.Full -> RelativeDateTimeFormatter.Style.LONG
        RelativeUnitStyle.Short -> RelativeDateTimeFormatter.Style.SHORT
        RelativeUnitStyle.Narrow -> RelativeDateTimeFormatter.Style.NARROW
    }

    // 3. Vytvoříme formatter pro konkrétní locale
    val formatter = RelativeDateTimeFormatter.getInstance(currentLocale, null, icuStyle, DisplayContext.CAPITALIZATION_NONE)

    // 4. Spočítáme rozdíl
    val diff = target - now
    val direction = if (diff.isNegative()) RelativeDateTimeFormatter.Direction.LAST else RelativeDateTimeFormatter.Direction.NEXT

    // 5. Jednoduchá matematika pro jednotky
    return when  {
        diff.absoluteValue < 1.minutes -> {
            // Pod minutu (Můžeš vypsat fixní řetězec, nebo použít Direction.NOW)
            formatter.format(RelativeDateTimeFormatter.Direction.THIS, RelativeDateTimeFormatter.AbsoluteUnit.NOW)
        }
        diff.absoluteValue < 1.hours -> {
            formatter.format(diff.absoluteValue.toDouble(DurationUnit.MINUTES).roundToInt().toDouble(), direction, RelativeDateTimeFormatter.RelativeUnit.MINUTES)
        }
        diff.absoluteValue < 1.days -> {
            formatter.format(diff.absoluteValue.toDouble(DurationUnit.HOURS).roundToInt().toDouble(), direction, RelativeDateTimeFormatter.RelativeUnit.HOURS)
        }
        else -> {
            formatter.format(diff.absoluteValue.toDouble(DurationUnit.DAYS).roundToInt().toDouble(), direction, RelativeDateTimeFormatter.RelativeUnit.DAYS)
        }
    }
}