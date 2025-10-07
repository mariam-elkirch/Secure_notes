package com.example.securenotes.data.remote

import com.example.securenotes.domain.entity.Note
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import timber.log.Timber

class NoteApiService {
    
    private val client = ApiClient.client
    
    suspend fun getAllNotes(): List<Note> {
        return try {
            Timber.d("Fetching all notes from API")
            client.get("/notes").body<List<Note>>()
        } catch (e: Exception) {
            Timber.e(e, "Error fetching notes from API")
            throw e
        }
    }
    
    suspend fun createNote(note: Note): Note {
        return try {
            Timber.d("Creating new note: ${note.title}")
            client.post("/notes") {
                setBody(note)
            }.body<Note>()
        } catch (e: Exception) {
            Timber.e(e, "Error creating note: ${note.title}")
            throw e
        }
    }
    
    suspend fun updateNote(note: Note): Note {
        return try {
            Timber.d("Updating note with id: ${note.id}")
            client.put("/notes/${note.id}") {
                setBody(note)
            }.body<Note>()
        } catch (e: Exception) {
            Timber.e(e, "Error updating note with id: ${note.id}")
            throw e
        }
    }
    
    suspend fun deleteNote(id: Int): Boolean {
        return try {
            Timber.d("Deleting note with id: $id")
            client.delete("/notes/$id").status == HttpStatusCode.OK
        } catch (e: Exception) {
            Timber.e(e, "Error deleting note with id: $id")
            throw e
        }
    }
}
