package com.example.securenotes.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.securenotes.domain.entity.Note

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long
)

fun NoteEntity.toDomain(): Note {
    return Note(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Note.toEntity(): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
