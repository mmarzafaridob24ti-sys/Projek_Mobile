package com.example.edho_3tic

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.edho_3tic.data.api.RetrofitClient
import com.example.edho_3tic.data.model.KontakDarurat
import com.example.edho_3tic.databinding.ActivityKontakDaruratBinding
import kotlinx.coroutines.launch

// Halaman daftar kontak darurat. Data diambil dari tabel mobile.kontak_darurat lewat Retrofit
class KontakDaruratActivity : AppCompatActivity() {
    private lateinit var binding: ActivityKontakDaruratBinding
    private lateinit var adapter: KontakAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKontakDaruratBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.headerArea.setPadding(0, bars.top, 0, 0)
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        // Tombol kembali di toolbar
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Adapter + tiga aksi ikon
        adapter = KontakAdapter(
            onCall = { kontak ->
                // Buka dialer dengan nomor kontak (tanpa izin khusus)
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(kontak.nomor))))
            },
            onEdit = { kontak -> bukaForm(kontak) },
            onDelete = { kontak -> konfirmasiHapus(kontak) }
        )
        binding.rvKontak.layoutManager = LinearLayoutManager(this)
        binding.rvKontak.adapter = adapter

        // FAB: buka form kosong (mode tambah)
        binding.fabTambahKontak.setOnClickListener { bukaForm() }
    }

    // Muat ulang saat kembali dari form
    override fun onResume() {
        super.onResume()
        muatKontak()
    }

    // Jika kontak != null, form dibuka dalam mode edit dan membawa data lama
    private fun bukaForm(kontak: KontakDarurat? = null) {
        val intent = Intent(this, KontakFormActivity::class.java)
        if (kontak != null) {
            intent.putExtra("id", kontak.id)
            intent.putExtra("nama", kontak.nama)
            intent.putExtra("nomor", kontak.nomor)
            intent.putExtra("hubungan", kontak.hubungan)
            intent.putExtra("keterangan", kontak.keterangan ?: "")
        }
        startActivity(intent)
    }

    // GET: ambil semua kontak dari Supabase
    private fun muatKontak() {
        lifecycleScope.launch {
            try {
                val daftar = RetrofitClient.kontakService.getKontak(RetrofitClient.API_KEY)
                adapter.updateData(daftar)
                if (daftar.isEmpty()) {
                    tampilPesan("Belum ada kontak darurat.\nTekan tombol + untuk menambah.")
                } else {
                    tampilPesan(null)
                }
            } catch (e: Exception) {
                Toast.makeText(this@KontakDaruratActivity, "Gagal memuat kontak", Toast.LENGTH_SHORT).show()
                if (adapter.itemCount == 0) {
                    tampilPesan("Gagal memuat kontak.\nPeriksa koneksi internet.")
                }
            }
        }
    }

    // DELETE: konfirmasi dulu, baru kirim request
    private fun konfirmasiHapus(kontak: KontakDarurat) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kontak")
            .setMessage("Hapus kontak '${kontak.nama}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.kontakService.deleteKontak(
                            RetrofitClient.API_KEY, "eq.${kontak.id}"
                        )
                        if (response.isSuccessful) muatKontak()
                        else Toast.makeText(this@KontakDaruratActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@KontakDaruratActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    // pesan null = sembunyikan teks
    private fun tampilPesan(pesan: String?) {
        if (pesan == null) {
            binding.tvKosong.visibility = View.GONE
        } else {
            binding.tvKosong.visibility = View.VISIBLE
            binding.tvKosong.text = pesan
        }
    }
}