package com.example.mekanikgo.ui_pelanggan.form_pemesanan

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PesananBerhasilFragment :
    Fragment(R.layout.fragment_pesanan_berhasil) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val tvKodePesanan =
            view.findViewById<TextView>(R.id.tvKodePesanan)

        val tvWaktuPesanan =
            view.findViewById<TextView>(R.id.tvWaktuPesanan)

        val tvNamaBengkel =
            view.findViewById<TextView>(R.id.tvNamaBengkel)

        val tvAlamatBengkel =
            view.findViewById<TextView>(R.id.tvAlamatBengkel)

        val imgBengkel =
            view.findViewById<ImageView>(R.id.imgBengkelBerhasil)

        val tvStatusBengkel =
            view.findViewById<TextView>(R.id.tvStatusBengkelBerhasil)

        val layoutJamOperasional =
            view.findViewById<LinearLayout>(
                R.id.layoutJamOperasionalBerhasil
            )

        val tvJamOperasional =
            view.findViewById<TextView>(
                R.id.tvJamOperasionalBerhasil
            )

        val kodePesanan =
            arguments?.getString("kodePesanan") ?: "-"

        val waktuPesanan =
            arguments?.getLong("waktuPesanan") ?: 0L

        val namaBengkel =
            arguments?.getString("namaBengkel") ?: "-"

        val alamatBengkel =
            arguments?.getString("alamatBengkel") ?: "-"

        val jamBuka =
            arguments?.getString("jamBuka") ?: ""

        val jamTutup =
            arguments?.getString("jamTutup") ?: ""

        // INFORMASI PESANAN

        tvKodePesanan.text = kodePesanan

        val format = SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale("id")
        )

        tvWaktuPesanan.text =
            format.format(Date(waktuPesanan))

        // INFORMASI BENGKEL

        tvNamaBengkel.text = namaBengkel
        tvAlamatBengkel.text = alamatBengkel

        when (namaBengkel) {
            "Prima Jaya Service" -> {
                imgBengkel.setImageResource(R.drawable.bengkel_prima)
            }

            "Rezeki Motor" -> {
                imgBengkel.setImageResource(R.drawable.bengkel_rezeki)
            }

            "GALA Auto Service" -> {
                imgBengkel.setImageResource(R.drawable.bengkel_gala)
            }

            else -> {
                imgBengkel.setImageResource(R.drawable.bengkel_prima)
            }
        }

        // JAM OPERASIONAL DAN STATUS BENGKEL

        if (jamBuka.isNotBlank() && jamTutup.isNotBlank()) {

            tvJamOperasional.text = "$jamBuka – $jamTutup"
            layoutJamOperasional.visibility = View.VISIBLE

            perbaruiStatusBengkel(
                tvStatusBengkel,
                jamBuka,
                jamTutup
            )

        } else {
            tvStatusBengkel.visibility = View.GONE
            layoutJamOperasional.visibility = View.GONE
        }

        // TOMBOL KEMBALI KE BERANDA

        view.findViewById<Button>(
            R.id.btnKembaliHome
        ).setOnClickListener {
            findNavController().navigate(
                R.id.action_pesananBerhasilFragment_to_homeFragment
            )
        }

        // TOMBOL LIHAT PESANAN

        view.findViewById<Button>(
            R.id.btnLihatPesanan
        ).setOnClickListener {
            findNavController().navigate(
                R.id.action_pesananBerhasilFragment_to_pesananFragment
            )
        }
    }

    // STATUS BUKA / TUTUP BENGKEL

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

        tvStatus.visibility = View.VISIBLE

        if (sedangBuka) {
            tvStatus.text = "BUKA"
            tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            tvStatus.setBackgroundResource(R.drawable.bg_status_buka)
        } else {
            tvStatus.text = "TUTUP"
            tvStatus.setTextColor(Color.parseColor("#C62828"))
            tvStatus.setBackgroundResource(R.drawable.bg_status_tutup)
        }
    }

    // KONVERSI JAM MENJADI MENIT

    private fun konversiKeMenit(jam: String): Int? {
        return try {
            val bagian = jam.trim()
                .replace(".", ":")
                .split(":")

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
