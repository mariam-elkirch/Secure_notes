package com.example.securenotes.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.securenotes.domain.entity.Note
import com.example.securenotes.presentation.ui.components.ErrorMessage
import com.example.securenotes.presentation.ui.components.LoadingIndicator
import com.example.securenotes.presentation.ui.components.NoteCard
import com.example.securenotes.presentation.ui.theme.SecureNotesTheme
import com.example.securenotes.presentation.viewmodel.NoteEvent
import com.example.securenotes.presentation.viewmodel.NoteState
import com.example.securenotes.presentation.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    state: NoteState,
    onEvent: (NoteEvent) -> Unit,
    onNavigateToAddNote: () -> Unit,
    onNavigateToNoteDetail: (Note) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Secure Notes",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(
                        onClick = { onEvent(NoteEvent.RefreshNotes) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Notes"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddNote
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Note"
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading && state.notes.isEmpty() -> {
                    LoadingIndicator(
                        message = "Loading your notes..."
                    )
                }
                
                state.error != null -> {
                    ErrorMessage(
                        message = state.error,
                        onRetry = { onEvent(NoteEvent.LoadNotes) }
                    )
                }
                
                state.notes.isEmpty() -> {
                    EmptyNotesView(
                        onAddNote = onNavigateToAddNote
                    )
                }
                
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(state.notes) { note ->
                            NoteCard(
                                note = note,
                                onNoteClick = onNavigateToNoteDetail,
                                onEditClick = onNavigateToNoteDetail,
                                onDeleteClick = { noteToDelete ->
                                    onEvent(NoteEvent.DeleteNote(noteToDelete.id))
                                }
                            )
                        }
                    }
                }
            }
            
            // Show loading overlay when refreshing
            if (state.isRefreshing) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun EmptyNotesView(
    onAddNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No notes yet",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Create your first secure note to get started",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onAddNote
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create Note")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotesListScreenPreview() {
    SecureNotesTheme {
        NotesListScreen(
            state = NoteState(
                isLoading = false,
                notes = listOf(
                    Note(
                        id = 1,
                        title = "Shopping List",
                        content = "Buy milk, eggs, and bread",
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    ),
                    Note(
                        id = 2,
                        title = "Meeting Notes",
                        content = "Discuss project timeline",
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            ),
            onEvent = {},
            onNavigateToAddNote = {},
            onNavigateToNoteDetail = {}
        )
    }
}
