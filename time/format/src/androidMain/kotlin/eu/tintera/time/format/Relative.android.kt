package eu.tintera.time.format

import android.icu.text.DisplayContext
import android.icu.text.RelativeDateTimeFormatter
import eu.tintera.locale.AppLocale
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlin.time.DurationUnit
import kotlin.time.Instant

internal actual fun platformRelativeTimeFormat(
    target: Instant,
    now: Instant,
    style: RelativeUnitStyle,
    locale: AppLocale
): String {

    val icuStyle = when (style) {
        RelativeUnitStyle.FULL -> RelativeDateTimeFormatter.Style.LONG
        RelativeUnitStyle.SHORT -> RelativeDateTimeFormatter.Style.SHORT
        RelativeUnitStyle.NARROW -> RelativeDateTimeFormatter.Style.NARROW
    }

    val formatter = RelativeDateTimeFormatter.getInstance(locale, null, icuStyle, DisplayContext.CAPITALIZATION_NONE)


    val diff = target - now
    val direction =
        if (diff.isNegative()) RelativeDateTimeFormatter.Direction.LAST else RelativeDateTimeFormatter.Direction.NEXT

    val days = diff.toDouble(DurationUnit.DAYS).absoluteValue.roundToInt()
    val hours = diff.toDouble(DurationUnit.HOURS).absoluteValue.roundToInt()
    val minutes = diff.toDouble(DurationUnit.MINUTES).absoluteValue.roundToInt()


    return when {
        days > 0 -> {
            formatter.format(days.toDouble(), direction, RelativeDateTimeFormatter.RelativeUnit.DAYS)
        }

        hours > 0 -> {
            formatter.format(hours.toDouble(), direction, RelativeDateTimeFormatter.RelativeUnit.HOURS)
        }

        minutes > 0 -> {
            formatter.format(minutes.toDouble(), direction, RelativeDateTimeFormatter.RelativeUnit.MINUTES)
        }

        else -> {
            // Pokud nemáme ani minuty, vypíšeme "teď" (Direction.NOW)
            formatter.format(RelativeDateTimeFormatter.Direction.THIS, RelativeDateTimeFormatter.AbsoluteUnit.NOW)
        }
    }
}