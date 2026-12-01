package com.example.edho_3tic

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.edho_3tic.data.api.RetrofitClient
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import android.util.Log

class LaporFragment : Fragment() {

    private val jenis = listOf("Darurat Medis", "Kebakaran", "Kriminalitas", "Bencana")
    private val ikon = listOf(
        R.drawable.ic_heart, R.drawable.ic_fire,
        R.drawable.ic_shield, R.drawable.ic_warning
    )
    private val idCard = listOf(
        R.id.cardMedis, R.id.cardKebakaran, R.id.cardKriminal, R.id.cardBencana
    )
    private var terpilih = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_lapor, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Lokasi kejadian mengikuti lokasi saat ini dari Beranda
        (view.findViewById<View>(R.id.tvLokasiKejadian) as? TextView)?.text =
            DialogHelper.ambilLokasi(requireContext())

        val cards = idCard.map { view.findViewById<MaterialCardView>(it) }

        cards.forEachIndexed { i, card ->
            card.findViewById<ImageView>(R.id.ivIcon).setImageResource(ikon[i])
            card.findViewById<TextView>(R.id.tvJenis).text = jenis[i]
            card.setOnClickListener {
                terpilih = i
                tandaiPilihan(cards)
            }
        }
        tandaiPilihan(cards)

        val btnLanjutkan = view.findViewById<Button>(R.id.btnLanjutkan)
        btnLanjutkan.setOnClickListener {
            val lokasi = DialogHelper.ambilLokasi(requireContext())
            val catatan = view.findViewById<EditText>(R.id.etCatatan).text.toString().trim()

            // Cegah klik ganda saat request berjalan
            btnLanjutkan.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    // POST: kirim laporan baru ke tabel mobile.laporan
                    val response = RetrofitClient.laporanService.addLaporan(
                        RetrofitClient.API_KEY,
                        mapOf(
                            "jenis" to jenis[terpilih],
                            "lokasi" to lokasi,
                            "catatan" to catatan,
                            "status" to "Diproses"
                        )
                    )

                    if (response.isSuccessful) {
                        // Server mengembalikan baris baru (berisi id) karena Prefer: return=representation
                        val idBaru = response.body()?.firstOrNull()?.id ?: 0L

                        // Simpan jenis dan id laporan untuk ditampilkan di StatusFragment
                        requireContext()
                            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)
                            .edit()
                            .putString("jenis_laporan", jenis[terpilih])
                            .putLong("laporan_id", idBaru)
                            .apply()

                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragment_container, StatusFragment())
                            .commit()
                    } else {
                        btnLanjutkan.isEnabled = true
                        // Baca alasan penolakan dari Supabase, tampilkan dan catat di Logcat
                        val pesanServer = response.errorBody()?.string()
                        Log.e("SIAGA_API", "POST laporan gagal ${response.code()}: $pesanServer")
                        Toast.makeText(
                            requireContext(),
                            "Gagal ${response.code()}: ${pesanServer?.take(100)}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    btnLanjutkan.isEnabled = true
                    Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Kartu yang dipilih diberi garis merah
    private fun tandaiPilihan(cards: List<MaterialCardView>) {
        val tebal = (2 * resources.displayMetrics.density).toInt()
        val merah = ContextCompat.getColor(requireContext(), R.color.emergency_red)
        cards.forEachIndexed { i, card ->
            card.strokeColor = merah
            card.strokeWidth = if (i == terpilih) tebal else 0
        }
    }
}