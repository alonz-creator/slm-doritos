package com.example.slm_doritos.data.api

import com.example.slm_doritos.data.model.BookingModel
import com.example.slm_doritos.data.model.ProductSupabaseModel
import com.example.slm_doritos.data.model.UserModel
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Pertemuan 12: Interface Retrofit untuk komunikasi REST API Supabase
 */
interface SupabaseApiService {

    // === USERS TABLE (Register & Login) ===
    @POST("users")
    suspend fun registerUser(
        @Body user: UserModel
    ): List<UserModel>

    @GET("users")
    suspend fun getUsers(
        @Query("email") emailEq: String
    ): List<UserModel>

    // === BOOKINGS TABLE (Custom Topik 1 - CRUD) ===
    @GET("bookings")
    suspend fun getBookings(
        @Query("order") order: String = "id.desc"
    ): List<BookingModel>

    @POST("bookings")
    suspend fun createBooking(
        @Body booking: BookingModel
    ): List<BookingModel>

    @PATCH("bookings")
    suspend fun updateBooking(
        @Query("id") idEq: String, // format: "eq.1"
        @Body booking: BookingModel
    )

    @DELETE("bookings")
    suspend fun deleteBooking(
        @Query("id") idEq: String // format: "eq.1"
    )

    // === PRODUCTS TABLE (Custom Topik 2 - CRUD) ===
    @GET("products")
    suspend fun getProducts(
        @Query("order") order: String = "id.asc"
    ): List<ProductSupabaseModel>

    @POST("products")
    suspend fun createProduct(
        @Body product: ProductSupabaseModel
    ): List<ProductSupabaseModel>

    @PATCH("products")
    suspend fun updateProduct(
        @Query("id") idEq: String, // format: "eq.1"
        @Body product: ProductSupabaseModel
    )

    @DELETE("products")
    suspend fun deleteProduct(
        @Query("id") idEq: String // format: "eq.1"
    )
}
