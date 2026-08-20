package com.example.notesapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.Note
import com.example.notesapp.data.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EditorState(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val createdAt: Long = 0L,
    val isExisting: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val notes: StateFlow<List<Note>> = _searchQuery
        .flatMapLatest { query ->
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                repository.getAllNotes()
            } else {
                repository.searchNotes(trimmed)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _editorState = MutableStateFlow(EditorState())
    val editorState: StateFlow<EditorState> = _editorState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    fun startNewNote() {
        _editorState.value = EditorState()
    }

    fun startEditNote(note: Note) {
        _editorState.value = EditorState(
            id = note.id,
            title = note.title,
            content = note.content,
            createdAt = note.createdAt,
            isExisting = true
        )
    }

    fun onTitleChange(title: String) {
        _editorState.value = _editorState.value.copy(title = title)
    }

    fun onContentChange(content: String) {
        _editorState.value = _editorState.value.copy(content = content)
    }

    fun saveNote() {
        val state = _editorState.value
        val title = state.title.trim()
        val content = state.content.trim()
        if (title.isEmpty() && content.isEmpty()) return

        val now = System.currentTimeMillis()
        val finalTitle = title.ifEmpty { "Untitled" }

        viewModelScope.launch {
            if (state.isExisting) {
                repository.update(
                    Note(
                        id = state.id,
                        title = finalTitle,
                        content = content,
                        createdAt = state.createdAt,
                        updatedAt = now
                    )
                )
            } else {
                repository.insert(
                    Note(
                        title = finalTitle,
                        content = content,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.delete(note)
        }
    }

    fun deleteCurrentNote() {
        val state = _editorState.value
        if (!state.isExisting) return
        viewModelScope.launch {
            repository.delete(
                Note(
                    id = state.id,
                    title = state.title,
                    content = state.content,
                    createdAt = state.createdAt,
                    updatedAt = state.createdAt
                )
            )
        }
    }

    companion object {
        fun provideFactory(repository: NoteRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return NotesViewModel(repository) as T
                }
            }
    }
}
