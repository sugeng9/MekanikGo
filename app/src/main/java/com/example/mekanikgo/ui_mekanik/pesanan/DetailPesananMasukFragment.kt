package com.example.mekanikgo.ui_mekanik.pesanan

import android.graphics.BitmapFactory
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
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import java.net.HttpURLConnection
import java.net.URL

class DetailPesananMasukFragment :
    Fragment(R.layout.fragment_detail_pesanan_masuk) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val tvKodePesanan =
            view.findViewById<TextView>(R.id.tvKodePesanan)

        val tvNamaPelanggan =
            view.findViewById<TextView>(R.id.tvNamaPelanggan)

        val tvNoTelepon =
            view.findViewById<TextView>(R.id.tvNoTeleponPelanggan)

        val imgFotoPelanggan =
            view.findViewById<ImageView>(R.id.imgFotoPelanggan)

        val tvLayanan =
            view.findViewById<TextView>(R.id.tvLayanan)

        val tvMerekKendaraan =
            view.findViewById<TextView>(R.id.tvMerekKendaraan)

        val tvModelKendaraan =
            view.findViewById<TextView>(R.id.tvModelKendaraan)

        val tvNomorPolisi =
            view.findViewById<TextView>(R.id.tvNomorPolisi)

        val tvKeluhan =
            view.findViewById<TextView>(R.id.tvKeluhan)

        val tvLokasi =
            view.findViewById<TextView>(R.id.tvLokasi)

        val tvJam =
            view.findViewById<TextView>(R.id.tvJam)

        val tvTanggal =
            view.findViewById<TextView>(R.id.tvTanggal)

        val tvCatatan =
            view.findViewById<TextView>(R.id.tvCatatan)

        val tvStatus =
            view.findViewById<TextView>(R.id.tvStatus)

        val btnTerima =
            view.findViewById<Button>(R.id.btnTerima)

        val btnTolak =
            view.findViewById<Button>(R.id.btnTolak)

        val btnBack =
            view.findViewById<ImageView>(R.id.btnBack)

        val bundle = arguments

        tvKodePesanan.text =
            bundle?.getString("kodePesanan") ?: "-"

        tvNamaPelanggan.text =
            bundle?.getString("nama") ?: "-"

        tvLayanan.text =
            bundle?.getString("layanan") ?: "-"

        tvMerekKendaraan.text =
            bundle?.getString("merekKendaraan") ?: "-"

        tvModelKendaraan.text =
            bundle?.getString("modelKendaraan") ?: ""

        tvNomorPolisi.text =
            bundle?.getString("nomorPolisi") ?: ""

        tvKeluhan.text =
            bundle?.getString("keluhan") ?: "-"

        tvCatatan.text =
            bundle?.getString("catatan") ?: "-"

        tvLokasi.text =
            bundle?.getString("lokasi") ?: "-"

        tvTanggal.text =
            bundle?.getString("tanggal") ?: "-"

        tvJam.text =
            bundle?.getString("jam") ?: "-"

        tvStatus.text = "Menunggu Konfirmasi Bengkel"

        tvNoTelepon.text =
            bundle?.getString("noTelepon") ?: "-"

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        val userId = bundle?.getString("userId")

        if (!userId.isNullOrBlank()) {

            db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { user ->

                    if (!isAdded || !user.exists()) {
                        return@addOnSuccessListener
                    }

                    tvNamaPelanggan.text =
                        user.getString("namaLengkap")
                            ?: bundle?.getString("nama")
                                    ?: "-"

                    tvNoTelepon.text =
                        user.getString("noTelepon") ?: "-"

                    val fotoProfil =
                        user.getString("fotoProfil")

                    if (!fotoProfil.isNullOrBlank()) {
                        muatFotoPelanggan(
                            fotoProfil,
                            imgFotoPelanggan
                        )
                    }
                }
        }

        // TOMBOL TERIMA PESANAN
        btnTerima.setOnClickListener {

            tampilkanDialogKonfirmasi(
                "Terima Pesanan",
                "Apakah Anda yakin ingin menerima pesanan ini?",
                "diproses"
            )
        }

        // TOMBOL TOLAK PESANAN
        btnTolak.setOnClickListener {

            tampilkanDialogKonfirmasi(
                "Tolak Pesanan",
                "Apakah Anda yakin ingin menolak pesanan ini?",
                "ditolak"
            )
        }
    }

    private fun muatFotoPelanggan(
        fotoUrl: String,
        imageView: ImageView
    ) {

        Thread {

            var connection: HttpURLConnection? = null

            try {
                val url = URL(fotoUrl)

                connection =
                    url.openConnection() as HttpURLConnection

                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.doInput = true
                connection.connect()

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {

                    val bitmap = BitmapFactory.decodeStream(
                        connection.inputStream
                    )

                    activity?.runOnUiThread {

                        if (isAdded && bitmap != null) {
                            imageView.setImageBitmap(bitmap)
                        }
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()

            } finally {
                connection?.disconnect()
            }

        }.start()
    }

    private fun tampilkanDialogKonfirmasi(
        judul: String,
        pesan: String,
        statusBaru: String
    ) {

        AlertDialog.Builder(requireContext())
            .setTitle(judul)
            .setMessage(pesan)
            .setPositiveButton("Ya") { _, _ ->

                updateStatusPesanan(statusBaru)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateStatusPesanan(
        statusBaru: String
    ) {

        val idPesanan =
            arguments?.getString("id") ?: return

        val userId =
            arguments?.getString("userId") ?: return

        val mekanikId =
            auth.currentUser?.uid ?: return

        // JIKA MEKANIK MENOLAK PESANAN
        if (statusBaru == "ditolak") {

            val pesananRef =
                db.collection("pesanan")
                    .document(idPesanan)

            db.runTransaction { transaction ->

                val snapshot =
                    transaction.get(pesananRef)

                val statusSekarang =
                    snapshot.getString("status")

                if (statusSekarang == "menunggu") {

                    transaction.update(
                        pesananRef,
                        mapOf(
                            "status" to "ditolak",
                            "mekanikId" to mekanikId
                        )
                    )

                    true

                } else {
                    false
                }

            }.addOnSuccessListener { berhasil ->

                if (berhasil) {

                    val notif = hashMapOf(
                        "userId" to userId,
                        "bengkelId" to arguments?.getString("bengkelId"),
                        "pesananId" to idPesanan,
                        "judul" to "Bengkel menolak pesanan",
                        "pesan" to "Maaf, pesanan Anda ditolak oleh bengkel.",
                        "kategori" to "pesanan",
                        "statusPesanan" to "ditolak",
                        "waktu" to System.currentTimeMillis(),
                        "dibaca" to false
                    )

                    db.collection("notifikasi")
                        .add(notif)

                    Toast.makeText(
                        requireContext(),
                        "Pesanan berhasil ditolak",
                        Toast.LENGTH_SHORT
                    ).show()

                    findNavController().popBackStack()

                } else {

                    Toast.makeText(
                        requireContext(),
                        "Pesanan ini sudah ditangani oleh mekanik lain.",
                        Toast.LENGTH_LONG
                    ).show()
                }

            }.addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    it.message,
                    Toast.LENGTH_SHORT
                ).show()
            }

            return
        }

        // JIKA MEKANIK MENERIMA PESANAN
        if (statusBaru == "diproses") {

            val pesananRef =
                db.collection("pesanan")
                    .document(idPesanan)

            db.runTransaction { transaction ->

                val snapshot =
                    transaction.get(pesananRef)

                val statusSekarang =
                    snapshot.getString("status")

                if (statusSekarang == "menunggu") {

                    transaction.update(
                        pesananRef,
                        mapOf(
                            "status" to "diproses",
                            "mekanikId" to mekanikId
                        )
                    )

                    true

                } else {
                    false
                }

            }.addOnSuccessListener { berhasil ->

                if (berhasil) {

                    val notif = hashMapOf(
                        "userId" to userId,
                        "bengkelId" to arguments?.getString("bengkelId"),
                        "pesananId" to idPesanan,
                        "judul" to "Pesanan diterima dan diproses",
                        "pesan" to "Pesanan Anda telah diterima, mekanik akan ke lokasi dan mengerjakan servis.",
                        "kategori" to "pesanan",
                        "statusPesanan" to "diproses",
                        "waktu" to System.currentTimeMillis(),
                        "dibaca" to false
                    )

                    db.collection("notifikasi")
                        .add(notif)

                    Toast.makeText(
                        requireContext(),
                        "Pesanan berhasil diterima",
                        Toast.LENGTH_SHORT
                    ).show()

                    findNavController().popBackStack()

                } else {

                    Toast.makeText(
                        requireContext(),
                        "Pesanan ini sudah ditangani oleh mekanik lain.",
                        Toast.LENGTH_LONG
                    ).show()
                }

            }.addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    it.message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
