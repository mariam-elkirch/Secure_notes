package com.example.securenotes.di

import com.example.securenotes.data.remote.NoteApiService
import com.example.securenotes.domain.repository.NoteRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [AppModule::class]
)
object HiltTestModule {
    
    @Provides
    @Singleton
    fun provideMockNoteRepository(): NoteRepository {
        // Return a mock repository for testing
        return object : NoteRepository {
            override fun getAllNotes() = kotlinx.coroutines.flow.flowOf(emptyList())
            override suspend fun getNoteById(id: Int) = null
            override suspend fun createNote(note: com.example.securenotes.domain.entity.Note) = note
            override suspend fun updateNote(note: com.example.securenotes.domain.entity.Note) = note
            override suspend fun deleteNote(id: Int) = true
        }
    }
}

