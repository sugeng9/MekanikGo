
package com.example.mekanikgo.ui_pelanggan.akun

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.RiwayatPesananAdapter
import com.example.mekanikgo.model.RiwayatPesanan
import com.example.mekanikgo.model.Pesanan
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RiwayatPesananFragment :
    Fragment(R.layout.fragment_riwayat_pesanan) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var rvRiwayat: RecyclerView
    private lateinit var adapter: RiwayatPesananAdapter

    private val listRiwayat = ArrayList<RiwayatPesanan>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        rvRiwayat = view.findViewById(R.id.rvRiwayat)

        rvRiwayat.layoutManager = LinearLayoutManager(requireContext())

        adapter = RiwayatPesananAdapter(listRiwayat) { item ->
            val bundle = Bundle().apply {
                putString("pesananId", item.id)
                putBoolean("modeRiwayat", true)
            }

            findNavController().navigate(
                R.id.action_riwayatPesananFragment_to_detailPesananFragment,
                bundle
            )
        }

        rvRiwayat.adapter = adapter

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        loadRiwayatPesanan()
    }

    private fun loadRiwayatPesanan() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("pesanan")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->

                if (!isAdded) return@addOnSuccessListener

                listRiwayat.clear()

                for (doc in result.documents) {
                    val status = doc.getString("status")
                        ?.trim()
                        ?.lowercase()
                        ?: ""

                    // Menampilkan pesanan selesai, dibatalkan, dan ditolak
                    if (
                        status == "selesai" ||
                        status == "dibatalkan" ||
                        status == "ditolak"
                    ) {

                        val pesanan = doc.toObject(Pesanan::class.java)

                        if (pesanan != null) {

                            val statusTampilan = when (status) {
                                "selesai" -> "Selesai"
                                "dibatalkan" -> "Dibatalkan"
                                "ditolak" -> "Ditolak"
                                else -> status
                            }

                            listRiwayat.add(
                                RiwayatPesanan(
                                    id = doc.id,
                                    namaBengkel = pesanan.namaBengkel,
                                    layanan = pesanan.layanan,
                                    tanggal = "${pesanan.tanggal}, ${pesanan.jam}",
                                    status = statusTampilan,
                                    waktuPesanan = pesanan.waktuPesanan
                                )
                            )
                        }
                    }
                }

                listRiwayat.sortByDescending { it.waktuPesanan }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                if (!isAdded) return@addOnFailureListener

                android.widget.Toast.makeText(
                    requireContext(),
                    "Gagal memuat riwayat: ${exception.message}",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
    }
}
