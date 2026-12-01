package com.example.edho_3tic.data.api

import com.example.edho_3tic.data.model.Laporan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

// Empat operasi REST untuk tabel laporan
interface LaporanApiService {

    // GET (Read): Accept-Profile memilih schema mobile
    @Headers("Accept-Profile: mobile")
    @GET("laporan")
    suspend fun getLaporan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Laporan>

    // POST (Create): Prefer return=representation membuat server mengembalikan baris baru
    // (termasuk id), jadi hasilnya berupa daftar berisi satu Laporan
    @Headers("Content-Profile: mobile", "Prefer: return=representation")
    @POST("laporan")
    suspend fun addLaporan(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<List<Laporan>>

    // PATCH (Update): idFilter berisi "eq.5" sehingga URL menjadi ?id=eq.5
    @Headers("Content-Profile: mobile")
    @PATCH("laporan")
    suspend fun editLaporan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // DELETE (Delete): hapus baris sesuai filter id
    @Headers("Content-Profile: mobile")
    @DELETE("laporan")
    suspend fun deleteLaporan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}