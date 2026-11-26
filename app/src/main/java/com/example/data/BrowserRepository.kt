package com.example.data

import kotlinx.coroutines.flow.Flow

class BrowserRepository(private val dao: BrowserDao) {
    val allBookmarks: Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
    val allHistory: Flow<List<HistoryEntity>> = dao.getAllHistory()

    suspend fun addBookmark(url: String, title: String) {
        dao.insertBookmark(BookmarkEntity(url = url, title = title))
    }

    suspend fun removeBookmark(id: Long) {
        dao.deleteBookmarkById(id)
    }

    fun isBookmarked(url: String): Flow<Boolean> = dao.isBookmarked(url)

    suspend fun addHistory(url: String, title: String) {
        dao.insertHistory(HistoryEntity(url = url, title = title))
    }

    suspend fun deleteHistory(id: Long) {
        dao.deleteHistoryById(id)
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }
}
