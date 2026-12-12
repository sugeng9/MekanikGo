package com.example.mekanikgo.ui_pelanggan.form_pemesanan

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class IsiDetailPesananFragment :
    Fragment(R.layout.fragment_isi_detail_pesanan) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var lokasiTerpilihId = ""
    private var namaLokasiTerpilih = ""
    private var alamatLokasiTerpilih = ""
    private var patokanLokasiTerpilih = ""
    private var teleponLokasiTerpilih = ""
    private var latitudeLokasiTerpilih = 0.0
    private var longitudeLokasiTerpilih = 0.0

    private var lokasiDariPemesananSudahDipilih = false

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val tvNamaBengkel =
            view.findViewById<TextView>(R.id.tvNamaBengkel)

        val tvAlamatBengkel =
            view.findViewById<TextView>(R.id.tvAlamatBengkel)

        val tvJamOperasional =
            view.findViewById<TextView>(R.id.tvJamOperasional)

        val tvStatusBengkel =
            view.findViewById<TextView>(R.id.tvStatusBengkelStep1)

        val imgBengkel =
            view.findViewById<ImageView>(R.id.imgBengkelHeader)

        val etMerekKendaraan =
            view.findViewById<EditText>(R.id.etMerekKendaraan)

        val etModelKendaraan =
            view.findViewById<EditText>(R.id.etModelKendaraan)

        val etNomorPolisi =
            view.findViewById<EditText>(R.id.etNomorPolisi)

        val etKeluhan =
            view.findViewById<EditText>(R.id.etKeluhan)

        val tvLokasi =
            view.findViewById<TextView>(R.id.tvLokasi)

        // Kotak lokasi dapat diklik untuk memilih alamat lain
        tvLokasi.setOnClickListener {
            findNavController().navigate(
                R.id.action_pemesananFragment_to_lokasiSayaFragment,
                Bundle().apply {
                    putBoolean("modePemesanan", true)
                }
            )
        }

