package com.example.slm_doritos.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.slm_doritos.data.entity.NoteEntity

/**
 * Pertemuan 13: Data Access Object (DAO) untuk query Create, Read, & Delete pada Room Database
 */
@Dao
interface NoteDao {

    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAll(): List<NoteEntity>

    @Insert
    fun insert(note: NoteEntity)

    @Delete
    fun delete(note: NoteEntity)
}
