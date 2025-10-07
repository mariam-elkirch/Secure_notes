package com.example.securenotes.di

import android.content.Context
import com.example.securenotes.data.local.NoteDao
import com.example.securenotes.data.local.NoteDatabase
import com.example.securenotes.data.remote.NoteApiService
import com.example.securenotes.data.repository.NoteRepositoryImpl
import com.example.securenotes.domain.repository.NoteRepository
import com.example.securenotes.security.biometric.BiometricManager
import com.example.securenotes.security.encryption.EncryptionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideNoteDatabase(@ApplicationContext context: Context): NoteDatabase {
        return NoteDatabase.getDatabase(context)
    }
    
    @Provides
    @Singleton
    fun provideNoteDao(database: NoteDatabase): NoteDao {
        return database.noteDao()
    }
    
    @Provides
    @Singleton
    fun provideNoteApiService(): NoteApiService {
        return NoteApiService()
    }
    
    @Provides
    @Singleton
    fun provideNoteRepository(
        noteDao: NoteDao,
        apiService: NoteApiService
    ): NoteRepository {
        return NoteRepositoryImpl(noteDao, apiService)
    }
    
    @Provides
    @Singleton
    fun provideEncryptionManager(@ApplicationContext context: Context): EncryptionManager {
        return EncryptionManager(context)
    }
    
    @Provides
    @Singleton
    fun provideBiometricManager(@ApplicationContext context: Context): BiometricManager {
        return BiometricManager(context)
    }
}
