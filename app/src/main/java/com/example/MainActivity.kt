package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.BrowserViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: BrowserViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()

            MyApplicationTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf("browser") }

                    when (currentScreen) {
                        "browser" -> BrowserScreen(
                            viewModel = viewModel,
                            onOpenTabs = { currentScreen = "tabs" },
                            onOpenBookmarksHistory = { currentScreen = "bookmarks_history" },
                            onOpenSettings = { currentScreen = "settings" },
                            onOpenReaderMode = { currentScreen = "reader" }
                        )
                        "tabs" -> TabManagerScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = "browser" },
                            onTabSelected = { currentScreen = "browser" }
                        )
                        "bookmarks_history" -> BookmarksHistoryScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = "browser" },
                            onUrlSelected = { url ->
                                viewModel.activeTab.value?.let { tab ->
                                    tab.webView?.loadUrl(url)
                                    viewModel.updateTabUrl(tab.id, url)
                                }
                                currentScreen = "browser"
                            }
                        )
                        "settings" -> SettingsScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = "browser" }
                        )
                        "reader" -> ReaderModeScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = "browser" }
                        )
                    }
                }
            }
        }
    }
}
