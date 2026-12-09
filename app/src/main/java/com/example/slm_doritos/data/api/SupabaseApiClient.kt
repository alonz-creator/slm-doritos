package com.example.slm_doritos.data.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Pertemuan 12: Retrofit Client Singleton yang terkonfigurasi dengan URL & API Key Supabase
 */
object SupabaseApiClient {

    private const val BASE_URL = "https://tcvramsmvajzgakyvzqw.supabase.co/rest/v1/"
    private const val API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRjdnJhbXNtdmFqemdha3l2enF3Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTU2MTQ2NjIsImV4cCI6MjExMTE5MDY2Mn0.uQcWegg0ZZ1XIc3z2Xcr5QBznWADX8ObKOwhfUhlyz8"

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val original = chain.request()
            val request = original.newBuilder()
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer $API_KEY")
                .header("Accept-Profile", "mobile")
                .header("Content-Profile", "mobile")
                .header("Prefer", "return=representation")
                .method(original.method(), original.body())
                .build()
            chain.proceed(request)
        }
        .build()

    val apiService: SupabaseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApiService::class.java)
    }
}
