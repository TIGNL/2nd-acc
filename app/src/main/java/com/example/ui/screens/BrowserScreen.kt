package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.WebChromeClient
import com.example.ui.components.FixedViewportLayout
import com.example.viewmodel.BrowserViewModel

private const val BASE_CSS_WIDTH = 360f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    onOpenTabs: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenReaderMode: () -> Unit
) {
    val activeTab by viewModel.activeTab.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val isJavaScriptEnabled by viewModel.isJavaScriptEnabled.collectAsState()
    val isDesktopMode by viewModel.isDesktopMode.collectAsState()
    val isFollowSystemFont by viewModel.isFollowSystemFont.collectAsState()
    val isFollowSystemDpi by viewModel.isFollowSystemDpi.collectAsState()

    var urlInput by remember { mutableStateOf(activeTab?.url ?: "") }
    var isEditingUrl by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(activeTab?.url) {
        if (!isEditingUrl) {
            urlInput = activeTab?.url ?: ""
        }
    }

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
                        // 1. Home Button on the Left
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = {
                                    viewModel.createNewTab("https://www.google.com")
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.size(20.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.surface)
                        )

                        // 2. Address / URL Bar in the center
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (isEditingUrl) {
                                OutlinedTextField(
                                    value = urlInput,
                                    onValueChange = { urlInput = it },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp),
                                    textStyle = TextStyle(fontSize = 14.sp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { isEditingUrl = true },
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = activeTab?.url?.ifBlank { "Search or enter web address" } ?: "Search or enter web address",
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        color = if (activeTab?.url.isNullOrBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.basicMarquee()
                                    )
                                }
                            }
                        }

                        // If editing, show Go button
                        if (isEditingUrl) {
                            TextButton(onClick = {
                                if (urlInput.isNotBlank()) {
                                    val formattedUrl = if (urlInput.startsWith("http://") || urlInput.startsWith("https://")) {
                                        urlInput
                                    } else {
                                        "https://$urlInput"
                                    }
                                    activeTab?.let { viewModel.updateTabUrl(it.id, formattedUrl) }
                                    activeTab?.webView?.loadUrl(formattedUrl)
                                }
                                isEditingUrl = false
                            }) {
                                Text("Go")
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.surface)
                        )

                        // 3. Reload Button on the Right
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = {
                                    activeTab?.let { tab ->
                                        tab.webView?.reload() ?: tab.webView?.loadUrl(tab.url)
                                    }
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reload", modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                if (activeTab?.isLoading == true) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (activeTab?.progress ?: 0) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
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
                        // 1. Back Button Container
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = { activeTab?.webView?.goBack() },
                                enabled = activeTab?.canGoBack == true,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.surface)
                        )

                        // 2. Forward Button Container
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = { activeTab?.webView?.goForward() },
                                enabled = activeTab?.canGoForward == true,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward", modifier = Modifier.size(20.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.surface)
                        )

                        // 3. Tabs Button Container
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = onOpenTabs,
                                modifier = Modifier.size(32.dp)
                            ) {
                                BadgedBox(
                                    badge = {
                                        Badge { Text("${tabs.size}", fontSize = 10.sp) }
                                    }
                                ) {
                                    Icon(Icons.Default.Tab, contentDescription = "Tabs", modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.surface)
                        )

                        // 4. Menu (Three Dots) Button on the far Right of Bottom Bar
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Menu", modifier = Modifier.size(20.dp))
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Bookmarks", fontSize = 16.sp) },
                                    onClick = {
                                        showMenu = false
                                        onOpenBookmarks()
                                    },
                                    leadingIcon = { Icon(Icons.Default.Bookmark, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("History", fontSize = 16.sp) },
                                    onClick = {
                                        showMenu = false
                                        onOpenHistory()
                                    },
                                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Reader Mode", fontSize = 16.sp) },
                                    onClick = {
                                        showMenu = false
                                        onOpenReaderMode()
                                    },
                                    leadingIcon = { Icon(Icons.Default.Article, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings", fontSize = 16.sp) },
                                    onClick = {
                                        showMenu = false
                                        onOpenSettings()
                                    },
                                    leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) }
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            activeTab?.let { tab ->
                AndroidView(
                    factory = { context ->
                        val container = FixedViewportLayout(context).apply {
                            lockedCssWidth = if (isFollowSystemDpi) null else BASE_CSS_WIDTH
                        }
                        val webView = WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = isJavaScriptEnabled
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false

                            // Protection Shield: Font Scale
                            settings.textZoom = if (isFollowSystemFont) {
                                (context.resources.configuration.fontScale * 100).toInt().coerceIn(50, 200)
                            } else {
                                100
                            }

                            if (isDesktopMode) {
                                settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                            }

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    url?.let {
                                        viewModel.updateTabUrl(tab.id, it)
                                        urlInput = it
                                    }
                                    viewModel.updateTabNavState(tab.id, canGoBack(), canGoForward())
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    url?.let {
                                        viewModel.updateTabUrl(tab.id, it)
                                        viewModel.addHistory(it, view?.title ?: it)
                                    }
                                    view?.title?.let { viewModel.updateTabTitle(tab.id, it) }
                                    viewModel.updateTabNavState(tab.id, canGoBack(), canGoForward())
                                }

                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    request?.url?.toString()?.let { url ->
                                        view?.loadUrl(url)
                                        return true
                                    }
                                    return false
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    super.onProgressChanged(view, newProgress)
                                    viewModel.updateTabProgress(tab.id, newProgress)
                                }

                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    super.onReceivedTitle(view, title)
                                    title?.let {
                                        viewModel.updateTabTitle(tab.id, it)
                                        viewModel.addHistory(view?.url ?: "", it)
                                    }
                                }
                            }

                            loadUrl(tab.url)
                            tab.webView = this
                        }
                        container.addView(webView)
                        container
                    },
                    modifier = Modifier.fillMaxSize()
                ) { container ->
                    container.lockedCssWidth = if (isFollowSystemDpi) null else BASE_CSS_WIDTH
                    container.webView?.let { view ->
                        if (view.url != tab.url && !tab.url.isNullOrEmpty()) {
                            view.loadUrl(tab.url)
                        }
                        view.settings.javaScriptEnabled = isJavaScriptEnabled
                        if (isDesktopMode) {
                            view.settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                        } else {
                            view.settings.userAgentString = null
                        }

                        // Dynamic Accessibility Updates
                        val currentTargetZoom = if (isFollowSystemFont) {
                            (view.context.resources.configuration.fontScale * 100).toInt().coerceIn(50, 200)
                        } else {
                            100
                        }
                        if (view.settings.textZoom != currentTargetZoom) {
                            view.settings.textZoom = currentTargetZoom
                        }
                    }
                }
            }
        }
    }
}
