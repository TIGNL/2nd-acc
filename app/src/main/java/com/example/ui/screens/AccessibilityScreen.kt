package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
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
import com.example.ui.components.CompactToggle
import com.example.viewmodel.BrowserViewModel
import kotlin.math.roundToInt

@Composable
fun AccessibilityScreen(
    viewModel: BrowserViewModel,
    onBack: () -> Unit
) {
    val isFollowSystemFont by viewModel.isFollowSystemFont.collectAsState()
    val customFontSizeSp by viewModel.customFontSizeSp.collectAsState()
    val isFollowSystemDpi by viewModel.isFollowSystemDpi.collectAsState()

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
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(24.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.surface)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "Accessibility",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Option 1: Follow system font size
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .height(IntrinsicSize.Min)
                                .clickable { viewModel.toggleFollowSystemFont(!isFollowSystemFont) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = "Follow system font size",
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .basicMarquee()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                            Box(
                                modifier = Modifier
                                    .width(64.dp)
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CompactToggle(checked = isFollowSystemFont)
                            }
                        }

                        // Clean gap divider cutting edge-to-edge
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.surface)
                        )

                        // Option 2: Custom Font Scale Slider (active when not following system font)
                        if (!isFollowSystemFont) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val fontSizes = listOf(6f, 8f, 10f, 12f, 16f, 20f, 24f)
                                val currentIndex = fontSizes.indexOf(fontSizes.minByOrNull { kotlin.math.abs(it - customFontSizeSp) } ?: 16f).coerceAtLeast(0)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Text Size",
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                    Text("${customFontSizeSp.toInt()} sp", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                Slider(
                                    value = currentIndex.toFloat(),
                                    onValueChange = { indexFloat ->
                                        val index = indexFloat.roundToInt().coerceIn(0, fontSizes.size - 1)
                                        viewModel.setCustomFontSizeSp(fontSizes[index])
                                    },
                                    valueRange = 0f..(fontSizes.size - 1).toFloat(),
                                    steps = fontSizes.size - 2
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                        }

                        // Option 3: Follow system DPI & resolution
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .height(IntrinsicSize.Min)
                                .clickable { viewModel.toggleFollowSystemDpi(!isFollowSystemDpi) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = "Follow system DPI & resolution",
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .basicMarquee()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                            Box(
                                modifier = Modifier
                                    .width(64.dp)
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CompactToggle(checked = isFollowSystemDpi)
                            }
                        }
                    }
                }
            }
        }
    }
}