// Menerima lokasi yang dipilih dari halaman Lokasi Saya
        val savedStateHandle =
            findNavController().currentBackStackEntry?.savedStateHandle

        savedStateHandle
            ?.getLiveData<Bundle?>("hasil_lokasi_pemesanan")
            ?.observe(viewLifecycleOwner) { hasil ->

                if (hasil == null) return@observe

// Tandai bahwa pelanggan sudah memilih lokasi khusus pesanan
                lokasiDariPemesananSudahDipilih = true

                lokasiTerpilihId =
                    hasil.getString("lokasiId").orEmpty()

                namaLokasiTerpilih =
                    hasil.getString("namaLokasi").orEmpty()

                alamatLokasiTerpilih =
                    hasil.getString("alamatLokasi").orEmpty()

                patokanLokasiTerpilih =
                    hasil.getString("patokanLokasi").orEmpty()

                teleponLokasiTerpilih =
                    hasil.getString("teleponLokasi").orEmpty()

                latitudeLokasiTerpilih =
                    hasil.getDouble("latitudeLokasi")

                longitudeLokasiTerpilih =
                    hasil.getDouble("longitudeLokasi")

                tvLokasi.text =
                    "$namaLokasiTerpilih\n$alamatLokasiTerpilih\nPatokan: $patokanLokasiTerpilih"

                savedStateHandle.remove<Bundle>(
                    "hasil_lokasi_pemesanan"
                )
            }

        val etCatatan =
            view.findViewById<EditText>(R.id.etCatatan)

        val btnLanjut =
            view.findViewById<Button>(R.id.btnLanjutJadwal)

        // Memuat lokasi yang dipilih pelanggan
        loadLokasiSaatIni(tvLokasi)

        // Data bengkel
        val bengkelId =
            arguments?.getString("bengkelId").orEmpty()

        val namaBengkel =
            arguments?.getString("namaBengkel").orEmpty()

        val alamatBengkel =
            arguments?.getString("alamatBengkel").orEmpty()

        val jamBuka =
            arguments?.getString("jamBuka").orEmpty()

        val jamTutup =
            arguments?.getString("jamTutup").orEmpty()

        // Data layanan dari halaman Detail Layanan
        val layananId =
            arguments?.getString("layananId").orEmpty()

        val layananTerpilih =
            arguments?.getString("layananTerpilih")
                ?: arguments?.getString("namaLayanan")
                ?: arguments?.getStringArrayList("layanan")
                    ?.firstOrNull()
                ?: ""


        val tvLayananTerpilih =
            view.findViewById<TextView>(R.id.tvLayananTerpilih)

        tvLayananTerpilih.text = if (layananTerpilih.isNotBlank()) {
            layananTerpilih
        } else {
            "Layanan belum dipilih"
        }

        val deskripsiLayanan =
            arguments?.getString("deskripsiLayanan").orEmpty()

        val hargaLayanan =
            arguments?.getDouble("hargaLayanan") ?: 0.0

        val jenisKendaraan =
            arguments?.getString("jenisKendaraan").orEmpty()

        val estimasiDurasi =
            arguments?.getDouble("estimasiDurasi") ?: 0.0

        // Menampilkan data bengkel
        tvNamaBengkel.text = namaBengkel
        tvAlamatBengkel.text = alamatBengkel

        if (jamBuka.isNotBlank() && jamTutup.isNotBlank()) {
            tvJamOperasional.text = "$jamBuka – $jamTutup"
            tvJamOperasional.visibility = View.VISIBLE

            perbaruiStatusBengkel(
                tvStatusBengkel,
                jamBuka,
                jamTutup
            )
        } else {
            tvJamOperasional.visibility = View.GONE
            tvStatusBengkel.visibility = View.GONE
        }

        // Menampilkan gambar sesuai bengkel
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

        // Tombol kembali
        view.findViewById<ImageButton>(R.id.btnBack)
            .setOnClickListener {
                findNavController().navigateUp()
            }

        // Tombol lanjut ke jadwal
        btnLanjut.setOnClickListener {
            val keluhan =
                etKeluhan.text.toString().trim()

            if (bengkelId.isBlank()) {
                Toast.makeText(
                    requireContext(),
                    "Informasi bengkel tidak ditemukan.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (layananTerpilih.isBlank()) {
                Toast.makeText(
                    requireContext(),
                    "Silakan pilih layanan terlebih dahulu.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (keluhan.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Keluhan belum diisi",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val bundle = Bundle().apply {
                putString("bengkelId", bengkelId)
                putString("namaBengkel", namaBengkel)
                putString("alamatBengkel", alamatBengkel)
                putString("jamBuka", jamBuka)
                putString("jamTutup", jamTutup)

                putString(
                    "merekKendaraan",
                    etMerekKendaraan.text.toString().trim()
                )

                putString(
                    "modelKendaraan",
                    etModelKendaraan.text.toString().trim()
                )

                putString(
                    "nomorPolisi",
                    etNomorPolisi.text.toString().trim()
                )

                // Layanan tetap diteruskan ke langkah berikutnya
                putString("layanan", layananTerpilih)
                putString("layananTerpilih", layananTerpilih)
                putString("namaLayanan", layananTerpilih)
                putString("layananId", layananId)
                putString("deskripsiLayanan", deskripsiLayanan)
                putDouble("hargaLayanan", hargaLayanan)
                putString("jenisKendaraan", jenisKendaraan)
                putDouble("estimasiDurasi", estimasiDurasi)

                putString(
                    "keluhan",
                    keluhan
                )

                putString(
                    "lokasi",
                    tvLokasi.text.toString()
                )

                putString("lokasiId", lokasiTerpilihId)
                putString("namaLokasi", namaLokasiTerpilih)
                putString("alamatLokasi", alamatLokasiTerpilih)
                putString("patokanLokasi", patokanLokasiTerpilih)
                putString("teleponLokasi", teleponLokasiTerpilih)

                putDouble("latitudeLokasi", latitudeLokasiTerpilih)
                putDouble("longitudeLokasi", longitudeLokasiTerpilih)

                putString(
                    "catatan",
                    etCatatan.text.toString().trim()
                )
            }

            findNavController().navigate(
                R.id.action_pemesananFragment_to_jadwalFragment,
                bundle
            )
        }
    }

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

        val sekarang = java.util.Calendar.getInstance()

        val menitSekarang =
            sekarang.get(java.util.Calendar.HOUR_OF_DAY) * 60 +
                    sekarang.get(java.util.Calendar.MINUTE)

        val sedangBuka = if (buka < tutup) {
            menitSekarang >= buka && menitSekarang < tutup
        } else if (buka > tutup) {
            menitSekarang >= buka || menitSekarang < tutup
        } else {
            false
        }

        tvStatus.visibility = View.VISIBLE

        if (sedangBuka) {
            tvStatus.text = "BUKA"
            tvStatus.setTextColor(
                android.graphics.Color.parseColor("#2E7D32")
            )
            tvStatus.setBackgroundResource(R.drawable.bg_status_buka)
        } else {
            tvStatus.text = "TUTUP"
            tvStatus.setTextColor(
                android.graphics.Color.parseColor("#D32F2F")
            )
            tvStatus.setBackgroundResource(R.drawable.bg_status_tutup)
        }
    }

    private fun konversiKeMenit(jam: String): Int? {
        return try {
            val bagian = jam.trim()
                .replace(".", ":")
                .split(":")

            if (bagian.size != 2) return null

            val jamAngka = bagian[0].toInt()
            val menitAngka = bagian[1].toInt()

            if (jamAngka !in 0..23 || menitAngka !in 0..59) {
                return null
            }

            jamAngka * 60 + menitAngka
        } catch (e: Exception) {
            null
        }
    }

    private fun loadLokasiSaatIni(
        tvLokasi: TextView
    ) {
        val uid = auth.currentUser?.uid ?: run {
            tvLokasi.text = "Belum ada lokasi dipilih"
            return
        }

        db.collection("users")
            .document(uid)
            .collection("locations")
            .whereEqualTo("isSelected", true)
            .get()
            .addOnSuccessListener { result ->
                // Jangan timpa lokasi baru dengan lokasi utama yang lama
                if (lokasiDariPemesananSudahDipilih) {
                    return@addOnSuccessListener
                }
                if (!isAdded) return@addOnSuccessListener

                if (result.isEmpty) {
                    tvLokasi.text =
                        "Belum ada lokasi dipilih"
                    return@addOnSuccessListener
                }

                val doc = result.documents[0]

                lokasiTerpilihId = doc.id

                namaLokasiTerpilih =
                    doc.getString("namaLokasi").orEmpty()

                alamatLokasiTerpilih =
                    doc.getString("alamat").orEmpty()

                patokanLokasiTerpilih =
                    doc.getString("patokan").orEmpty()

                teleponLokasiTerpilih =
                    doc.getString("telepon").orEmpty()

                latitudeLokasiTerpilih =
                    doc.getDouble("latitude") ?: 0.0

                longitudeLokasiTerpilih =
                    doc.getDouble("longitude") ?: 0.0

                tvLokasi.text =
                    "$namaLokasiTerpilih\n$alamatLokasiTerpilih\nPatokan: $patokanLokasiTerpilih"
            }
            .addOnFailureListener {
                if (lokasiDariPemesananSudahDipilih) {
                    return@addOnFailureListener
                }
                if (!isAdded) return@addOnFailureListener

                tvLokasi.text =
                    "Gagal memuat lokasi"
            }
    }
}
