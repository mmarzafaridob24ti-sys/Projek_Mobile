package com.example.edho_3tic

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.edho_3tic.data.model.KontakDarurat
import com.example.edho_3tic.databinding.ItemKontakBinding

// Adapter RecyclerView kontak. Aksi ikon diteruskan lewat callback ke Activity,
// adapter tidak menjalankan request Retrofit sendiri
class KontakAdapter(
    private val onCall: (KontakDarurat) -> Unit,
    private val onEdit: (KontakDarurat) -> Unit,
    private val onDelete: (KontakDarurat) -> Unit
) : RecyclerView.Adapter<KontakAdapter.KontakViewHolder>() {

    private val daftar = mutableListOf<KontakDarurat>()

    // ViewHolder: menyimpan binding satu kartu
    class KontakViewHolder(val binding: ItemKontakBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KontakViewHolder {
        val binding = ItemKontakBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return KontakViewHolder(binding)
    }

    // Kartu didaur ulang, jadi semua komponen diisi ulang di sini (termasuk kondisi sebaliknya)
    override fun onBindViewHolder(holder: KontakViewHolder, position: Int) {
        val kontak = daftar[position]
        with(holder.binding) {
            tvNama.text = kontak.nama
            tvDetail.text = "${kontak.hubungan} · ${kontak.nomor}"

            if (kontak.keterangan.isNullOrBlank()) {
                tvKeterangan.visibility = View.GONE
            } else {
                tvKeterangan.visibility = View.VISIBLE
                tvKeterangan.text = kontak.keterangan
            }

            btnCall.setOnClickListener { onCall(kontak) }
            btnEdit.setOnClickListener { onEdit(kontak) }
            btnDelete.setOnClickListener { onDelete(kontak) }
        }
    }

    override fun getItemCount(): Int = daftar.size

    // Ganti isi daftar dengan hasil GET terbaru
    fun updateData(dataBaru: List<KontakDarurat>) {
        daftar.clear()
        daftar.addAll(dataBaru)
        notifyDataSetChanged()
    }
}