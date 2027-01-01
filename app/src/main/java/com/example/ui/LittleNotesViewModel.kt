package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookmarkEntity
import com.example.data.local.BookmarkWithDetails
import com.example.data.local.LittleNotesRepository
import com.example.data.local.NotePageEntity
import com.example.data.local.NotebookEntity
import com.example.data.local.NotebookWithMeta
import com.example.data.local.StickyNoteEntity
import com.example.data.preferences.SettingsRepository
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchHit(
    val id: String,
    val type: SearchHitType,
    val notebookId: Long,
    val pageId: Long?,
    val pageIndex: Int?,
    val title: String,
    val subtitle: String,
    val snippet: String,
    val coverColorId: String,
    val stickyColorId: String? = null,
)

enum class SearchHitType { NOTEBOOK, PAGE, STICKY }

class LittleNotesViewModel(
    private val repository: LittleNotesRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val notebooksWithMeta: StateFlow<List<NotebookWithMeta>> = repository.notebooksWithMeta
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarksWithDetails: StateFlow<List<BookmarkWithDetails>> = repository.bookmarksWithDetails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSettings: StateFlow<UserSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<SearchHit>> = combine(
        _searchQuery,
        repository.allNotebooks,
        repository.allPages,
        repository.allStickyNotes,
    ) { query, notebooks, pages, stickies ->
        val q = query.trim()
        if (q.isEmpty()) return@combine emptyList()

        val nbMap = notebooks.associateBy { it.id }
        val pageMap = pages.associateBy { it.id }
        val results = mutableListOf<SearchHit>()

        notebooks.forEach { nb ->
            if (nb.title.contains(q, ignoreCase = true) || nb.subtitle.contains(q, ignoreCase = true)) {
                results.add(
                    SearchHit(
                        id = "nb_${nb.id}",
                        type = SearchHitType.NOTEBOOK,
                        notebookId = nb.id,
                        pageId = null,
                        pageIndex = 0,
                        title = nb.title,
                        subtitle = "Notebook",
                        snippet = nb.subtitle.ifBlank { "Open journal" },
                        coverColorId = nb.coverColorId,
                    )
                )
            }
        }

        pages.forEach { p ->
            val nb = nbMap[p.notebookId] ?: return@forEach
            val matchesTitle = p.title.contains(q, ignoreCase = true)
            val matchesBody = p.content.contains(q, ignoreCase = true)
            val matchesTab = p.tabLabel.contains(q, ignoreCase = true)
            if (matchesTitle || matchesBody || matchesTab) {
                val cleanBody = p.content.replace("**", "").replace("__", "").replace("*", "")
                val snippet = extractSnippet(cleanBody, q)
                results.add(
                    SearchHit(
                        id = "page_${p.id}",
                        type = SearchHitType.PAGE,
                        notebookId = nb.id,
                        pageId = p.id,
                        pageIndex = p.pageIndex,
                        title = p.title.ifBlank { "Page ${p.pageIndex + 1}" },
                        subtitle = "${nb.title} • Page ${p.pageIndex + 1}",
                        snippet = snippet,
                        coverColorId = nb.coverColorId,
                    )
                )
            }
        }

        stickies.forEach { s ->
            if (s.text.contains(q, ignoreCase = true)) {
                val page = pageMap[s.pageId] ?: return@forEach
                val nb = nbMap[page.notebookId] ?: return@forEach
                results.add(
                    SearchHit(
                        id = "sticky_${s.id}",
                        type = SearchHitType.STICKY,
                        notebookId = nb.id,
                        pageId = page.id,
                        pageIndex = page.pageIndex,
                        title = "Sticky Note",
                        subtitle = "${nb.title} • Page ${page.pageIndex + 1}",
                        snippet = s.text.replace("\n", " "),
                        coverColorId = nb.coverColorId,
                        stickyColorId = s.colorId,
                    )
                )
            }
        }
        results
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSeeded = MutableStateFlow(false)
    val isSeeded: StateFlow<Boolean> = _isSeeded.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureStarterDataIfEmpty()
            _isSeeded.value = true
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun observeNotebook(notebookId: Long): Flow<NotebookEntity?> =
        repository.observeNotebook(notebookId)

    fun observePages(notebookId: Long): Flow<List<NotePageEntity>> =
        repository.observePages(notebookId)

    fun observePage(pageId: Long): Flow<NotePageEntity?> =
        repository.observePage(pageId)

    fun observeStickiesForPage(pageId: Long): Flow<List<StickyNoteEntity>> =
        repository.observeStickiesForPage(pageId)

    fun observeAllStickies(): Flow<List<StickyNoteEntity>> = repository.allStickyNotes

    fun observeBookmarksForNotebook(notebookId: Long): Flow<List<BookmarkEntity>> =
        repository.observeBookmarksForNotebook(notebookId)

    fun createNotebook(
        title: String,
        subtitle: String,
        coverColorId: String,
        coverStyle: String,
        paperStyle: String,
        ribbonColorId: String,
        emblemId: String,
        onCreated: (Long) -> Unit = {},
    ) {
        viewModelScope.launch {
            val id = repository.createNotebook(
                title = title,
                subtitle = subtitle,
                coverColorId = coverColorId,
                coverStyle = coverStyle,
                paperStyle = paperStyle,
                ribbonColorId = ribbonColorId,
                emblemId = emblemId,
            )
            _statusMessage.value = "Added \"${title.trim().ifBlank { "Untitled Journal" }}\""
            onCreated(id)
        }
    }

    fun updateNotebook(notebook: NotebookEntity) {
        viewModelScope.launch {
            repository.updateNotebook(notebook)
            _statusMessage.value = "Updated notebook"
        }
    }

    fun deleteNotebook(notebookId: Long, title: String) {
        viewModelScope.launch {
            repository.deleteNotebook(notebookId)
            _statusMessage.value = "Deleted \"$title\""
        }
    }

    fun addPage(notebookId: Long, tabLabel: String = "", tabColorId: String = "", onAdded: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.addPage(notebookId = notebookId, tabLabel = tabLabel, tabColorId = tabColorId)
            onAdded(id)
        }
    }

    fun savePage(page: NotePageEntity) {
        viewModelScope.launch {
            repository.updatePage(page)
        }
    }

    fun deletePage(page: NotePageEntity) {
        viewModelScope.launch {
            repository.deletePage(page)
            _statusMessage.value = "Page removed"
        }
    }

    fun addStickyNote(pageId: Long, text: String, colorId: String, style: String = "tape") {
        viewModelScope.launch {
            repository.addStickyNote(pageId = pageId, text = text, colorId = colorId, style = style)
        }
    }

    fun updateStickyNote(sticky: StickyNoteEntity) {
        viewModelScope.launch {
            repository.updateStickyNote(sticky)
        }
    }

    fun deleteStickyNote(stickyId: Long) {
        viewModelScope.launch {
            repository.deleteStickyNote(stickyId)
        }
    }

    fun toggleBookmark(notebookId: Long, pageId: Long, label: String, colorId: String) {
        viewModelScope.launch {
            val added = repository.toggleBookmark(notebookId, pageId, label, colorId)
            _statusMessage.value = if (added) "Bookmark ribbon added" else "Bookmark removed"
        }
    }

    fun updateBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.updateBookmark(bookmark)
        }
    }

    fun removeBookmark(bookmarkId: Long) {
        viewModelScope.launch {
            repository.removeBookmark(bookmarkId)
            _statusMessage.value = "Bookmark removed"
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { settingsRepository.setFontScale(scale) }
    }

    fun setDefaultPaperStyle(style: String) {
        viewModelScope.launch { settingsRepository.setDefaultPaperStyle(style) }
    }

    fun setEditorFont(font: String) {
        viewModelScope.launch { settingsRepository.setEditorFont(font) }
    }

    fun exportAllData(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportToJson()
            onReady(json)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _statusMessage.value = "All journals cleared"
        }
    }

    fun restoreStarterJournals() {
        viewModelScope.launch {
            repository.resetWithStarterData()
            _statusMessage.value = "Starter journals restored"
        }
    }

    private fun extractSnippet(body: String, query: String): String {
        val idx = body.indexOf(query, ignoreCase = true)
        if (idx == -1) return body.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty().take(90)
        val start = (idx - 28).coerceAtLeast(0)
        val end = (idx + query.length + 52).coerceAtMost(body.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < body.length) "…" else ""
        return prefix + body.substring(start, end).replace("\n", " ").trim() + suffix
    }

    class Factory(
        private val repository: LittleNotesRepository,
        private val settingsRepository: SettingsRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LittleNotesViewModel(repository, settingsRepository) as T
        }
    }
}
