package com.example.notepad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notepad.ui.NoteViewModel
import com.example.notepad.ui.screens.NoteEditorScreen
import com.example.notepad.ui.screens.NoteListScreen
import com.example.notepad.ui.theme.NotePadTheme

private enum class Screen {
    List,
    Editor
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotePadTheme {
                NotePadApp()
            }
        }
    }
}

@Composable
private fun NotePadApp(viewModel: NoteViewModel = viewModel()) {
    var currentScreen by remember { mutableStateOf(Screen.List) }
    val notes by viewModel.notes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val editorState by viewModel.editorState.collectAsState()

    when (currentScreen) {
        Screen.List -> {
            NoteListScreen(
                notes = notes,
                searchQuery = searchQuery,
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onAddNoteClick = {
                    viewModel.startNewNote()
                    currentScreen = Screen.Editor
                },
                onNoteClick = { noteId ->
                    viewModel.loadNote(noteId)
                    currentScreen = Screen.Editor
                },
                onTogglePin = viewModel::togglePinNote,
                onDeleteNote = viewModel::deleteNote
            )
        }

        Screen.Editor -> {
            NoteEditorScreen(
                state = editorState,
                onTitleChange = viewModel::updateTitle,
                onContentChange = viewModel::updateContent,
                onTogglePin = viewModel::toggleEditorPin,
                onColorSelect = viewModel::updateColorIndex,
                onSaveAndBack = {
                    viewModel.saveCurrentNote()
                    currentScreen = Screen.List
                }
            )
        }
    }
}
