package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import kotlinx.datetime.DateTimePeriod

internal enum class MeasureUnit {
    YEARS, MONTHS, DAYS, HOURS, MINUTES, SECOND
}

internal fun platformPeriodFormat(
    period: DateTimePeriod,
    style: FormatStyle,
    maxUnitsCount: Int?,
    calendar: CalendarComponents?,
    clock: ClockComponents?,
    locale: AppLocale
): String {
    val list = buildList {
        calendar?.years?.ifAvailable({ period.years > 0 }) { add(MeasureUnit.YEARS to period.years) }
        calendar?.months?.ifAvailable({ period.months > 0 }) { add(MeasureUnit.MONTHS to period.months) }
        calendar?.days?.ifAvailable({ period.days > 0 }) { add(MeasureUnit.DAYS to period.days) }
        clock?.hours?.ifAvailable({ period.hours > 0 }) { add(MeasureUnit.HOURS to period.hours) }
        clock?.minutes?.ifAvailable({ period.minutes > 0 }) { add(MeasureUnit.MINUTES to period.minutes) }
        clock?.seconds?.ifAvailable({ period.seconds > 0 }) { add(MeasureUnit.SECOND to period.seconds) }
    }

    return platformPeriodFormat(
        style = style,
        items = maxUnitsCount?.let {
            list.take(it)
        } ?: list,
        locale = locale
    )
}

internal expect fun platformPeriodFormat(
    style: FormatStyle,
    items: List<Pair<MeasureUnit, Int>>,
    locale: AppLocale
): String