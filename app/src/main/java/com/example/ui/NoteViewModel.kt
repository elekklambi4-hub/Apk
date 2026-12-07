package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.NoteEntity
import com.example.data.preferences.UserDesignPreferences
import com.example.data.repository.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface Screen {
    data object List : Screen
    data class Edit(val noteId: Long?) : Screen
    data object Settings : Screen
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository
    val categories = listOf("Semua", "Penting", "Ide", "Pekerjaan", "Pribadi")

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _currentScreen = MutableStateFlow<Screen>(Screen.List)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _designPreferences = MutableStateFlow(UserDesignPreferences())
    val designPreferences: StateFlow<UserDesignPreferences> = _designPreferences.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = NoteRepository(database.noteDao())
        viewModelScope.launch {
            database.noteDao().deleteNotesByTitles(
                listOf(
                    "Selamat Datang di Catatan Pribadi",
                    "Ide Kreatif & Cerita Fantasi",
                    "Daftar Tugas Harian",
                    "Catatan Rahasia Berpassword"
                )
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allNotes: StateFlow<List<NoteEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.allNotes
            } else {
                repository.searchNotes(query.trim())
            }
        }
        .combine(_selectedCategory) { notes, category ->
            if (category == "Semua") {
                notes
            } else {
                notes.filter { it.category.equals(category, ignoreCase = true) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun navigateToCreateNote() {
        _currentScreen.value = Screen.Edit(noteId = null)
    }

    fun navigateToEditNote(noteId: Long) {
        _currentScreen.value = Screen.Edit(noteId = noteId)
    }

    fun navigateToSettings() {
        _currentScreen.value = Screen.Settings
    }

    fun navigateBackToList() {
        _currentScreen.value = Screen.List
    }

    fun updatePreferences(transform: (UserDesignPreferences) -> UserDesignPreferences) {
        _designPreferences.value = transform(_designPreferences.value)
    }

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            val pathsToDelete = buildSet {
                addAll(com.example.data.media.NoteMediaHelper.decodeImagePaths(note.imagePaths))
                com.example.data.media.NoteMediaHelper.decodeMediaBlocks(
                    contentBlocksRaw = note.contentBlocks,
                    legacyContent = note.content,
                    legacyImagePathsRaw = note.imagePaths
                ).forEach { add(it.imagePath) }
            }
            pathsToDelete.forEach {
                com.example.data.media.NoteMediaHelper.deleteImageFile(it)
            }
            repository.deleteNote(note)
        }
    }

    suspend fun getNoteById(id: Long): NoteEntity? {
        return repository.getNoteByIdSync(id)
    }

    fun saveNote(
        id: Long?,
        title: String,
        content: String,
        category: String,
        isPinned: Boolean,
        isLocked: Boolean,
        password: String?,
        colorHex: Long,
        imagePaths: List<String> = emptyList(),
        leadingText: String = "",
        mediaBlocks: List<com.example.data.media.NoteMediaBlock> = emptyList(),
        stayInEdit: Boolean = false,
        onComplete: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cleanTitle = if (title.isBlank()) "Tanpa Judul" else title.trim()
            val cleanBlocks = mediaBlocks.take(com.example.data.media.NoteMediaHelper.MAX_NOTE_IMAGES)
            val resolvedPaths = if (cleanBlocks.isNotEmpty()) {
                cleanBlocks.map { it.imagePath }
            } else {
                imagePaths.take(com.example.data.media.NoteMediaHelper.MAX_NOTE_IMAGES)
            }
            val cleanContent = if (cleanBlocks.isNotEmpty()) {
                com.example.data.media.NoteMediaHelper.combineDocumentText(leadingText, cleanBlocks)
            } else {
                leadingText.ifBlank { content }.trim()
            }
            val encodedImages = com.example.data.media.NoteMediaHelper.encodeImagePaths(resolvedPaths)
            val encodedBlocks = com.example.data.media.NoteMediaHelper.encodeMediaDocument(leadingText, cleanBlocks)

            val savedId: Long = if (id == null || id == 0L) {
                repository.insertNote(
                    NoteEntity(
                        title = cleanTitle,
                        content = cleanContent,
                        category = category,
                        isPinned = isPinned,
                        isLocked = isLocked,
                        password = password,
                        colorHex = colorHex,
                        imagePaths = encodedImages,
                        contentBlocks = encodedBlocks,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            } else {
                val existing = repository.getNoteByIdSync(id)
                val createdAt = existing?.createdAt ?: now
                repository.updateNote(
                    NoteEntity(
                        id = id,
                        title = cleanTitle,
                        content = cleanContent,
                        category = category,
                        isPinned = isPinned,
                        isLocked = isLocked,
                        password = password,
                        colorHex = colorHex,
                        imagePaths = encodedImages,
                        contentBlocks = encodedBlocks,
                        createdAt = createdAt,
                        updatedAt = now
                    )
                )
                id
            }

            if (stayInEdit) {
                _currentScreen.value = Screen.Edit(noteId = savedId)
            } else {
                _currentScreen.value = Screen.List
            }
            onComplete(savedId)
        }
    }
}
