package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.BrowserViewModel

@Composable
fun AccessibilityScreen(
    viewModel: BrowserViewModel,
    onBack: () -> Unit
) {
    val isFollowSystemFont by viewModel.isFollowSystemFont.collectAsState()
    val customFontScale by viewModel.customFontScale.collectAsState()
    val isFollowSystemDpi by viewModel.isFollowSystemDpi.collectAsState()
    val showFontScale = !isFollowSystemFont
    val itemCount = if (showFontScale) 3 else 2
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
                            text = "Accessibility",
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
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    // Option 1: Follow system font size
                    SegmentedListItem(
                        checked = isFollowSystemFont,
                        onCheckedChange = { viewModel.toggleFollowSystemFont(it) },
                        shapes = ListItemDefaults.segmentedShapes(index = 0, count = itemCount),
                        colors = listColors,
                        trailingContent = {
                            Switch(checked = isFollowSystemFont, onCheckedChange = null)
                        },
                        content = { Text("Follow system font size") }
                    )

                    // Option 2: Custom Font Scale Slider (active when not following system font)
                    if (showFontScale) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Text Size Scale", fontSize = 16.sp)
                                Text("${(customFontScale * 100).toInt()}%", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = customFontScale,
                                onValueChange = { viewModel.setCustomFontScale(it) },
                                valueRange = 0.5f..2.0f,
                                steps = 15
                            )
                        }
                    }

                    // Option 3: Follow system DPI & resolution
                    SegmentedListItem(
                        checked = isFollowSystemDpi,
                        onCheckedChange = { viewModel.toggleFollowSystemDpi(it) },
                        shapes = ListItemDefaults.segmentedShapes(
                            index = if (showFontScale) 2 else 1,
                            count = itemCount
                        ),
                        colors = listColors,
                        trailingContent = {
                            Switch(checked = isFollowSystemDpi, onCheckedChange = null)
                        },
                        content = { Text("Follow system DPI & resolution") }
                    )
                }
            }
        }
    }
}
