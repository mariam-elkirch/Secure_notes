package com.example.securenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.securenotes.presentation.ui.screens.NoteDetailScreen
import com.example.securenotes.presentation.ui.screens.NotesListScreen
import com.example.securenotes.presentation.ui.theme.SecureNotesTheme
import com.example.securenotes.presentation.viewmodel.NoteEvent
import com.example.securenotes.presentation.viewmodel.NoteState
import com.example.securenotes.presentation.viewmodel.NoteViewModel
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SecureNotesTheme {
                SecureNotesApp()
            }
        }
    }
}

@Composable
fun SecureNotesApp(
    viewModel: NoteViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val navController = rememberNavController()
    
    // Handle navigation effects
    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is com.example.securenotes.presentation.viewmodel.NoteEffect.NavigateBack -> {
                    navController.popBackStack()
                }
                is com.example.securenotes.presentation.viewmodel.NoteEffect.ShowError -> {
                    // Show error snackbar or toast
                }
                is com.example.securenotes.presentation.viewmodel.NoteEffect.ShowSuccess -> {
                    // Show success message
                }
            }
        }
    }
    
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "notes_list",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("notes_list") {
                NotesListScreen(
                    state = state,
                    onEvent = viewModel::sendEvent,
                    onNavigateToAddNote = {
                        navController.navigate("note_detail/new")
                    },
                    onNavigateToNoteDetail = { note ->
                        navController.navigate("note_detail/${note.id}")
                    }
                )
            }
            
            composable("note_detail/new") {
                NoteDetailScreen(
                    note = null,
                    isEditing = true,
                    onBackClick = { navController.popBackStack() },
                    onSaveClick = { title, content ->
                        viewModel.sendEvent(NoteEvent.CreateNote(title, content))
                        navController.popBackStack()
                    },
                    onEditClick = { /* Not applicable for new note */ }
                )
            }
            
            composable("note_detail/{noteId}") { backStackEntry ->
                val noteId = backStackEntry.arguments?.getString("noteId")?.toIntOrNull()
                val note = state.notes.find { it.id == noteId }
                
                NoteDetailScreen(
                    note = note,
                    isEditing = false,
                    onBackClick = { navController.popBackStack() },
                    onSaveClick = { title, content ->
                        note?.let { 
                            val updatedNote = it.copy(title = title, content = content)
                            viewModel.sendEvent(NoteEvent.UpdateNote(updatedNote))
                        }
                        navController.popBackStack()
                    },
                    onEditClick = {
                        navController.navigate("note_detail/${noteId}/edit")
                    }
                )
            }
            
            composable("note_detail/{noteId}/edit") { backStackEntry ->
                val noteId = backStackEntry.arguments?.getString("noteId")?.toIntOrNull()
                val note = state.notes.find { it.id == noteId }
                
                NoteDetailScreen(
                    note = note,
                    isEditing = true,
                    onBackClick = { navController.popBackStack() },
                    onSaveClick = { title, content ->
                        note?.let { 
                            val updatedNote = it.copy(title = title, content = content)
                            viewModel.sendEvent(NoteEvent.UpdateNote(updatedNote))
                        }
                        navController.popBackStack()
                    },
                    onEditClick = { /* Already in edit mode */ }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SecureNotesAppPreview() {
    SecureNotesTheme {
        // Preview with mock state
    }
}