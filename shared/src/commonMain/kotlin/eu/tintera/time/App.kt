package eu.tintera.time

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.tintera.locale.languageCode
import eu.tintera.locale.localeForLangCode
import eu.tintera.time.format.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds


@Composable
@Preview
fun App() {
    SelectionContainer {
        MaterialTheme {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .safeContentPadding()
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {

                val scope = rememberCoroutineScope()
                val time by remember {
                    flow {
                        while (true) {
                            emit(Clock.System.now())
                            delay(0.5.seconds)
                        }
                    }.stateIn(scope, SharingStarted.WhileSubscribed(5000), Clock.System.now())
                }.collectAsStateWithLifecycle()


                Text(
                    time.format(
                        locale = localeForLangCode("cs")
                    ) {
                        date {
                            full()
                        }
                        time {
                            full()
                            periodStyle = DayPeriodStyle.Required
                            fractionalSecond = FractionalSecondFormat.OneDigits
                        }
                    }
                )

                Text(
                    time.format(
                        locale = localeForLangCode("cs")
                    ) {
                        date {
                            full()
                        }
                        time {
                            full()
                            fractionalSecond = FractionalSecondFormat.OneDigits
                        }
                    }
                )


                Text(
                    time.format {
                        time {
                            short()
                        }
                    }
                )

                Text(
                    time.toLocalDateTime(TimeZone.currentSystemDefault()).date.format {
                        full()
                    }
                )

                Text(
                    time.toLocalDateTime(TimeZone.currentSystemDefault()).time.format {
                        full()
                    }
                )

                Text(time.toLocalDateTime(TimeZone.currentSystemDefault()).date.month.formatName())
                Text(getFirstDayOfWeek().formatName())

                Text(
                    (time - 5.hours).formatRelative(
                        locale = localeForLangCode("cs")
                    ) {

                    }
                )

                Text(
                    "xxxx" + (time - 1000.days).formatRelative {
                        style = FormatStyle.Full
                        years(5)
                        months(100)
                    }
                )

                Text(
                    (time + 5.minutes).formatRelative {

                    }
                )

                Text(
                    (time + 5.minutes).formatRelative {
                        style = FormatStyle.Short
                    }
                )

                Text(
                    time.formatInterval(
                        to = time - 5.hours
                    ) {
                        date {
                            short()
                        }
                        time {
                            short()
                        }
                    }
                )



                Text(
                    (10.days + 5.hours + 10.minutes).format(
                        locale = localeForLangCode("cs")
                    ) { full() }
                )

                Text(
                    (10.days + 5.hours + 10.minutes).formatDigital(
                        locale = localeForLangCode("cs")
                    ) {
                        day = FormatStyle.Full
                        hour = HourFormat.Digital24h.Padded
                        minute = MinuteFormat.Padded
                        second = SecondFormat.Padded
                        fractionalSecond = FractionalSecondFormat.ThreeDigits
                    }
                )

                Text(
                    time.toLocalDateTime(TimeZone.currentSystemDefault()).date.let { date ->
                        date.atTime(time.toLocalDateTime(timeZone = TimeZone.currentSystemDefault()).time)
                            .formatInterval(
                                to = date.minus(10, DateTimeUnit.DAY)
                                    .atTime(time.toLocalDateTime(timeZone = TimeZone.currentSystemDefault()).time),
                                locale = localeForLangCode("cs"),
                                onSameMonth = { interval, start, end ->
                                    if (interval.locale.languageCode == "cs") {

                                        val endPart = end.format(
                                            format = interval.format,
                                            locale = interval.locale
                                        )

                                        var startPart = start.format(interval.locale) {
                                            day = interval.format.day
                                            weekDay = interval.format.weekDay
                                            month = null // Omit month and year to avoid repetition
                                            year = null
                                        }.trim()

                                        // Add a period if the day format is 'Normal' and the last character is a digit
                                        if (startPart.isNotEmpty() && startPart.last()
                                                .isDigit() && interval.format.day == DayFormat.Numeric
                                        ) {
                                            startPart += "."
                                        }

                                        "$startPart – $endPart"

                                    } else interval.format()
                                }
                            ) {
                                date {
                                    medium()
                                }
                            }
                    }
                )

                Text(
                    time.toLocalDateTime(TimeZone.currentSystemDefault()).date.let { date ->
                        date.atTime(time.toLocalDateTime(timeZone = TimeZone.currentSystemDefault()).time)
                            .formatInterval(
                                to = date.minus(10, DateTimeUnit.DAY)
                                    .atTime(time.toLocalDateTime(timeZone = TimeZone.currentSystemDefault()).time),
                                locale = localeForLangCode("en")
                            ) {
                                date {
                                    medium()
                                }
                                time { short() }
                            }
                    }
                )

                Text(
                    text = DatePeriod(0, 3, 8).formatCalendar {
                        years = UnitVisibility.Auto
                        months = UnitVisibility.Required
                        days = UnitVisibility.Required
                    }
                )

                Text(
                    text = DateTimePeriod(0, 3, 8, hours = 10, minutes = 5).format {
                        maxUnitsCount = null
                        calendar {
                            years = UnitVisibility.Auto
                            months = UnitVisibility.Required
                            days = UnitVisibility.Required
                        }
                        clock {
                            hours = UnitVisibility.Auto
                            minutes = UnitVisibility.Required
                            seconds = UnitVisibility.Auto
                        }
                    }
                )

                Text(
                    (time - 3.seconds).formatRelative {
                        style = FormatStyle.Full
                        years(5)
                        months(100)
                        seconds(10)
                    }
                )
            }
        }
    }
}