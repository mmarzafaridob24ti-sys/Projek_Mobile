package com.example.edho_3tic.data.model

import com.google.gson.annotations.SerializedName

// Model baris tabel mobile.kontak_darurat
data class KontakDarurat(
    val id: Long,
    val nama: String,
    val nomor: String,
    val hubungan: String,
    val keterangan: String? = null,
    @SerializedName("create_at")
    val createAt: String? = null
)