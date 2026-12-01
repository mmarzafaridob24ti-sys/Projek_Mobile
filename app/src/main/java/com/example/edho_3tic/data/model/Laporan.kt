package com.example.edho_3tic.data.model

import com.google.gson.annotations.SerializedName

// Model baris tabel mobile.laporan. Nama properti sama dengan nama kolom JSON
data class Laporan(
    val id: Long,
    val jenis: String,
    val lokasi: String,
    val catatan: String? = null,          // kolom boleh kosong, jadi dibuat nullable
    val status: String,
    @SerializedName("create_at")          // menghubungkan kolom create_at dengan createAt
    val createAt: String? = null
)