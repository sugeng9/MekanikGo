
package com.example.mekanikgo.ui_mekanik.pesanan

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.TugasAktifAdapter
import com.example.mekanikgo.model.PesananMasuk
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TugasAktifFragment :
    Fragment(R.layout.fragment_tugas_aktif) {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var rvTugasAktif: RecyclerView
    private lateinit var layoutKosong: LinearLayout

    private lateinit var adapter: TugasAktifAdapter

    private val listTugas = mutableListOf<PesananMasuk>()

    private fun getBengkelId(): String {
        return requireActivity()
            .getSharedPreferences("mekanik_session", 0)
            .getString("bengkelId", "") ?: ""
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        rvTugasAktif = view.findViewById(R.id.rvTugasAktif)
        layoutKosong = view.findViewById(R.id.layoutKosong)

        adapter = TugasAktifAdapter(
            mutableListOf(),
            onItemClick = { tugas ->

                val bundle = Bundle().apply {

                    putString("id", tugas.id)
                    putString("userId", tugas.userId)
                    putString("bengkelId", tugas.bengkelId)

                    putString("nama", tugas.namaPelanggan)
                    putString("noTelepon", tugas.noTelepon)
                    putString("fotoProfil", tugas.fotoProfil)

                    putString("layanan", tugas.layanan)
                    putString("keluhan", tugas.keluhan)

                    putString("merekKendaraan", tugas.merekKendaraan)
                    putString("modelKendaraan", tugas.modelKendaraan)
                    putString("nomorPolisi", tugas.nomorPolisi)

                    putString("lokasi", tugas.lokasi)
                    putString("jam", tugas.jam)

                    putString("status", tugas.status)

                    putString("kodePesanan", tugas.kodePesanan)
                    putString("tanggal", tugas.tanggal)

                    // WAKTU PESANAN DIBUAT
                    putLong("waktuPesanan", tugas.waktuPesanan)

                    putString("namaBengkel", tugas.namaBengkel)
                    putString("alamatBengkel", tugas.alamatBengkel)

                    putString("catatan", tugas.catatan)
                }

                findNavController().navigate(
                    R.id.detailTugasAktifFragment,
                    bundle
                )
            }
        )

        rvTugasAktif.layoutManager =
            LinearLayoutManager(requireContext())

        rvTugasAktif.adapter = adapter

        loadTugasAktif()
    }

    private fun loadTugasAktif() {

        val mekanikId = FirebaseAuth
            .getInstance()
            .currentUser?.uid ?: return

        db.collection("pesanan")
            .whereEqualTo("status", "diproses")
            .whereEqualTo("bengkelId", getBengkelId())
            .whereEqualTo("mekanikId", mekanikId)
            .get()
            .addOnSuccessListener { result ->

                listTugas.clear()

                for (document in result) {

                    val pesanan = PesananMasuk(
                        id = document.id,

                        userId = document.getString("userId") ?: "",
                        bengkelId = document.getString("bengkelId") ?: "",

                        layanan = document.getString("layanan") ?: "",
                        keluhan = document.getString("keluhan") ?: "",

                        merekKendaraan = document.getString("merekKendaraan") ?: "",
                        modelKendaraan = document.getString("modelKendaraan") ?: "",
                        nomorPolisi = document.getString("nomorPolisi") ?: "",

                        lokasi = document.getString("lokasi") ?: "",
                        jam = document.getString("jam") ?: "",

                        status = document.getString("status") ?: "",

                        kodePesanan = document.getString("kodePesanan") ?: "",
                        tanggal = document.getString("tanggal") ?: "",

                        // AMBIL WAKTU PESANAN DIBUAT DARI FIRESTORE
                        waktuPesanan = document.getLong("waktuPesanan")
                            ?: document.getDouble("waktuPesanan")?.toLong()
                            ?: 0L,

                        namaBengkel = document.getString("namaBengkel") ?: "",
                        alamatBengkel = document.getString("alamatBengkel") ?: "",

                        catatan = document.getString("catatan") ?: ""
                    )

                    listTugas.add(pesanan)
                }

                ambilNamaPelanggan()
            }
    }

    private fun ambilNamaPelanggan() {

        if (listTugas.isEmpty()) {

            layoutKosong.visibility = View.VISIBLE
            rvTugasAktif.visibility = View.GONE

            adapter.updateData(emptyList())

            return
        }

        layoutKosong.visibility = View.GONE
        rvTugasAktif.visibility = View.VISIBLE

        // TAMPILKAN DATA PESANAN TERLEBIH DAHULU
        adapter.updateData(listTugas)

        // AMBIL PROFIL, NOMOR TELEPON, DAN FOTO SETIAP PELANGGAN
        for (pesanan in listTugas) {

            if (pesanan.userId.isNotEmpty()) {

                db.collection("users")
                    .document(pesanan.userId)
                    .get()
                    .addOnSuccessListener { user ->

                        if (user.exists()) {

                            pesanan.namaPelanggan =
                                user.getString("namaLengkap") ?: "-"

                            pesanan.noTelepon =
                                user.getString("noTelepon") ?: ""

                            pesanan.fotoProfil =
                                user.getString("fotoProfil") ?: ""

                            // PERBARUI TAMPILAN SETELAH DATA PELANGGAN DIDAPAT
                            adapter.notifyDataSetChanged()
                        }
                    }
            }
        }
    }
}
