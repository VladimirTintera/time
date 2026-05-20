package eu.tintera.time

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlin.time.Instant


@Composable
@Preview
fun App() {
    MaterialTheme {
        var showContent by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            var time: Instant by remember {
                mutableStateOf(Clock.System.now())
            }

            Button(onClick = { time = Clock.System.now() }) {
                Text("Click me!")
            }


            Text(
                time.format(
                    DateTimeFormatterConfig.DateTimeFull.copy(
                        includeSeconds = true,
                        includeMilliseconds = true
                    )
                )
            )

            Text(
                time.format(
                    DateTimeFormatterConfig.TimeOnly.copy(
                        includeSeconds = true
                    )
                )
            )
        }
    }
}