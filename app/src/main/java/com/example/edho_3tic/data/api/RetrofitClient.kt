package com.example.edho_3tic.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Satu objek Retrofit dipakai bersama oleh kedua service
object RetrofitClient {
    // GANTI dengan API URL dan publishable key project Supabase milikmu.
    // BASE_URL harus diakhiri garis miring. Jangan pakai secret key / service_role
    const val BASE_URL = "https://qnxppqaeoyqoygzvbpvo.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_jHvWvZNmbvC9Qug2WvAHJA_h_u2TYIo"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON <-> objek Kotlin
            .build()
    }

    val laporanService: LaporanApiService by lazy {
        retrofit.create(LaporanApiService::class.java)
    }

    val kontakService: KontakApiService by lazy {
        retrofit.create(KontakApiService::class.java)
    }
}