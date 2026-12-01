package com.example.edho_3tic

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.edho_3tic.data.api.RetrofitClient
import com.example.edho_3tic.databinding.ActivityKontakFormBinding
import kotlinx.coroutines.launch

// Form tambah dan edit kontak. Tidak ada id di Intent = POST, ada id = PATCH
class KontakFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityKontakFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.headerArea.setPadding(0, bars.top, 0, 0)
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        // hasExtra("id") menentukan mode edit
        val isEdit = intent.hasExtra("id")
        val kontakId = intent.getLongExtra("id", 0)

        binding.toolbar.title = if (isEdit) "Edit Kontak" else "Tambah Kontak"
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSimpanKontak.text = if (isEdit) "Update" else "Simpan"

        // Mode edit: isi form dengan data lama
        if (isEdit) {
            binding.etNama.setText(intent.getStringExtra("nama"))
            binding.etNomor.setText(intent.getStringExtra("nomor"))
            binding.etHubungan.setText(intent.getStringExtra("hubungan"))
            binding.etKeterangan.setText(intent.getStringExtra("keterangan"))
        }

        binding.btnSimpanKontak.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val nomor = binding.etNomor.text.toString().trim()
            val hubungan = binding.etHubungan.text.toString().trim()
            val keterangan = binding.etKeterangan.text.toString().trim()

            // Nama, nomor, dan hubungan wajib diisi
            if (nama.isBlank() || nomor.isBlank() || hubungan.isBlank()) {
                Toast.makeText(this, "Isi nama, nomor, dan hubungan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Kunci Map = nama kolom di tabel mobile.kontak_darurat
            val data = mapOf(
                "nama" to nama,
                "nomor" to nomor,
                "hubungan" to hubungan,
                "keterangan" to keterangan
            )

            binding.btnSimpanKontak.isEnabled = false
            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.kontakService
                    val response = if (isEdit) {
                        api.editKontak(RetrofitClient.API_KEY, "eq.$kontakId", data)   // PATCH
                    } else {
                        api.addKontak(RetrofitClient.API_KEY, data)                     // POST
                    }

                    if (response.isSuccessful) {
                        finish()
                    } else {
                        Toast.makeText(
                            this@KontakFormActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@KontakFormActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
                binding.btnSimpanKontak.isEnabled = true
            }
        }
    }
}