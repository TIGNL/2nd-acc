package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.BrowserViewModel

@Composable
fun SettingsScreen(
    viewModel: BrowserViewModel,
    onBack: () -> Unit,
    onOpenAccessibility: () -> Unit
) {
    val isJavaScriptEnabled by viewModel.isJavaScriptEnabled.collectAsState()
    val isDesktopMode by viewModel.isDesktopMode.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val listColors = ListItemDefaults.segmentedColors()

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(24.dp))
                        }
                        Text(
                            text = "Settings",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Group 1: Web Engine & Behavior
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Web Engine & Behavior",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(start = 8.dp)
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                    ) {
                        SegmentedListItem(
                            checked = isJavaScriptEnabled,
                            onCheckedChange = { viewModel.toggleJavaScript(it) },
                            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 2),
                            colors = listColors,
                            trailingContent = {
                                Switch(checked = isJavaScriptEnabled, onCheckedChange = null)
                            },
                            content = { Text("JavaScript Enabled") }
                        )
                        SegmentedListItem(
                            checked = isDesktopMode,
                            onCheckedChange = { viewModel.toggleDesktopMode(it) },
                            shapes = ListItemDefaults.segmentedShapes(index = 1, count = 2),
                            colors = listColors,
                            trailingContent = {
                                Switch(checked = isDesktopMode, onCheckedChange = null)
                            },
                            content = { Text("Desktop Site Mode") }
                        )
                    }
                }
            }

            // Group 2: Appearance & System
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Appearance & System",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(start = 8.dp)
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                    ) {
                        SegmentedListItem(
                            checked = isDarkMode,
                            onCheckedChange = { viewModel.toggleDarkMode(it) },
                            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 2),
                            colors = listColors,
                            trailingContent = {
                                Switch(checked = isDarkMode, onCheckedChange = null)
                            },
                            content = { Text("Dark Theme") }
                        )
                        SegmentedListItem(
                            onClick = onOpenAccessibility,
                            shapes = ListItemDefaults.segmentedShapes(index = 1, count = 2),
                            colors = listColors,
                            trailingContent = {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            content = { Text("Accessibility") }
                        )
                    }
                }
            }

            // Group 3: Privacy & Data
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Privacy & Data",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(start = 8.dp)
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                    ) {
                        SegmentedListItem(
                            onClick = { viewModel.clearHistory() },
                            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
                            colors = listColors,
                            content = {
                                Text(
                                    text = "Clear All History",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
