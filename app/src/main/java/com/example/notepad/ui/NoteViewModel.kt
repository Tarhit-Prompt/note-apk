package com.example.notepad.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notepad.data.NoteDatabase
import com.example.notepad.data.NoteEntity
import com.example.notepad.data.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EditorUiState(
    val noteId: Long? = null,
    val title: String = "",
    val content: String = "",
    val isPinned: Boolean = false,
    val colorIndex: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val notes: StateFlow<List<NoteEntity>>

    private val _editorState = MutableStateFlow(EditorUiState())
    val editorState: StateFlow<EditorUiState> = _editorState.asStateFlow()

    init {
        val dao = NoteDatabase.getInstance(application).noteDao()
        repository = NoteRepository(dao)
        notes = _searchQuery
            .flatMapLatest { query -> repository.searchNotes(query) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun startNewNote() {
        _editorState.value = EditorUiState()
    }

    fun loadNote(noteId: Long) {
        viewModelScope.launch {
            val existing = repository.getNoteById(noteId)
            if (existing != null) {
                _editorState.value = EditorUiState(
                    noteId = existing.id,
                    title = existing.title,
                    content = existing.content,
                    isPinned = existing.isPinned,
                    colorIndex = existing.colorIndex
                )
            } else {
                startNewNote()
            }
        }
    }

    fun updateTitle(title: String) {
        _editorState.value = _editorState.value.copy(title = title)
    }

    fun updateContent(content: String) {
        _editorState.value = _editorState.value.copy(content = content)
    }

    fun toggleEditorPin() {
        _editorState.value = _editorState.value.copy(isPinned = !_editorState.value.isPinned)
    }

    fun updateColorIndex(index: Int) {
        _editorState.value = _editorState.value.copy(colorIndex = index)
    }

    fun saveCurrentNote() {
        val current = _editorState.value
        viewModelScope.launch {
            repository.saveNote(
                id = current.noteId,
                title = current.title,
                content = current.content,
                isPinned = current.isPinned,
                colorIndex = current.colorIndex
            )
        }
    }

    fun togglePinNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.togglePin(note)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }
}
