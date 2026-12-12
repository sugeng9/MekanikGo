
package com.example.mekanikgo.ui_pelanggan.form_pemesanan

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class KonfirmasiPesananFragment :
    Fragment(R.layout.fragment_konfirmasi_pesanan) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // ========================
        // INISIALISASI VIEW
        // ========================

        val tvNamaBengkel =
            view.findViewById<TextView>(R.id.tvNamaBengkel)

        val imgBengkel =
            view.findViewById<ImageView>(R.id.imgBengkelHeader)

        val tvAlamatBengkel =
            view.findViewById<TextView>(R.id.tvAlamatBengkel)

        val tvJamOperasional =
            view.findViewById<TextView>(R.id.tvJamOperasional)

        val tvStatusBengkel =
            view.findViewById<TextView>(R.id.tvStatusBengkelStep1)

        val tvLayanan =
            view.findViewById<TextView>(R.id.tvLayanan)

        val tvMerekKendaraan =
            view.findViewById<TextView>(R.id.tvMerekKendaraan)

        val tvKeluhan =
            view.findViewById<TextView>(R.id.tvKeluhan)

        val tvLokasi =
            view.findViewById<TextView>(R.id.tvLokasi)

        val tvJadwal =
            view.findViewById<TextView>(R.id.tvJadwal)

        val tvCatatan =
            view.findViewById<TextView>(R.id.tvCatatan)

        val btnBuatPesanan =
            view.findViewById<Button>(R.id.btnBuatPesanan)

        val btnBack =
            view.findViewById<ImageView>(R.id.btnBack)

        val btnUbahDetail =
            view.findViewById<View>(R.id.btnUbahDetail)

        val btnUbahJadwal =
            view.findViewById<View>(R.id.btnUbahJadwal)

        // =========================
        // AMBIL DATA DARI ARGUMENT
        // =========================

        val bengkelId =
            arguments?.getString("bengkelId") ?: ""

        val namaBengkel =
            arguments?.getString("namaBengkel") ?: ""

        val alamatBengkel =
            arguments?.getString("alamatBengkel") ?: ""

        val jamBuka =
            arguments?.getString("jamBuka") ?: ""

        val jamTutup =
            arguments?.getString("jamTutup") ?: ""

        val layanan =
            arguments?.getString("layanan") ?: ""

        val merekKendaraan =
            arguments?.getString("merekKendaraan") ?: ""

        val modelKendaraan =
            arguments?.getString("modelKendaraan") ?: ""

        val nomorPolisi =
            arguments?.getString("nomorPolisi") ?: ""

        val keluhan =
            arguments?.getString("keluhan") ?: ""

        val lokasi =
            arguments?.getString("lokasi") ?: ""

        val catatan =
            arguments?.getString("catatan") ?: ""

        val tanggal =
            arguments?.getString("tanggal") ?: ""

        val jam =
            arguments?.getString("jam") ?: ""

        // =========================
        // TAMPILKAN DATA BENGKEL
        // =========================

        tvNamaBengkel.text = namaBengkel
        tvAlamatBengkel.text = alamatBengkel

        if (
            jamBuka.isNotBlank() &&
            jamTutup.isNotBlank()
        ) {
            tvJamOperasional.text = "$jamBuka – $jamTutup"
            tvJamOperasional.visibility = View.VISIBLE
            tvStatusBengkel.visibility = View.VISIBLE

            perbaruiStatusBengkel(
                tvStatusBengkel,
                jamBuka,
                jamTutup
            )
        } else {
            tvJamOperasional.visibility = View.GONE
            tvStatusBengkel.visibility = View.GONE
        }

        // =========================
        // GAMBAR BENGKEL
        // =========================

        when (namaBengkel) {

            "Prima Jaya Service" -> {
                imgBengkel.setImageResource(
                    R.drawable.bengkel_prima
                )
            }

            "Rezeki Motor" -> {
                imgBengkel.setImageResource(
                    R.drawable.bengkel_rezeki
                )
            }

            "GALA Auto Service" -> {
                imgBengkel.setImageResource(
                    R.drawable.bengkel_gala
                )
            }

            else -> {
                imgBengkel.setImageResource(
                    R.drawable.bengkel_prima
                )
            }
        }

        // =========================
        // TAMPILKAN RINGKASAN PESANAN
        // =========================

        val kendaraanFull =
            listOf(
                merekKendaraan,
                modelKendaraan,
                nomorPolisi
            )
                .filter { it.isNotBlank() }
                .joinToString(" • ")

        tvMerekKendaraan.text =
            if (kendaraanFull.isNotBlank()) {
                kendaraanFull
            } else {
                "Belum diisi"
            }

        tvLayanan.text =
            if (layanan.isNotBlank()) layanan else "Belum diisi"

        tvKeluhan.text =
            if (keluhan.isNotBlank()) keluhan else "Belum diisi"

        tvLokasi.text =
            if (lokasi.isNotBlank()) lokasi else "Belum diisi"

        tvCatatan.text =
            if (catatan.isNotBlank()) catatan else "-"

        tvJadwal.text =
            if (jam == "Datang Segera") {
                "Datang Segera"
            } else {
                "$tanggal, $jam"
            }

        // =========================
        // TOMBOL KEMBALI
        // =========================

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // =========================
        // TOMBOL UBAH DETAIL
        // =========================

        btnUbahDetail.setOnClickListener {
            findNavController().popBackStack(
                R.id.pemesananFragment,
                false
            )
        }

        // =========================
        // TOMBOL UBAH JADWAL
        // =========================

        btnUbahJadwal.setOnClickListener {
            findNavController().popBackStack(
                R.id.jadwalFragment,
                false
            )
        }

        // =========================
        // TOMBOL BUAT PESANAN
        // =========================

        btnBuatPesanan?.setOnClickListener {

            val dialogView = layoutInflater.inflate(
                R.layout.dialog_konfirmasi_pesanan,
                null
            )

            AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .setPositiveButton("Ya, Kirim") { _, _ ->

                    val userId =
                        auth.currentUser?.uid ?: ""

                    val waktuPesanan =
                        System.currentTimeMillis()

                    val kodePesanan =
                        "ORD-" + waktuPesanan.toString().takeLast(6)

                    val pesanan = hashMapOf(
                        "kodePesanan" to kodePesanan,
                        "waktuPesanan" to waktuPesanan,
                        "userId" to userId,
                        "bengkelId" to bengkelId,
                        "namaBengkel" to namaBengkel,
                        "alamatBengkel" to alamatBengkel,
                        "jamBuka" to jamBuka,
                        "jamTutup" to jamTutup,
                        "layanan" to layanan,
                        "merekKendaraan" to merekKendaraan,
                        "modelKendaraan" to modelKendaraan,
                        "nomorPolisi" to nomorPolisi,
                        "keluhan" to keluhan,
                        "lokasi" to lokasi,
                        "catatan" to catatan,
                        "tanggal" to tanggal,
                        "jam" to jam,
                        "status" to "menunggu"
                    )

                    db.collection("pesanan")
                        .add(pesanan)
                        .addOnSuccessListener { dokumenPesanan ->

                            // NOTIFIKASI PELANGGAN

                            val notifikasiPelanggan = hashMapOf(
                                "userId" to userId,
                                "bengkelId" to bengkelId,
                                "pesananId" to dokumenPesanan.id,
                                "judul" to "Pesanan berhasil dibuat",
                                "pesan" to "Pesanan Anda sedang menunggu konfirmasi bengkel.",
                                "kategori" to "pesanan",
                                "statusPesanan" to "menunggu",
                                "waktu" to System.currentTimeMillis(),
                                "dibaca" to false
                            )

                            db.collection("notifikasi")
                                .add(notifikasiPelanggan)

                            // NOTIFIKASI MEKANIK

                            db.collection("mekanik")
                                .whereEqualTo("bengkelId", bengkelId)
                                .get()
                                .addOnSuccessListener { hasilMekanik ->

                                    for (mekanikDoc in hasilMekanik) {

                                        val statusMekanik =
                                            mekanikDoc.getString("status") ?: ""

                                        if (
                                            !statusMekanik.equals(
                                                "Online",
                                                ignoreCase = true
                                            )
                                        ) {
                                            continue
                                        }

                                        val notifikasiMekanik = hashMapOf(
                                            "userId" to mekanikDoc.id,
                                            "bengkelId" to bengkelId,
                                            "pesananId" to dokumenPesanan.id,
                                            "judul" to "Pesanan Baru Masuk",
                                            "pesan" to "Ada pesanan baru yang menunggu konfirmasi.",
                                            "kategori" to "pesanan",
                                            "statusPesanan" to "menunggu",
                                            "waktu" to System.currentTimeMillis(),
                                            "dibaca" to false
                                        )

                                        db.collection("notifikasi")
                                            .add(notifikasiMekanik)
                                    }
                                }

                            Toast.makeText(
                                requireContext(),
                                "Pesanan berhasil dibuat",
                                Toast.LENGTH_SHORT
                            ).show()

                            // NAVIGASI KE PESANAN BERHASIL

                            val bundleResult = Bundle().apply {
                                putString("kodePesanan", kodePesanan)
                                putLong("waktuPesanan", waktuPesanan)

                                putString("namaBengkel", namaBengkel)
                                putString("alamatBengkel", alamatBengkel)

                                putString("jamBuka", jamBuka)
                                putString("jamTutup", jamTutup)
                            }

                            findNavController().navigate(
                                R.id.action_konfirmasiFragment_to_pesananBerhasilFragment,
                                bundleResult
                            )
                        }
                        .addOnFailureListener {

                            Toast.makeText(
                                requireContext(),
                                "Gagal membuat pesanan",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }
                .setNegativeButton("Periksa Lagi", null)
                .show()
        }
    }

    // =========================
    // STATUS BUKA / TUTUP BENGKEL
    // =========================

    private fun perbaruiStatusBengkel(
        tvStatus: TextView,
        jamBuka: String,
        jamTutup: String
    ) {

        val buka = konversiKeMenit(jamBuka)
        val tutup = konversiKeMenit(jamTutup)

        if (buka == null || tutup == null) {
            tvStatus.visibility = View.GONE
            return
        }

        val calendar = Calendar.getInstance()

        val sekarang =
            calendar.get(Calendar.HOUR_OF_DAY) * 60 +
                    calendar.get(Calendar.MINUTE)

        val sedangBuka = if (buka < tutup) {
            sekarang >= buka && sekarang < tutup
        } else {
            sekarang >= buka || sekarang < tutup
        }

        if (sedangBuka) {

            tvStatus.text = "BUKA"

            tvStatus.setTextColor(
                Color.parseColor("#2E7D32")
            )

            tvStatus.setBackgroundResource(
                R.drawable.bg_status_buka
            )

        } else {

            tvStatus.text = "TUTUP"

            tvStatus.setTextColor(
                Color.parseColor("#C62828")
            )

            tvStatus.setBackgroundResource(
                R.drawable.bg_status_tutup
            )
        }
    }

    // =========================
    // KONVERSI JAM MENJADI MENIT
    // =========================

    private fun konversiKeMenit(jam: String): Int? {

        return try {

            val bagian =
                jam.trim().replace(".", ":").split(":")

            if (bagian.size != 2) return null

            val jamAngka = bagian[0].toInt()
            val menitAngka = bagian[1].toInt()

            if (
                jamAngka !in 0..23 ||
                menitAngka !in 0..59
            ) {
                return null
            }

            jamAngka * 60 + menitAngka

        } catch (e: Exception) {
            null
        }
    }
}
