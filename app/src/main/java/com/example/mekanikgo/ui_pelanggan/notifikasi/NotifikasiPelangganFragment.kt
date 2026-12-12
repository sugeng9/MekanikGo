package com.example.mekanikgo.ui_pelanggan.notifikasi

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.NotifikasiAdapter
import com.example.mekanikgo.model.Notifikasi
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class NotifikasiPelangganFragment :
    Fragment(R.layout.fragment_notifikasi_pelanggan) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var rvNotifikasi: RecyclerView

    private lateinit var chipSemua: TextView
    private lateinit var chipPesanan: TextView
    private lateinit var chipAkun: TextView
    private lateinit var chipSistem: TextView

    private lateinit var adapter: NotifikasiAdapter

    private val listNotifikasi = ArrayList<Notifikasi>()
    private val allNotifikasi = ArrayList<Notifikasi>()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        rvNotifikasi = view.findViewById(R.id.rvNotifikasi)

        chipSemua = view.findViewById(R.id.chipSemua)
        chipPesanan = view.findViewById(R.id.chipPesanan)
        chipAkun = view.findViewById(R.id.chipAkun)
        chipSistem = view.findViewById(R.id.chipSistem)

        rvNotifikasi.layoutManager =
            LinearLayoutManager(requireContext())

        adapter = NotifikasiAdapter(listNotifikasi)
        rvNotifikasi.adapter = adapter

        chipSemua.setOnClickListener {
            filterKategori("semua")
        }

        chipPesanan.setOnClickListener {
            filterKategori("pesanan")
        }

        chipAkun.setOnClickListener {
            filterKategori("akun")
        }

        chipSistem.setOnClickListener {
            filterKategori("sistem")
        }

        fetchDataFromFirestore()
    }

    private fun resetChipStyle() {
        val unselectedBg = R.drawable.bg_chip_unselected
        val unselectedTextColor = Color.parseColor("#555555")

        chipSemua.setBackgroundResource(unselectedBg)
        chipSemua.setTextColor(unselectedTextColor)

        chipPesanan.setBackgroundResource(unselectedBg)
        chipPesanan.setTextColor(unselectedTextColor)

        chipAkun.setBackgroundResource(unselectedBg)
        chipAkun.setTextColor(unselectedTextColor)

        chipSistem.setBackgroundResource(unselectedBg)
        chipSistem.setTextColor(unselectedTextColor)
    }

    private fun setSelectedChip(chip: TextView) {
        resetChipStyle()

        chip.setBackgroundResource(R.drawable.bg_chip_selected)
        chip.setTextColor(Color.parseColor("#171717"))
    }

    private fun fetchDataFromFirestore() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("notifikasi")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->

                allNotifikasi.clear()

                val sortedDocs = result.documents.sortedByDescending {
                    it.getLong("waktu") ?: 0L
                }

                for (doc in sortedDocs) {
                    val judul = doc.getString("judul") ?: ""
                    val pesan = doc.getString("pesan") ?: ""
                    val kat = doc.getString("kategori") ?: ""
                    val waktu = doc.getLong("waktu") ?: 0L

                    allNotifikasi.add(
                        Notifikasi(
                            judul = judul,
                            pesan = pesan,
                            kategori = kat,
                            waktu = waktu,
                            icon = R.drawable.ic_notification
                        )
                    )
                }

                filterKategori("semua")
                tandaiNotifikasiSudahDibaca()
            }
    }

    private fun filterKategori(kategori: String) {
        when (kategori) {
            "semua" -> setSelectedChip(chipSemua)
            "pesanan" -> setSelectedChip(chipPesanan)
            "akun" -> setSelectedChip(chipAkun)
            "sistem" -> setSelectedChip(chipSistem)
        }

        listNotifikasi.clear()

        for (item in allNotifikasi) {
            val katLower = item.kategori.lowercase()
            val judulLower = item.judul.lowercase()

            val isPesanan =
                katLower == "pesanan" ||
                        katLower == "pembayaran" ||
                        judulLower.contains("pesanan") ||
                        judulLower.contains("bengkel") ||
                        judulLower.contains("servis") ||
                        judulLower.contains("mekanik") ||
                        judulLower.contains("dibatalkan") ||
                        judulLower.contains("diproses") ||
                        judulLower.contains("selesai") ||
                        judulLower.contains("pembayaran")

            val isAkun =
                katLower == "akun" ||
                        judulLower.contains("password") ||
                        judulLower.contains("profil") ||
                        judulLower.contains("sandi") ||
                        judulLower.contains("akun") ||
                        judulLower.contains("login")

            when (kategori) {
                "semua" -> listNotifikasi.add(item)
                "pesanan" -> {
                    if (isPesanan) listNotifikasi.add(item)
                }
                "akun" -> {
                    if (isAkun) listNotifikasi.add(item)
                }
                "sistem" -> {
                    if (!isPesanan && !isAkun) {
                        listNotifikasi.add(item)
                    }
                }
            }
        }

        adapter.notifyDataSetChanged()
    }

    private fun tandaiNotifikasiSudahDibaca() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("notifikasi")
            .whereEqualTo("userId", uid)
            .whereEqualTo("dibaca", false)
            .get()
            .addOnSuccessListener { result ->

                for (doc in result.documents) {
                    doc.reference.update("dibaca", true)
                }
            }
    }
}