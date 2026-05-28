package eu.tintera.time

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

enum class Page {
    FORMATING,
    PLAYGROUND
}

@Composable
@Preview
fun App() {
    MaterialTheme {
        var page by remember { mutableStateOf(Page.FORMATING) }
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = page == Page.FORMATING,
                        onClick = { page = Page.FORMATING },
                        icon = { Text("Showcase") },
                    )

                    NavigationBarItem(
                        selected = page == Page.PLAYGROUND,
                        onClick = { page = Page.PLAYGROUND },
                        icon = { Text("Playground") },
                    )
                }
            }
        ) { padding ->
            when (page) {
                Page.FORMATING -> FormatingPage(padding)
                Page.PLAYGROUND -> PlaygroundPage(padding)
            }
        }
    }
}