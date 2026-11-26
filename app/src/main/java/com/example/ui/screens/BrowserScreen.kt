package com.example.ui.screens

import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.viewmodel.BrowserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    onOpenTabs: () -> Unit,
    onOpenBookmarksHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenReaderMode: () -> Unit
) {
    val activeTab by viewModel.activeTab.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val isJavaScriptEnabled by viewModel.isJavaScriptEnabled.collectAsState()
    val isDesktopMode by viewModel.isDesktopMode.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()

    var urlInput by remember { mutableStateOf(activeTab?.url ?: "") }
    var isEditingUrl by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(activeTab?.url) {
        if (!isEditingUrl) {
            urlInput = activeTab?.url ?: ""
        }
    }

    val currentUrl = activeTab?.url ?: ""
    val isBookmarked = bookmarks.any { it.url == currentUrl }

    BackHandler(enabled = activeTab?.canGoBack == true) {
        activeTab?.webView?.goBack()
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                TopAppBar(
                    title = {
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(28.dp)),
                            placeholder = { Text("Search or type web address") },
                            singleLine = true,
                            maxLines = 1,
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
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            trailingIcon = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    if (urlInput.isNotEmpty()) {
                                        IconButton(onClick = { urlInput = "" }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear URL", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            if (isBookmarked) {
                                                val bm = bookmarks.find { it.url == currentUrl }
                                                if (bm != null) viewModel.removeBookmark(bm.id)
                                            } else {
                                                viewModel.addBookmark(currentUrl, activeTab?.title ?: currentUrl)
                                            }
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = "Bookmark",
                                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        )
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("New Tab", style = MaterialTheme.typography.bodyLarge) },
                                    onClick = {
                                        showMenu = false
                                        viewModel.createNewTab()
                                    },
                                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Bookmarks & History", style = MaterialTheme.typography.bodyLarge) },
                                    onClick = {
                                        showMenu = false
                                        onOpenBookmarksHistory()
                                    },
                                    leadingIcon = { Icon(Icons.Default.Book, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Reader Mode", style = MaterialTheme.typography.bodyLarge) },
                                    onClick = {
                                        showMenu = false
                                        onOpenReaderMode()
                                    },
                                    leadingIcon = { Icon(Icons.Default.Article, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings", style = MaterialTheme.typography.bodyLarge) },
                                    onClick = {
                                        showMenu = false
                                        onOpenSettings()
                                    },
                                    leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )

                if (activeTab?.isLoading == true) {
                    LinearProgressIndicator(
                        progress = { (activeTab?.progress ?: 0) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(64.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { activeTab?.webView?.goBack() },
                        enabled = activeTab?.canGoBack == true
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }

                    IconButton(
                        onClick = { activeTab?.webView?.goForward() },
                        enabled = activeTab?.canGoForward == true
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward")
                    }

                    IconButton(
                        onClick = {
                            activeTab?.let { tab ->
                                tab.webView?.reload() ?: tab.webView?.loadUrl(tab.url)
                            }
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload")
                    }

                    IconButton(onClick = onOpenTabs) {
                        BadgedBox(
                            badge = {
                                Badge { Text("${tabs.size}") }
                            }
                        ) {
                            Icon(Icons.Default.Tab, contentDescription = "Tabs")
                        }
                    }

                    IconButton(
                        onClick = {
                            viewModel.createNewTab("https://www.google.com")
                        }
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Home")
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
                        WebView(context).apply {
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
                    },
                    modifier = Modifier.fillMaxSize()
                ) { view ->
                    if (view.url != tab.url && !tab.url.isNullOrEmpty()) {
                        view.loadUrl(tab.url)
                    }
                    view.settings.javaScriptEnabled = isJavaScriptEnabled
                    if (isDesktopMode) {
                        view.settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                    } else {
                        view.settings.userAgentString = null
                    }
                }
            }
        }
    }
}
