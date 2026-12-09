package com.example.slm_doritos.data.model

/**
 * Pertemuan 12: Data class BookingModel untuk tabel bookings (Custom Topik 1) di Supabase
 */
data class BookingModel(
    val id: Long? = null,
    val user_email: String,
    val service_name: String,
    val notes: String? = null,
    val status: String? = "To Do",
    val created_at: String? = null
)
