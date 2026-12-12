
package com.example.mekanikgo.ui_mekanik.pesanan

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.PesananMasukAdapter
import com.example.mekanikgo.model.PesananMasuk
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PesananMasukFragment : Fragment(R.layout.fragment_pesanan_masuk) {

    private lateinit var rvPesananMasuk: RecyclerView
    private lateinit var layoutEmptyPesanan: View
    private lateinit var adapter: PesananMasukAdapter

    private val listPesanan = mutableListOf<PesananMasuk>()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getBengkelId(): String {
        return requireActivity()
            .getSharedPreferences("mekanik_session", 0)
            .getString("bengkelId", "") ?: ""
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvPesananMasuk = view.findViewById(R.id.rvOrderMasuk)
        layoutEmptyPesanan = view.findViewById(R.id.layoutEmptyPesanan)

        adapter = PesananMasukAdapter(
            listPesanan,
            onItemClick = { pesanan ->

                val bundle = Bundle().apply {
                    putString("id", pesanan.id)
                    putString("userId", pesanan.userId)
                    putString("bengkelId", pesanan.bengkelId)

                    putString("nama", pesanan.namaPelanggan)
                    putString("layanan", pesanan.layanan)

                    putString("merekKendaraan", pesanan.merekKendaraan)
                    putString("modelKendaraan", pesanan.modelKendaraan)
                    putString("nomorPolisi", pesanan.nomorPolisi)

                    putString("keluhan", pesanan.keluhan)
                    putString("lokasi", pesanan.lokasi)
                    putString("jam", pesanan.jam)

                    putString("status", pesanan.status)

                    putString("kodePesanan", pesanan.kodePesanan)
                    putString("tanggal", pesanan.tanggal)
                    putLong("waktuPesanan", pesanan.waktuPesanan)

                    putString("namaBengkel", pesanan.namaBengkel)
                    putString("alamatBengkel", pesanan.alamatBengkel)

                    putString("catatan", pesanan.catatan)

                    putString("noTelepon", pesanan.noTelepon)
                    putString("fotoProfil", pesanan.fotoProfil)
                }

                findNavController().navigate(
                    R.id.detailPesananMekanikFragment,
                    bundle
                )
            }
        )

        rvPesananMasuk.layoutManager =
            LinearLayoutManager(requireContext())

        rvPesananMasuk.adapter = adapter

        loadPesananMasuk()
    }

    private fun perbaruiEmptyState() {
        if (listPesanan.isEmpty()) {
            rvPesananMasuk.visibility = View.GONE
            layoutEmptyPesanan.visibility = View.VISIBLE
        } else {
            rvPesananMasuk.visibility = View.VISIBLE
            layoutEmptyPesanan.visibility = View.GONE
        }
    }

    private fun loadPesananMasuk() {

        val currentMekanikId = auth.currentUser?.uid

        if (currentMekanikId.isNullOrEmpty()) {
            Toast.makeText(
                requireContext(),
                "Sesi mekanik tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val bengkelId = getBengkelId()

        if (bengkelId.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Bengkel mekanik tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        db.collection("mekanik")
            .document(currentMekanikId)
            .get()
            .addOnSuccessListener { mekanikDocument ->

                if (!mekanikDocument.exists()) {
                    Toast.makeText(
                        requireContext(),
                        "Data mekanik tidak ditemukan.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@addOnSuccessListener
                }

                val statusMekanik =
                    mekanikDocument.getString("status") ?: ""

                if (!statusMekanik.equals("Online", ignoreCase = true)) {
                    listPesanan.clear()
                    adapter.notifyDataSetChanged()
                    perbaruiEmptyState()

                    Toast.makeText(
                        requireContext(),
                        "Anda sedang tidak tersedia untuk menerima tugas.",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@addOnSuccessListener
                }

                val spesialisasi =
                    mekanikDocument.get("spesialisasi") as? List<*>
                        ?: emptyList<Any>()

                val daftarSpesialisasi =
                    spesialisasi
                        .filterIsInstance<String>()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }

                db.collection("pesanan")
                    .whereEqualTo("bengkelId", bengkelId)
                    .whereIn(
                        "status",
                        listOf(
                            "menunggu",
                            "mencari_mekanik"
                        )
                    )
                    .get()
                    .addOnSuccessListener { result ->

                        listPesanan.clear()

                        for (document in result) {

                            val layanan =
                                document.getString("layanan") ?: ""

                            val cocok =
                                daftarSpesialisasi.any { spesialisasiMekanik ->
                                    spesialisasiMekanik.equals(
                                        layanan.trim(),
                                        ignoreCase = true
                                    )
                                }

                            if (cocok) {

                                // Mengambil waktu pesanan dibuat
                                val waktuPesanan =
                                    document.getLong("waktuPesanan")
                                        ?: document.getDouble("waktuPesanan")?.toLong()
                                        ?: document.getTimestamp("waktuPesanan")
                                            ?.toDate()?.time
                                        ?: 0L

                                val pesanan = PesananMasuk(

                                    id = document.id,

                                    userId =
                                        document.getString("userId") ?: "",

                                    bengkelId =
                                        document.getString("bengkelId") ?: "",

                                    namaPelanggan = "",

                                    noTelepon = "",

                                    fotoProfil = "",

                                    layanan = layanan,

                                    merekKendaraan =
                                        document.getString("merekKendaraan") ?: "",

                                    modelKendaraan =
                                        document.getString("modelKendaraan") ?: "",

                                    nomorPolisi =
                                        document.getString("nomorPolisi") ?: "",

                                    keluhan =
                                        document.getString("keluhan") ?: "",

                                    lokasi =
                                        document.getString("lokasi") ?: "",

                                    jam =
                                        document.getString("jam") ?: "",

                                    status =
                                        document.getString("status") ?: "",

                                    kodePesanan =
                                        document.getString("kodePesanan") ?: "",

                                    tanggal =
                                        document.getString("tanggal") ?: "",

                                    namaBengkel =
                                        document.getString("namaBengkel") ?: "",

                                    alamatBengkel =
                                        document.getString("alamatBengkel") ?: "",

                                    catatan =
                                        document.getString("catatan") ?: "",

                                    waktuPesanan = waktuPesanan
                                )

                                listPesanan.add(pesanan)
                            }
                        }

                        adapter.notifyDataSetChanged()
                        perbaruiEmptyState()

                        ambilNamaPelanggan()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            requireContext(),
                            "Gagal mengambil pesanan: ${it.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(
                    requireContext(),
                    "Gagal mengambil data mekanik: ${it.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun ambilNamaPelanggan() {

        for (pesanan in listPesanan) {

            if (pesanan.userId.isNotEmpty()) {

                db.collection("users")
                    .document(pesanan.userId)
                    .get()
                    .addOnSuccessListener { user ->

                        if (!isAdded) return@addOnSuccessListener

                        pesanan.namaPelanggan =
                            user.getString("namaLengkap") ?: "-"

                        pesanan.noTelepon =
                            user.getString("noTelepon") ?: ""

                        pesanan.fotoProfil =
                            user.getString("fotoProfil") ?: ""

                        adapter.notifyDataSetChanged()
                    }
            }
        }
    }
}
