package com.example.securenotes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securenotes.domain.entity.Note
import com.example.securenotes.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {
    
    private val _state = MutableStateFlow(NoteState())
    val state: StateFlow<NoteState> = _state.asStateFlow()
    
    private val _effects = Channel<NoteEffect>()
    val effects: Flow<NoteEffect> = _effects.receiveAsFlow()
    
    private val _events = MutableSharedFlow<NoteEvent>()
    
    init {
        handleEvents()
        loadNotes()
    }
    
    private fun handleEvents() {
        viewModelScope.launch {
            _events.collect { event ->
                when (event) {
                    is NoteEvent.LoadNotes -> loadNotes()
                    is NoteEvent.RefreshNotes -> refreshNotes()
                    is NoteEvent.SelectNote -> selectNote(event.note)
                    is NoteEvent.CreateNote -> createNote(event.title, event.content)
                    is NoteEvent.UpdateNote -> updateNote(event.note)
                    is NoteEvent.DeleteNote -> deleteNote(event.id)
                    is NoteEvent.ClearError -> clearError()
                    is NoteEvent.ClearSelection -> clearSelection()
                }
            }
        }
    }
    
    fun sendEvent(event: NoteEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }
    
    private fun loadNotes() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                noteRepository.getAllNotes().collect { notes ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        notes = notes,
                        error = null
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading notes")
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to load notes: ${e.message}"
                )
                _effects.send(NoteEffect.ShowError("Failed to load notes"))
            }
        }
    }
    
    private fun refreshNotes() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isRefreshing = true, error = null)
            
            try {
                if (noteRepository is com.example.securenotes.data.repository.NoteRepositoryImpl) {
                    noteRepository.syncNotesFromServer()
                }
                _state.value = _state.value.copy(isRefreshing = false)
                _effects.send(NoteEffect.ShowSuccess("Notes refreshed successfully"))
            } catch (e: Exception) {
                Timber.e(e, "Error refreshing notes")
                _state.value = _state.value.copy(
                    isRefreshing = false,
                    error = "Failed to refresh notes: ${e.message}"
                )
                _effects.send(NoteEffect.ShowError("Failed to refresh notes"))
            }
        }
    }
    
    private fun selectNote(note: Note) {
        _state.value = _state.value.copy(selectedNote = note)
    }
    
    private fun createNote(title: String, content: String) {
        viewModelScope.launch {
            try {
                val newNote = Note(
                    id = 0, // Will be assigned by server
                    title = title,
                    content = content
                )
                noteRepository.createNote(newNote)
                _effects.send(NoteEffect.ShowSuccess("Note created successfully"))
            } catch (e: Exception) {
                Timber.e(e, "Error creating note")
                _effects.send(NoteEffect.ShowError("Failed to create note: ${e.message}"))
            }
        }
    }
    
    private fun updateNote(note: Note) {
        viewModelScope.launch {
            try {
                noteRepository.updateNote(note)
                _effects.send(NoteEffect.ShowSuccess("Note updated successfully"))
            } catch (e: Exception) {
                Timber.e(e, "Error updating note")
                _effects.send(NoteEffect.ShowError("Failed to update note: ${e.message}"))
            }
        }
    }
    
    private fun deleteNote(id: Int) {
        viewModelScope.launch {
            try {
                noteRepository.deleteNote(id)
                _effects.send(NoteEffect.ShowSuccess("Note deleted successfully"))
            } catch (e: Exception) {
                Timber.e(e, "Error deleting note")
                _effects.send(NoteEffect.ShowError("Failed to delete note: ${e.message}"))
            }
        }
    }
    
    private fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
    
    private fun clearSelection() {
        _state.value = _state.value.copy(selectedNote = null)
    }
}
