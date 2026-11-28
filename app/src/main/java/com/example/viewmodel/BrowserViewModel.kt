package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BrowserDatabase
import com.example.data.BrowserRepository
import com.example.data.BookmarkEntity
import com.example.data.HistoryEntity
import com.example.model.TabModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BrowserRepository
    private val prefs =
        application.getSharedPreferences("itn_browser_prefs", Context.MODE_PRIVATE)

    init {
        val db = BrowserDatabase.getDatabase(application)
        repository = BrowserRepository(db.browserDao())
    }

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Tabs state
    private val _tabs = MutableStateFlow<List<TabModel>>(listOf(TabModel()))
    val tabs: StateFlow<List<TabModel>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow(_tabs.value.first().id)
    val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

    val activeTab: StateFlow<TabModel?> = combine(_tabs, _activeTabId) { tabsList, activeId ->
        tabsList.find { it.id == activeId } ?: tabsList.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _tabs.value.first())

    // Settings
    private val _isJavaScriptEnabled = MutableStateFlow(true)
    val isJavaScriptEnabled: StateFlow<Boolean> = _isJavaScriptEnabled.asStateFlow()

    private val _isDesktopMode = MutableStateFlow(false)
    val isDesktopMode: StateFlow<Boolean> = _isDesktopMode.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Accessibility & System Scaling Toggles
    private val _isFollowSystemFont =
        MutableStateFlow(prefs.getBoolean("follow_system_font", false))
    val isFollowSystemFont: StateFlow<Boolean> = _isFollowSystemFont.asStateFlow()

    private val _customFontSizeSp =
        MutableStateFlow(prefs.getFloat("custom_font_size_sp", 16.0f))
    val customFontSizeSp: StateFlow<Float> = _customFontSizeSp.asStateFlow()

    private val _isFollowSystemDpi =
        MutableStateFlow(prefs.getBoolean("follow_system_dpi", false))
    val isFollowSystemDpi: StateFlow<Boolean> = _isFollowSystemDpi.asStateFlow()

    fun createNewTab(initialUrl: String = "https://www.google.com") {
        val newTab = TabModel(url = initialUrl, title = "New Tab")
        _tabs.value = _tabs.value + newTab
        _activeTabId.value = newTab.id
    }

    fun closeTab(tabId: String) {
        val currentTabs = _tabs.value
        if (currentTabs.size <= 1) {
            _tabs.value = listOf(TabModel())
            _activeTabId.value = _tabs.value.first().id
            return
        }
        val index = currentTabs.indexOfFirst { it.id == tabId }
        val updated = currentTabs.filter { it.id != tabId }
        _tabs.value = updated
        if (_activeTabId.value == tabId) {
            val newActiveIndex = if (index > 0) index - 1 else 0
            _activeTabId.value = updated[newActiveIndex.coerceIn(0, updated.size - 1)].id
        }
    }

    fun switchTab(tabId: String) {
        _activeTabId.value = tabId
    }

    fun updateTabUrl(tabId: String, url: String) {
        _tabs.value = _tabs.value.map { if (it.id == tabId) it.copy(url = url) else it }
    }

    fun updateTabTitle(tabId: String, title: String) {
        _tabs.value = _tabs.value.map { if (it.id == tabId) it.copy(title = title) else it }
    }

    fun updateTabProgress(tabId: String, progress: Int) {
        _tabs.value = _tabs.value.map { if (it.id == tabId) it.copy(progress = progress, isLoading = progress < 100) else it }
    }

    fun updateTabNavState(tabId: String, canGoBack: Boolean, canGoForward: Boolean) {
        _tabs.value = _tabs.value.map { if (it.id == tabId) it.copy(canGoBack = canGoBack, canGoForward = canGoForward) else it }
    }

    fun addBookmark(url: String, title: String) {
        viewModelScope.launch {
            repository.addBookmark(url, title)
        }
    }

    fun removeBookmark(id: Long) {
        viewModelScope.launch {
            repository.removeBookmark(id)
        }
    }

    fun addHistory(url: String, title: String) {
        viewModelScope.launch {
            if (url.isNotBlank() && !url.startsWith("about:")) {
                repository.addHistory(url, title.ifBlank { url })
            }
        }
    }

    fun deleteHistory(id: Long) {
        viewModelScope.launch {
            repository.deleteHistory(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun toggleJavaScript(enabled: Boolean) {
        _isJavaScriptEnabled.value = enabled
    }

    fun toggleDesktopMode(enabled: Boolean) {
        _isDesktopMode.value = enabled
    }

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun toggleFollowSystemFont(enabled: Boolean) {
        _isFollowSystemFont.value = enabled
        prefs.edit().putBoolean("follow_system_font", enabled).apply()
    }

    fun toggleFollowSystemDpi(enabled: Boolean) {
        _isFollowSystemDpi.value = enabled
        prefs.edit().putBoolean("follow_system_dpi", enabled).apply()
    }

    fun setCustomFontSizeSp(sizeSp: Float) {
        _customFontSizeSp.value = sizeSp
        prefs.edit().putFloat("custom_font_size_sp", sizeSp).apply()
    }
}
