package com.example.notesapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notesapp.NotesApplication
import com.example.notesapp.ui.editor.NoteEditorScreen
import com.example.notesapp.ui.list.NotesListScreen

@Composable
fun NotesApp() {
    val application = LocalContext.current.applicationContext as NotesApplication
    val viewModel: NotesViewModel = viewModel(
        factory = NotesViewModel.provideFactory(application.repository)
    )

    var showEditor by rememberSaveable { mutableStateOf(false) }

    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()

    if (showEditor) {
        NoteEditorScreen(
            state = editorState,
            onTitleChange = viewModel::onTitleChange,
            onContentChange = viewModel::onContentChange,
            onSave = viewModel::saveNote,
            onDelete = viewModel::deleteCurrentNote,
            onBack = { showEditor = false }
        )
    } else {
        NotesListScreen(
            notes = notes,
            searchQuery = searchQuery,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onClearSearch = viewModel::clearSearch,
            onNoteClick = { note ->
                viewModel.startEditNote(note)
                showEditor = true
            },
            onCreateNote = {
                viewModel.startNewNote()
                showEditor = true
            },
            onDeleteNote = viewModel::deleteNote
        )
    }
}
