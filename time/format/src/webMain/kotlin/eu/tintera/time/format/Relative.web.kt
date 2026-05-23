package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import js.intl.*
import web.navigator.navigator
import kotlin.js.toJsString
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
    val diff = target - now

    val days = diff.toDouble(DurationUnit.DAYS).roundToInt()
    val hours = diff.toDouble(DurationUnit.HOURS).roundToInt()
    val minutes = diff.toDouble(DurationUnit.MINUTES).roundToInt()

    val (value, unit) = when {
        days.absoluteValue > 0 -> Pair(days, RelativeTimeFormatUnit.days)
        hours.absoluteValue > 0 -> Pair(hours, RelativeTimeFormatUnit.hour)
        minutes.absoluteValue > 0 -> Pair(minutes, RelativeTimeFormatUnit.minute)
        else -> Pair(0, RelativeTimeFormatUnit.second)
    }

    return RelativeTimeFormat(
        locales = locale.toJsString(),
        options = jsObject {
            numeric = RelativeTimeFormatNumeric.auto
            this.style = when (style) {
                RelativeUnitStyle.FULL -> RelativeTimeFormatStyle.long
                RelativeUnitStyle.SHORT -> RelativeTimeFormatStyle.short
                RelativeUnitStyle.NARROW -> RelativeTimeFormatStyle.narrow
            }
        }
    ).format(value.toDouble(), unit)
}