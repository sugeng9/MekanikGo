
package com.example.mekanikgo.ui_mekanik.akun

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.RiwayatMekanikAdapter
import com.example.mekanikgo.databinding.FragmentRiwayatPekerjaanBinding
import com.example.mekanikgo.model.PesananMasuk
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RiwayatPekerjaanFragment :
    Fragment(R.layout.fragment_riwayat_pekerjaan) {

    private var _binding: FragmentRiwayatPekerjaanBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RiwayatMekanikAdapter

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentRiwayatPekerjaanBinding.bind(view)

        adapter = RiwayatMekanikAdapter()

        binding.rvRiwayat.layoutManager =
            LinearLayoutManager(requireContext())

        binding.rvRiwayat.adapter = adapter

        tampilkanKosong()
        loadRiwayat()
    }

    private fun loadRiwayat() {
        val mekanikId = auth.currentUser?.uid

        if (mekanikId == null) {
            tampilkanKosong()
            return
        }

        db.collection("pesanan")
            .whereEqualTo("mekanikId", mekanikId)
            .get()
            .addOnSuccessListener { result ->

                val daftarPesanan = result.documents.mapNotNull { document ->

                    val status = document.getString("status")
                        ?.trim()
                        ?.lowercase() ?: ""

                    if (
                        status != "selesai" &&
                        status != "ditolak" &&
                        status != "dibatalkan"
                    ) {
                        return@mapNotNull null
                    }

                    PesananMasuk(
                        id = document.id,
                        userId = document.getString("userId") ?: "",
                        bengkelId = document.getString("bengkelId") ?: "",
                        layanan = document.getString("layanan") ?: "",
                        merekKendaraan = document.getString("merekKendaraan") ?: "",
                        modelKendaraan = document.getString("modelKendaraan") ?: "",
                        nomorPolisi = document.getString("nomorPolisi") ?: "",
                        keluhan = document.getString("keluhan") ?: "",
                        lokasi = document.getString("lokasi") ?: "",
                        jam = document.getString("jam") ?: "",
                        status = status,
                        kodePesanan = document.getString("kodePesanan") ?: "",
                        tanggal = document.getString("tanggal") ?: "",
                        namaBengkel = document.getString("namaBengkel") ?: "",
                        alamatBengkel = document.getString("alamatBengkel") ?: "",
                        catatan = document.getString("catatan") ?: ""
                    )
                }.sortedByDescending { pesanan ->
                    val document = result.documents.firstOrNull {
                        it.id == pesanan.id
                    }

                    document?.getLong("waktuSelesai")
                        ?: document?.getLong("waktuPesanan")
                        ?: 0L
                }

                if (daftarPesanan.isEmpty()) {
                    tampilkanKosong()
                    return@addOnSuccessListener
                }

                tampilkanRiwayat()
                adapter.updateData(daftarPesanan)

                daftarPesanan.forEach { pesanan ->
                    if (pesanan.userId.isBlank()) return@forEach

                    db.collection("users")
                        .document(pesanan.userId)
                        .get()
                        .addOnSuccessListener { userDoc ->

                            pesanan.namaPelanggan =
                                userDoc.getString("namaLengkap") ?: "Pelanggan"

                            pesanan.noTelepon =
                                userDoc.getString("noTelepon") ?: ""

                            pesanan.fotoProfil =
                                userDoc.getString("fotoProfil") ?: ""

                            adapter.updateData(daftarPesanan)
                        }
                        .addOnFailureListener {
                            pesanan.namaPelanggan = "Pelanggan"
                            adapter.updateData(daftarPesanan)
                        }
                }
            }
            .addOnFailureListener {
                tampilkanKosong()
            }
    }

    private fun tampilkanRiwayat() {
        binding.rvRiwayat.visibility = View.VISIBLE
        binding.layoutKosong.visibility = View.GONE
    }

    private fun tampilkanKosong() {
        binding.rvRiwayat.visibility = View.GONE
        binding.layoutKosong.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
