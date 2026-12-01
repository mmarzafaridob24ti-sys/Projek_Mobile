package com.example.edho_3tic

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.example.edho_3tic.data.model.Laporan
import com.example.edho_3tic.databinding.ItemAktivitasBinding
import com.google.android.material.snackbar.Snackbar
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Menampilkan Laporan hasil GET. Aksi hapus dan tandai selesai diteruskan ke Fragment,
// karena request Retrofit dijalankan oleh Fragment, bukan adapter
class AktivitasAdapter(
    context: Context,
    private val items: List<Laporan>,
    private val onHapus: (Laporan) -> Unit,
    private val onSelesai: (Laporan) -> Unit
) : ArrayAdapter<Laporan>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = ItemAktivitasBinding.inflate(LayoutInflater.from(context), parent, false)
        val data = items[position]

        binding.ivIcon.setImageResource(ikonUntuk(data.jenis))
        binding.tvJenis.text = data.jenis
        binding.tvLokasi.text = data.lokasi
        binding.tvWaktu.text = formatWaktu(data.createAt)
        binding.tvStatus.text = data.status

        // Catatan hanya tampil jika diisi
        if (data.catatan.isNullOrBlank()) {
            binding.tvCatatan.visibility = View.GONE
        } else {
            binding.tvCatatan.visibility = View.VISIBLE
            binding.tvCatatan.text = data.catatan
        }

        // Selesai = hijau, selain itu = merah
        binding.tvStatus.setTextColor(
            if (data.status == "Selesai") Color.parseColor("#2E9B6B")
            else ContextCompat.getColor(context, R.color.emergency_red)
        )

        // Klik laporan: yang belum selesai bisa ditandai selesai (PATCH),
        // yang sudah selesai hanya menampilkan ringkasan
        binding.root.setOnClickListener {
            if (data.status != "Selesai") {
                AlertDialog.Builder(context)
                    .setTitle("Tandai Selesai")
                    .setMessage("Tandai laporan ${data.jenis} di ${data.lokasi} sebagai selesai?")
                    .setPositiveButton("Ya") { _, _ -> onSelesai(data) }
                    .setNegativeButton("Batal", null)
                    .show()
            } else {
                Snackbar.make(parent, "${data.jenis} di ${data.lokasi}: ${data.status}", Snackbar.LENGTH_SHORT).show()
            }
        }

        // Klik ikon sampah: konfirmasi dulu, baru kirim DELETE
        binding.btnHapus.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus Laporan")
                .setMessage("Yakin ingin menghapus laporan ${data.jenis} ini?")
                .setPositiveButton("Ya") { _, _ -> onHapus(data) }
                .setNegativeButton("Batal", null)
                .show()
        }

        return binding.root
    }

    private fun ikonUntuk(jenis: String): Int = when (jenis) {
        "Darurat Medis" -> R.drawable.ic_heart
        "Kebakaran" -> R.drawable.ic_fire
        "Kriminalitas" -> R.drawable.ic_shield
        else -> R.drawable.ic_warning
    }

    // create_at dari Supabase berupa teks ISO (contoh 2026-11-23T02:00:00+00:00),
    // diubah menjadi tanggal lokal yang mudah dibaca
    private fun formatWaktu(iso: String?): String {
        if (iso.isNullOrBlank()) return "-"
        return try {
            OffsetDateTime.parse(iso)
                .atZoneSameInstant(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")))
        } catch (e: Exception) {
            iso
        }
    }
}