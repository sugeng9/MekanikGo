package com.example.mekanikgo.util

import android.graphics.Color
import android.view.View
import android.widget.TextView
import com.example.mekanikgo.R
import java.util.Calendar

object BengkelHelper {

    fun konversiKeMenit(jam: String): Int? {
        return try {
            val bagian = jam.trim().replace(".", ":").split(":")
            if (bagian.size != 2) return null
            val jamAngka = bagian[0].toInt()
            val menitAngka = bagian[1].toInt()
            if (jamAngka !in 0..23 || menitAngka !in 0..59) return null
            jamAngka * 60 + menitAngka
        } catch (_: Exception) {
            null
        }
    }

    fun apakahBengkelBuka(jamBuka: String, jamTutup: String, menitSekarang: Int): Boolean {
        val buka = konversiKeMenit(jamBuka) ?: return false
        val tutup = konversiKeMenit(jamTutup) ?: return false
        if (buka == tutup) return false
        return if (buka < tutup) {
            menitSekarang in buka until tutup
        } else {
            menitSekarang >= buka || menitSekarang < tutup
        }
    }

    fun perbaruiStatusBengkel(
        tvStatus: TextView?,
        jamBuka: String,
        jamTutup: String,
        tutupTextColorHex: String = "#D32F2F"
    ) {
        if (tvStatus == null) return
        if (konversiKeMenit(jamBuka) == null || konversiKeMenit(jamTutup) == null) {
            tvStatus.visibility = View.GONE
            return
        }
        val sekarang = Calendar.getInstance()
        val menitSekarang =
            sekarang.get(Calendar.HOUR_OF_DAY) * 60 + sekarang.get(Calendar.MINUTE)
        tvStatus.visibility = View.VISIBLE
        if (apakahBengkelBuka(jamBuka, jamTutup, menitSekarang)) {
            tvStatus.text = "BUKA"
            tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            tvStatus.setBackgroundResource(R.drawable.bg_status_buka)
        } else {
            tvStatus.text = "TUTUP"
            tvStatus.setTextColor(Color.parseColor(tutupTextColorHex))
            tvStatus.setBackgroundResource(R.drawable.bg_status_tutup)
        }
    }

    fun gambarBengkelRes(namaBengkel: String): Int {
        return when (namaBengkel) {
            "Prima Jaya Service" -> R.drawable.bengkel_prima
            "Rezeki Motor" -> R.drawable.bengkel_rezeki
            "GALA Auto Service" -> R.drawable.bengkel_gala
            else -> R.drawable.bengkel_prima
        }
    }
}
