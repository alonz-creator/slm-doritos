package com.example.slm_doritos.data.model

/**
 * Pertemuan 12: Data class ProductSupabaseModel untuk tabel products (Custom Topik 2) di Supabase
 */
data class ProductSupabaseModel(
    val id: Long? = null,
    val name: String,
    val price: String,
    val image_url: String? = null,
    val created_at: String? = null
)
