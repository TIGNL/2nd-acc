package com.example.ui.screens

import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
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

    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(activeTab?.url) {
        if (!isEditingUrl) {
            urlInput = activeTab?.url ?: ""
        }
    }

    BackHandler(enabled = activeTab?.canGoBack == true) {
        activeTab?.webView?.goBack()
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
                            .height(64.dp)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (urlInput.isEmpty()) {
                                    Text(
                                        text = "Search or type web address",
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.heightIn(max = 32.dp)
                                    )
                                }
                                BasicTextField(
                                    value = urlInput,
                                    onValueChange = {
                                        urlInput = it
                                        isEditingUrl = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    maxLines = 1,
                                    textStyle = TextStyle(
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                    keyboardActions = KeyboardActions(
                                        onGo = {
                                            isEditingUrl = false
                                            keyboardController?.hide()
                                            val formattedUrl = if (urlInput.startsWith("http://") || urlInput.startsWith("https://")) {
                                                urlInput
                                            } else if (urlInput.contains(".") && !urlInput.contains(" ")) {
                                                "https://$urlInput"
                                            } else {
                                                "https://www.google.com/search?q=${Uri.encode(urlInput)}"
                                            }
                                            activeTab?.let { tab ->
                                                viewModel.updateTabUrl(tab.id, formattedUrl)
                                                tab.webView?.loadUrl(formattedUrl)
                                            }
                                        }
                                    )
                                )
                            }
                        }

                        Box {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(48.dp)
                            ) {
                                IconButton(
                                    onClick = { showMenu = true },
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Menu", modifier = Modifier.size(24.dp))
                                }
                            }
                            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("New Tab", fontSize = 16.sp) },
                                    onClick = {
                                        showMenu = false
                                        viewModel.createNewTab()
                                    },
                                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) }
                                )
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
            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(64.dp)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        IconButton(
                            onClick = { activeTab?.webView?.goBack() },
                            enabled = activeTab?.canGoBack == true,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(24.dp))
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        IconButton(
                            onClick = { activeTab?.webView?.goForward() },
                            enabled = activeTab?.canGoForward == true,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward", modifier = Modifier.size(24.dp))
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                activeTab?.let { tab ->
                                    tab.webView?.reload() ?: tab.webView?.loadUrl(tab.url)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reload", modifier = Modifier.size(24.dp))
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        IconButton(
                            onClick = onOpenTabs,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            BadgedBox(
                                badge = {
                                    Badge { Text("${tabs.size}", fontSize = 12.sp) }
                                }
                            ) {
                                Icon(Icons.Default.Tab, contentDescription = "Tabs", modifier = Modifier.size(24.dp))
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                viewModel.createNewTab("https://www.google.com")
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.size(24.dp))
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
                key(isFollowSystemDpi, isFollowSystemFont) {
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
}
