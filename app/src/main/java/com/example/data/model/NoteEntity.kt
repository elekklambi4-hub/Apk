package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val category: String = "Umum",
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val password: String? = null,
    val colorHex: Long = 0xFF1C1420,
    val imagePaths: String = "",
    val contentBlocks: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
