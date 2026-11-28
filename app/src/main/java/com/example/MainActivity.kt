package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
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
            val isFollowSystemFont by viewModel.isFollowSystemFont.collectAsState()
            val customFontSizeSp by viewModel.customFontSizeSp.collectAsState()
            val isFollowSystemDpi by viewModel.isFollowSystemDpi.collectAsState()

            // 1. Density Normalization based on 360dp design width baseline (Huawei Y9 Prime standard)
            val displayMetrics = resources.displayMetrics
            val screenWidthPx = displayMetrics.widthPixels.toFloat()
            val targetDensity = screenWidthPx / 360f

            val currentSystemDensity = LocalDensity.current
            val activeDensity = if (isFollowSystemDpi) currentSystemDensity.density else targetDensity
            val activeFontScale = if (isFollowSystemFont) currentSystemDensity.fontScale else (customFontSizeSp / 16.0f)

            val customDensity = remember(activeDensity, activeFontScale) {
                Density(density = activeDensity, fontScale = activeFontScale)
            }

            CompositionLocalProvider(LocalDensity provides customDensity) {
                MyApplicationTheme(darkTheme = isDarkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        var currentScreen by rememberSaveable { mutableStateOf("browser") }

                        when (currentScreen) {
                            "browser" -> BrowserScreen(
                                viewModel = viewModel,
                                onOpenTabs = { currentScreen = "tabs" },
                                onOpenBookmarks = { currentScreen = "bookmarks" },
                                onOpenHistory = { currentScreen = "history" },
                                onOpenSettings = { currentScreen = "settings" },
                                onOpenReaderMode = { currentScreen = "reader" }
                            )
                            "tabs" -> TabManagerScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = "browser" },
                                onTabSelected = { currentScreen = "browser" }
                            )
                            "bookmarks" -> BookmarksScreen(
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
                            "history" -> HistoryScreen(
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
                                onBack = { currentScreen = "browser" },
                                onOpenAccessibility = { currentScreen = "accessibility" }
                            )
                            "accessibility" -> AccessibilityScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = "settings" }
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
}
