package com.example.slm_doritos.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Pertemuan 13: Entity Class yang merepresentasikan tabel "notes" di database SQLite lokal
 */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: Long
)
