package com.example.edho_3tic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.edho_3tic.data.api.RetrofitClient
import com.example.edho_3tic.data.model.Laporan
import com.example.edho_3tic.databinding.FragmentAktivitasBinding
import kotlinx.coroutines.launch

class AktivitasFragment : Fragment() {
    private var _binding: FragmentAktivitasBinding? = null
    private val binding get() = _binding!!

    // Semua laporan dari server (sebelum difilter chip)
    private var semuaLaporan: List<Laporan> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAktivitasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Saat chip berganti, saring ulang data yang sudah dimuat
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            terapkanFilter()
        }
    }

    // Dipanggil saat tab dibuka dan saat kembali dari halaman lapor,
    // jadi laporan baru langsung muncul
    override fun onResume() {
        super.onResume()
        if (_binding != null) muatData()
    }

    // GET: ambil semua laporan dari Supabase
    private fun muatData() {
        if (semuaLaporan.isEmpty()) {
            binding.tvKosong.visibility = View.VISIBLE
            binding.tvKosong.text = "Memuat laporan..."
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.laporanService.getLaporan(RetrofitClient.API_KEY)
                if (_binding == null) return@launch
                semuaLaporan = hasil
                terapkanFilter()
            } catch (e: Exception) {
                if (_binding == null) return@launch
                Toast.makeText(requireContext(), "Gagal memuat laporan", Toast.LENGTH_SHORT).show()
                if (semuaLaporan.isEmpty()) {
                    binding.tvKosong.visibility = View.VISIBLE
                    binding.tvKosong.text = "Gagal memuat laporan.\nPeriksa koneksi internet."
                }
            }
        }
    }

    // DELETE: hapus satu laporan di server
    private fun hapusLaporan(laporan: Laporan) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.laporanService.deleteLaporan(
                    RetrofitClient.API_KEY, "eq.${laporan.id}"
                )
                if (response.isSuccessful) muatData()
                else Toast.makeText(requireContext(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // PATCH: ubah kolom status laporan menjadi Selesai
    private fun tandaiSelesai(laporan: Laporan) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.laporanService.editLaporan(
                    RetrofitClient.API_KEY, "eq.${laporan.id}", mapOf("status" to "Selesai")
                )
                if (response.isSuccessful) muatData()
                else Toast.makeText(requireContext(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Menyaring semuaLaporan sesuai chip yang aktif
    private fun terapkanFilter() {
        val hasil = when (binding.chipGroupFilter.checkedChipId) {
            R.id.chipMedis -> semuaLaporan.filter { it.jenis == "Darurat Medis" }
            R.id.chipKebakaran -> semuaLaporan.filter { it.jenis == "Kebakaran" }
            R.id.chipKriminal -> semuaLaporan.filter { it.jenis == "Kriminalitas" }
            R.id.chipBencana -> semuaLaporan.filter { it.jenis == "Bencana" }
            else -> semuaLaporan // chip "Semua"
        }
        tampilkan(hasil)
    }

    private fun tampilkan(data: List<Laporan>) {
        binding.listAktivitas.adapter = AktivitasAdapter(
            requireContext(), data,
            onHapus = { hapusLaporan(it) },
            onSelesai = { tandaiSelesai(it) }
        )
        binding.tvJumlah.text = "Menampilkan ${data.size} laporan"

        if (data.isEmpty()) {
            binding.tvKosong.visibility = View.VISIBLE
            binding.tvKosong.text = if (semuaLaporan.isEmpty())
                "Belum ada laporan.\nTekan tombol SOS di Beranda untuk membuat laporan."
            else
                "Tidak ada laporan untuk filter ini."
        } else {
            binding.tvKosong.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}