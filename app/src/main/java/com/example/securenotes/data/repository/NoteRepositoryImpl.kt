package com.example.securenotes.data.repository

import com.example.securenotes.data.local.NoteDao
import com.example.securenotes.data.local.toDomain
import com.example.securenotes.data.local.toEntity
import com.example.securenotes.data.remote.NoteApiService
import com.example.securenotes.domain.entity.Note
import com.example.securenotes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber

class NoteRepositoryImpl(
    private val noteDao: NoteDao,
    private val apiService: NoteApiService
) : NoteRepository {
    
    override fun getAllNotes(): Flow<List<Note>> {
        return noteDao.getAllNotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getNoteById(id: Int): Note? {
        return noteDao.getNoteById(id)?.toDomain()
    }
    
    override suspend fun createNote(note: Note): Note {
        return try {
            // Create on server first
            val createdNote = apiService.createNote(note)
            // Save to local database
            noteDao.insertNote(createdNote.toEntity())
            Timber.d("Note created successfully: ${createdNote.title}")
            createdNote
        } catch (e: Exception) {
            Timber.e(e, "Failed to create note: ${note.title}")
            throw e
        }
    }
    
    override suspend fun updateNote(note: Note): Note {
        return try {
            // Update on server first
            val updatedNote = apiService.updateNote(note)
            // Update local database
            noteDao.updateNote(updatedNote.toEntity())
            Timber.d("Note updated successfully: ${updatedNote.title}")
            updatedNote
        } catch (e: Exception) {
            Timber.e(e, "Failed to update note: ${note.title}")
            throw e
        }
    }
    
    override suspend fun deleteNote(id: Int): Boolean {
        return try {
            // Delete from server first
            val success = apiService.deleteNote(id)
            if (success) {
                // Delete from local database
                noteDao.deleteNoteById(id)
                Timber.d("Note deleted successfully: $id")
            }
            success
        } catch (e: Exception) {
            Timber.e(e, "Failed to delete note: $id")
            throw e
        }
    }
    
    // Additional method to sync data from server
    suspend fun syncNotesFromServer() {
        try {
            val serverNotes = apiService.getAllNotes()
            // Clear local data and insert fresh data
            noteDao.deleteAllNotes()
            serverNotes.forEach { note ->
                noteDao.insertNote(note.toEntity())
            }
            Timber.d("Notes synced from server successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync notes from server")
            throw e
        }
    }
}
