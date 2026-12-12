package com.example.mekanikgo.ui_pelanggan.informasi_bengkel

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import java.text.NumberFormat
import java.util.Locale

class DetailLayananFragment :
    Fragment(R.layout.fragment_detail_layanan) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Menghubungkan komponen tampilan
        val tvNamaBengkel =
            view.findViewById<TextView>(
                R.id.tvNamaBengkelDetailLayanan
            )

        val tvNamaLayanan =
            view.findViewById<TextView>(
                R.id.tvNamaLayananDetail
            )

        val btnBack =
            view.findViewById<ImageButton>(
                R.id.btnBackDetailLayanan
            )

        val btnPilihLayanan =
            view.findViewById<Button>(
                R.id.btnPilihLayanan
            )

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

        // Data layanan yang dipilih
        val layananId =
            arguments?.getString("layananId").orEmpty()

        val namaLayanan =
            arguments?.getString("namaLayanan").orEmpty()

        val deskripsi =
            arguments?.getString("deskripsi").orEmpty()

        val harga =
            arguments?.getDouble("harga") ?: 0.0

        val estimasiDurasi =
            arguments?.getDouble("estimasiDurasi") ?: 0.0

        // Menampilkan nama bengkel dan layanan
        tvNamaBengkel.text = namaBengkel
        tvNamaLayanan.text = namaLayanan

        // Mengisi informasi detail layanan
        view.findViewById<TextView>(
            R.id.tvDeskripsiLayanan
        )?.text = deskripsi.ifBlank {
            "Deskripsi layanan belum tersedia."
        }

        view.findViewById<TextView>(
            R.id.tvHargaLayanan
        )?.text = if (harga > 0) {
            "Rp ${NumberFormat.getNumberInstance(
                Locale("id", "ID")
            ).format(harga)}"
        } else {
            "Harga belum ditentukan"
        }

        view.findViewById<TextView>(
            R.id.tvEstimasiDurasi
        )?.text = if (estimasiDurasi > 0) {
            "${estimasiDurasi.toInt()} menit"
        } else {
            "Belum ditentukan"
        }

        // Tombol kembali
        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Tombol memilih layanan
        btnPilihLayanan.setOnClickListener {
            if (
                bengkelId.isBlank() ||
                namaBengkel.isBlank() ||
                namaLayanan.isBlank()
            ) {
                Toast.makeText(
                    requireContext(),
                    "Informasi layanan belum lengkap.",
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

                // Meneruskan layanan yang dipilih
                putString("layananId", layananId)
                putString("layananTerpilih", namaLayanan)
                putString("namaLayanan", namaLayanan)
                putString("deskripsiLayanan", deskripsi)
                putDouble("hargaLayanan", harga)
                putDouble("estimasiDurasi", estimasiDurasi)

                // Kompatibilitas sementara dengan form lama
                putStringArrayList(
                    "layanan",
                    arrayListOf(namaLayanan)
                )
            }

            findNavController().navigate(
                R.id.action_detailLayananFragment_to_pemesananFragment,
                bundle
            )
        }
    }
}
