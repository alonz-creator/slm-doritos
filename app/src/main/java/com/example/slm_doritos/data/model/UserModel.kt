package com.example.slm_doritos.data.model

/**
 * Pertemuan 12: Data class UserModel untuk tabel users di Supabase
 */
data class UserModel(
    val id: Long? = null,
    val username: String,
    val email: String,
    val password: String,
    val created_at: String? = null
)
