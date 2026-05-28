package eu.tintera.time

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.tintera.locale.AppLocale
import eu.tintera.time.core.context.plus
import eu.tintera.time.core.context.toLocalDateTime
import eu.tintera.time.core.generateSequence
import eu.tintera.time.core.minus
import eu.tintera.time.core.periodDays
import eu.tintera.time.core.timeDuration
import eu.tintera.time.format.context.format
import eu.tintera.time.format.context.withRegionalContext
import eu.tintera.time.format.format
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

val LocalTimeZone = staticCompositionLocalOf<TimeZone> {
    error("No TimeZone provided")
}
val LocalAppLocale = staticCompositionLocalOf<AppLocale> {
    error("No Locale provided")
}

context(timeZone: TimeZone, locale: AppLocale)
@Composable
fun ProvideRegionalContext(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalTimeZone provides timeZone,
        LocalAppLocale provides locale
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundPage(paddingValues: PaddingValues) {
    withRegionalContext {
        ProvideRegionalContext {
            var time by remember {
                mutableStateOf(Clock.System.now().toLocalDateTime())
            }

            LazyVerticalGrid(
                modifier = Modifier.padding(paddingValues).consumeWindowInsets(paddingValues).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                columns = GridCells.Adaptive(minSize = 300.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        var period: DateTimePeriod? by remember {
                            mutableStateOf(null)
                        }

                        Row(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            var dateDialog by remember {
                                mutableStateOf(false)
                            }
                            val datePickerState = rememberDatePickerState(
                                initialSelectedDateMillis = time.date.atStartOfDayIn(TimeZone.UTC)
                                    .toEpochMilliseconds()
                            )
                            if (dateDialog) DatePickerDialog(
                                onDismissRequest = { dateDialog = false },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            datePickerState.selectedDateMillis?.also {
                                                time = Instant.fromEpochMilliseconds(it)
                                                    .toLocalDateTime(TimeZone.UTC).date.atTime(time.time)
                                                dateDialog = false
                                            }
                                        }
                                    ) {
                                        Text("Ok")
                                    }
                                },
                                dismissButton = {
                                    TextButton(
                                        onClick = { dateDialog = false }
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            ) {
                                DatePicker(
                                    state = datePickerState
                                )
                            }

                            var timeDialog by remember {
                                mutableStateOf(false)
                            }

                            val timePickerState = rememberTimePickerState(
                                initialHour = time.time.hour,
                                initialMinute = time.time.minute
                            )
                            if (timeDialog) TimePickerDialog(
                                onDismissRequest = { timeDialog = false },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            time = time.date.atTime(timePickerState.hour, timePickerState.minute)
                                            timeDialog = false
                                        }
                                    ) { Text("Ok") }
                                },
                                dismissButton = {
                                    TextButton(
                                        onClick = { timeDialog = false }
                                    ) {
                                        Text("Cancel")
                                    }
                                },
                                title = { Text("Pick time") }
                            ) {
                                TimePicker(
                                    state = timePickerState
                                )
                            }
                            TextButton(onClick = { dateDialog = true }) {
                                Text(time.date.format { full() })
                            }

                            TextButton(onClick = { timeDialog = true }) {
                                Text(time.time.format { full() })
                            }
                        }

                        period?.also {
                            EditDateTimePeriodDialog(
                                it,
                                onDismissRequest = { period = null },
                                onPeriodSaved = { period = it })
                        }
                    }
                }

                item {

                    var period by remember { mutableStateOf(1.periodDays) }

                    var periodEditDialog by remember { mutableStateOf(false) }

                    if (periodEditDialog) EditDateTimePeriodDialog(
                        period,
                        onDismissRequest = { periodEditDialog = false },
                        onPeriodSaved = {
                            period = it
                            periodEditDialog = false
                        }
                    )

                    Card {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { periodEditDialog = true }
                            ) {
                                Text(
                                    period.format {
                                        fullAuto()
                                    }
                                )
                            }

                            val firstDate = time.plus(period)

                            Text(
                                firstDate.format {
                                    date { full() }
                                    time { full() }
                                }
                            )

                            val diff = time.minus(firstDate).format {
                                full()
                            }

                            Text(
                                text = "Total difference from start: $diff"
                            )

                            time.generateSequence(
                                period = period, LocalTimeZone.current
                            ).take(10).forEach {
                                Text(
                                    it.format(LocalAppLocale.current, LocalTimeZone.current) {
                                        date { short() }
                                        if (period.timeDuration != Duration.ZERO)
                                            time { short() }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}