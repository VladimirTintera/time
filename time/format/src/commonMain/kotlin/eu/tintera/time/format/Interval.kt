package eu.tintera.time.format

import eu.tintera.locale.AppLocale
import eu.tintera.locale.getCurrentLocale
import kotlinx.datetime.*
import kotlin.time.Instant

class Interval internal constructor(
    val from: Instant,
    val to: Instant,
    private val dateFormat: DateFormat,
    private val timeFormat: TimeFormat?,
    val timeZone: TimeZone,
    val locale: AppLocale
) {
    fun format() = platformIntervalFormat(
        from = from,
        to = to,
        dateFormat = dateFormat,
        timeFormat = timeFormat,
        locale = locale,
        timeZone = timeZone
    )
}

fun interface SameDayCombiner {
    fun combine(input: Interval, date: LocalDate, startTime: LocalTime, endTime: LocalTime): String
}

fun interface DifferentDateCombiner {
    fun combine(input: Interval, start: LocalDate, end: LocalDate): String
}

fun interface DifferentDateTimeCombiner {
    fun combine(input: Interval, start: LocalDateTime, end: LocalDateTime): String
}

fun defaultSameDayCombiner() = SameDayCombiner { interval, _, _, _ ->
    interval.format()
}

fun defaultDifferentDateCombiner() = DifferentDateCombiner { interval, _, _ ->
    interval.format()
}

fun defaultDifferentDateTimeCombiner() = DifferentDateTimeCombiner { interval, _, _ ->
    interval.format()
}

internal fun formatInterval(
    from: Instant,
    to: Instant,
    dateFormat: DateFormat,
    timeFormat: TimeFormat?,
    locale: AppLocale,
    timeZone: TimeZone,
    onSameDate: SameDayCombiner,
    onSameMonth: DifferentDateCombiner,
    onSameYear: DifferentDateCombiner,
    onDifferentDate: DifferentDateTimeCombiner,
): String {

    val startInstant = if (from <= to) from else to
    val endInstant = if (from <= to) to else from

    val input = Interval(
        from = startInstant,
        to = endInstant,
        locale = locale,
        timeZone = timeZone,
        dateFormat = dateFormat,
        timeFormat = timeFormat
    )

    val start = startInstant.toLocalDateTime(timeZone)
    val end = endInstant.toLocalDateTime(timeZone)

    if (start == end) return platformDateTimeFormat(
        date = start,
        dateFormat = dateFormat,
        timeFormat = timeFormat,
        locale = locale,
    )

    val emptyTime = LocalTime(0, 0)

    val isAllDay = (start.time == emptyTime && end.time == emptyTime) || (timeFormat == null || timeFormat.isEmpty())

    return when {
        // Scénář A: Úplně stejný den. Tady čas nevadí, naopak – combiner dostává startTime a endTime,
        // takže si s tím poradí, i když to není celodenní (např. 12.5. v 10:00 - 12:00)
        start.date == end.date -> {
            onSameDate.combine(input, start.date, start.time, end.time)
        }

        !isAllDay -> {
            onDifferentDate.combine(input, start, end)
        }

        // Scénář B: Stejný měsíc a rok, ale POZOR – pouze pokud je to celodenní!
        // Pokud se časy liší od půlnoci, padá to do 'else' (plnotučné datumočasy)
        start.year == end.year && start.month == end.month -> {
            onSameMonth.combine(input, start.date, end.date)
        }

        // Scénář C: Stejný rok, ale opět pouze pro celodenní události
        start.year == end.year -> {
            onSameYear.combine(input, start.date, end.date)
        }

        // Scénář D: Různé roky, NEBO události přes více dní, které v sobě mají konkrétní časy
        else -> {
            onDifferentDate.combine(input, start, end)
        }
    }
}

fun formatInterval(
    from: Instant,
    to: Instant,
    format: DateTimeFormat,
    locale: AppLocale = getCurrentLocale(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    onSameDate: SameDayCombiner = defaultSameDayCombiner(),
    onSameMonth: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onSameYear: DifferentDateCombiner = defaultDifferentDateCombiner(),
    onDifferentDate: DifferentDateTimeCombiner = defaultDifferentDateTimeCombiner(),
): String = formatInterval(
    from = from,
    to = to,
    dateFormat = format,
    timeFormat = format,
    locale = locale,
    timeZone = timeZone,
    onSameDate = onSameDate,
    onSameMonth = onSameMonth,
    onSameYear = onSameYear,
    onDifferentDate = onDifferentDate
)

internal fun platformIntervalFormat(
    from: Instant,
    to: Instant,
    dateFormat: DateFormat,
    timeFormat: TimeFormat?,
    locale: AppLocale,
    timeZone: TimeZone
): String {

    return nativeIntervalFormat(
        from = from,
        to = to,
        dateFormat = dateFormat,
        timeFormat = timeFormat,
        locale = locale,
        timeZone = timeZone,
        skeleton = cldrSkeleton(dateFormat, timeFormat)
    )
}

internal expect fun nativeIntervalFormat(
    from: Instant,
    to: Instant,
    dateFormat: DateFormat,
    timeFormat: TimeFormat?,
    skeleton: String,
    locale: AppLocale,
    timeZone: TimeZone
): String
