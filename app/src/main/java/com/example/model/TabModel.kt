package com.example.model

import android.webkit.WebView

data class TabModel(
    val id: String = java.util.UUID.randomUUID().toString(),
    var url: String = "https://www.google.com",
    var title: String = "New Tab",
    var progress: Int = 0,
    var isLoading: Boolean = false,
    var canGoBack: Boolean = false,
    var canGoForward: Boolean = false,
    var webView: WebView? = null
)
