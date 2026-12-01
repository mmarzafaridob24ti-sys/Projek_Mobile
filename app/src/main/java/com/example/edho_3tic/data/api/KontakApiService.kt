package com.example.edho_3tic.data.api

import com.example.edho_3tic.data.model.KontakDarurat
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

// Empat operasi REST untuk tabel kontak_darurat
interface KontakApiService {

    @Headers("Accept-Profile: mobile")
    @GET("kontak_darurat")
    suspend fun getKontak(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<KontakDarurat>

    @Headers("Content-Profile: mobile")
    @POST("kontak_darurat")
    suspend fun addKontak(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("kontak_darurat")
    suspend fun editKontak(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("kontak_darurat")
    suspend fun deleteKontak(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}