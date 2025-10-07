package com.example.securenotes.presentation.viewmodel

import com.example.securenotes.domain.entity.Note

data class NoteState(
    val isLoading: Boolean = false,
    val notes: List<Note> = emptyList(),
    val selectedNote: Note? = null,
    val error: String? = null,
    val isRefreshing: Boolean = false
)

sealed class NoteEvent {
    object LoadNotes : NoteEvent()
    object RefreshNotes : NoteEvent()
    data class SelectNote(val note: Note) : NoteEvent()
    data class CreateNote(val title: String, val content: String) : NoteEvent()
    data class UpdateNote(val note: Note) : NoteEvent()
    data class DeleteNote(val id: Int) : NoteEvent()
    object ClearError : NoteEvent()
    object ClearSelection : NoteEvent()
}

sealed class NoteEffect {
    data class ShowError(val message: String) : NoteEffect()
    data class ShowSuccess(val message: String) : NoteEffect()
    object NavigateBack : NoteEffect()
}
