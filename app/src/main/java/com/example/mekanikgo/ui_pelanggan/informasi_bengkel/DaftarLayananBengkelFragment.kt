package com.example.mekanikgo.ui_pelanggan.informasi_bengkel

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class DaftarLayananBengkelFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var tvNamaBengkel: TextView
    private lateinit var tvAlamatBengkel: TextView
    private lateinit var tvJumlahLayanan: TextView
    private lateinit var tvJamOperasional: TextView
    private lateinit var tvStatusBengkel: TextView
    private lateinit var imgBengkel: ImageView
    private lateinit var layoutDaftarLayanan: LinearLayout
    private lateinit var etCariLayanan: EditText

    private var bengkelId = ""
    private var namaBengkel = ""
    private var alamatBengkel = ""
    private var jamBuka = ""
    private var jamTutup = ""

    private data class LayananBengkel(
        val id: String,
        val namaLayanan: String,
        val deskripsi: String,
        val harga: Double,
        val jenisKendaraan: String,
        val estimasiDurasi: Double
    )

    private var daftarLayanan = listOf<LayananBengkel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_daftar_layanan_bengkel,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        tvNamaBengkel =
            view.findViewById(R.id.tvNamaBengkelLayanan)

        tvAlamatBengkel =
            view.findViewById(R.id.tvAlamatBengkelLayanan)

        tvJamOperasional =
            view.findViewById(R.id.tvJamOperasionalLayanan)

        tvStatusBengkel =
            view.findViewById(R.id.tvStatusBengkel)

        imgBengkel =
            view.findViewById(R.id.imgBengkelLayanan)

        tvJumlahLayanan =
            view.findViewById(R.id.tvJumlahLayanan)

        layoutDaftarLayanan =
            view.findViewById(R.id.layoutDaftarLayanan)

        etCariLayanan =
            view.findViewById(R.id.etCariLayanan)

        view.findViewById<ImageView>(
            R.id.btnBackLayanan
        ).setOnClickListener {
            findNavController().navigateUp()
        }

        etCariLayanan.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) = Unit

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                tampilkanDaftarLayanan()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        bengkelId = arguments?.getString("bengkelId").orEmpty()

        if (bengkelId.isBlank()) {
            Toast.makeText(
                requireContext(),
                "Data bengkel tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()

            findNavController().navigateUp()
            return
        }

        muatDataBengkel()
    }

    private fun muatDataBengkel() {
        db.collection("bengkel")
            .document(bengkelId)
            .get()
            .addOnSuccessListener { document ->

                if (!isAdded) return@addOnSuccessListener

                if (!document.exists()) {
                    tvJumlahLayanan.text =
                        "Data bengkel tidak ditemukan."
                    return@addOnSuccessListener
                }

                namaBengkel =
                    document.getString("namaBengkel").orEmpty()

                alamatBengkel =
                    document.getString("alamat").orEmpty()

                jamBuka =
                    document.getString("jamBuka").orEmpty()

                jamTutup =
                    document.getString("jamTutup").orEmpty()

                tvNamaBengkel.text = namaBengkel
                tvAlamatBengkel.text = alamatBengkel

// Menampilkan foto sesuai nama bengkel
                when (namaBengkel.trim()) {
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
                        imgBengkel.setImageResource(R.drawable.bengkel_rezeki)
                    }
                }

                if (jamBuka.isNotBlank() && jamTutup.isNotBlank()) {
                    tvJamOperasional.text = "$jamBuka – $jamTutup"
                    tvJamOperasional.visibility = View.VISIBLE

                    perbaruiStatusBengkel()
                } else {
                    tvJamOperasional.visibility = View.GONE
                    tvStatusBengkel.visibility = View.GONE
                }

                muatDaftarLayanan()
            }
            .addOnFailureListener {
                if (!isAdded) return@addOnFailureListener

                tvJumlahLayanan.text =
                    "Gagal memuat data bengkel."
            }
    }


    private fun perbaruiStatusBengkel() {
        val buka = konversiKeMenit(jamBuka)
        val tutup = konversiKeMenit(jamTutup)

        // Format jam tidak dikenali
        if (buka == null || tutup == null) {
            tvStatusBengkel.visibility = View.GONE
            return
        }

        val sekarang = java.util.Calendar.getInstance()
        val menitSekarang =
            sekarang.get(java.util.Calendar.HOUR_OF_DAY) * 60 +
                    sekarang.get(java.util.Calendar.MINUTE)

        val sedangBuka = if (buka < tutup) {
            menitSekarang >= buka && menitSekarang < tutup
        } else if (buka > tutup) {
            // Mendukung jam operasional melewati tengah malam
            menitSekarang >= buka || menitSekarang < tutup
        } else {
            false
        }

        tvStatusBengkel.visibility = View.VISIBLE

        if (sedangBuka) {
            tvStatusBengkel.text = "BUKA"
            tvStatusBengkel.setTextColor(Color.parseColor("#2E7D32"))
            tvStatusBengkel.setBackgroundResource(R.drawable.bg_status_buka)
        } else {
            tvStatusBengkel.text = "TUTUP"
            tvStatusBengkel.setTextColor(Color.parseColor("#D32F2F"))
            tvStatusBengkel.setBackgroundResource(R.drawable.bg_status_tutup)
        }
    }

    private fun konversiKeMenit(jam: String): Int? {
        return try {
            val bagian = jam.trim().replace(".", ":").split(":")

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


    private fun muatDaftarLayanan() {
        tvJumlahLayanan.text = "Memuat layanan..."
        layoutDaftarLayanan.removeAllViews()

        db.collection("layanan_bengkel")
            .whereEqualTo("bengkelId", bengkelId)
            .whereEqualTo("statusAktif", true)
            .get()
            .addOnSuccessListener { snapshot ->

                if (!isAdded) return@addOnSuccessListener

                daftarLayanan = snapshot.documents.mapNotNull { doc ->
                    val nama = doc.getString("namaLayanan")
                        ?.trim()
                        .orEmpty()

                    if (nama.isBlank()) {
                        null
                    } else {
                        LayananBengkel(
                            id = doc.id,
                            namaLayanan = nama,
                            deskripsi = doc.getString("deskripsi")
                                .orEmpty(),
                            harga = doc.getDouble("harga") ?: 0.0,
                            jenisKendaraan =
                                doc.getString("jenisKendaraan").orEmpty(),
                            estimasiDurasi =
                                doc.getDouble("estimasiDurasi") ?: 0.0
                        )
                    }
                }

                tampilkanDaftarLayanan()
            }
            .addOnFailureListener {
                if (!isAdded) return@addOnFailureListener

                tvJumlahLayanan.text =
                    "Gagal memuat layanan. Periksa koneksi internet."
            }
    }

    private fun tampilkanDaftarLayanan() {
        layoutDaftarLayanan.removeAllViews()

        val kataKunci = etCariLayanan.text
            .toString()
            .trim()
            .lowercase(Locale.getDefault())

        val layananDitampilkan = daftarLayanan.filter { layanan ->
            layanan.namaLayanan.lowercase(Locale.getDefault())
                .contains(kataKunci)
        }

        if (daftarLayanan.isEmpty()) {
            tvJumlahLayanan.text = "Belum ada layanan tersedia."
            return
        }

        tvJumlahLayanan.text = if (kataKunci.isBlank()) {
            "${daftarLayanan.size} layanan tersedia"
        } else {
            "${layananDitampilkan.size} layanan ditemukan"
        }

        if (layananDitampilkan.isEmpty()) {
            val tvKosong = TextView(requireContext()).apply {
                text = "Layanan tidak ditemukan."
                textSize = 14f
                setTextColor(Color.parseColor("#757575"))
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(24), dp(16), dp(24))
            }
            layoutDaftarLayanan.addView(tvKosong)
            return
        }

        layananDitampilkan.forEach { layanan ->

            val kartu = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(14), dp(12), dp(14))
                background = buatBackground(
                    Color.WHITE,
                    Color.parseColor("#FFD54F")
                )
                isClickable = true
                isFocusable = true
            }

            // Ikon gear seragam
            val wadahIkon = LinearLayout(requireContext()).apply {
                gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#FFF2CC"))
                    shape = GradientDrawable.OVAL
                }
                layoutParams = LinearLayout.LayoutParams(
                    dp(48),
                    dp(48)
                )
            }

            val ikonGear = ImageView(requireContext()).apply {
                setImageResource(R.drawable.ic_wrench)
                layoutParams = LinearLayout.LayoutParams(
                    dp(26),
                    dp(26)
                )
                contentDescription = "Ikon layanan"
            }

            wadahIkon.addView(ikonGear)

            // Judul, deskripsi, dan harga
            val kolomTeks = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    marginStart = dp(12)
                    marginEnd = dp(8)
                }
            }

            val tvNama = TextView(requireContext()).apply {
                text = layanan.namaLayanan
                textSize = 15f
                setTextColor(Color.parseColor("#121212"))
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }

            val tvDeskripsi = TextView(requireContext()).apply {
                text = layanan.deskripsi.ifBlank {
                    "Pilih untuk melihat detail layanan."
                }
                textSize = 12f
                setTextColor(Color.parseColor("#757575"))
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(0, dp(5), 0, 0)
            }

            val tvHarga = TextView(requireContext()).apply {
                text = if (layanan.harga > 0.0) {
                    "Harga mulai dari Rp ${
                        "%,.0f".format(Locale("id", "ID"), layanan.harga)
                            .replace(",", ".")
                    }"
                } else {
                    "Harga belum ditentukan"
                }
                textSize = 12f
                setTextColor(Color.parseColor("#B88600"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, dp(5), 0, 0)
            }

            kolomTeks.addView(tvNama)
            kolomTeks.addView(tvDeskripsi)
            kolomTeks.addView(tvHarga)

            // Panah di ujung kanan
            val ikonPanah = ImageView(requireContext()).apply {
                setImageResource(R.drawable.ic_chevron_right)
                layoutParams = LinearLayout.LayoutParams(
                    dp(22),
                    dp(22)
                )
                contentDescription = "Lihat detail layanan"
            }

            kartu.addView(wadahIkon)
            kartu.addView(kolomTeks)
            kartu.addView(ikonPanah)

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }

            layoutDaftarLayanan.addView(kartu, params)

            kartu.setOnClickListener {
                val bundle = Bundle().apply {
                    putString("bengkelId", bengkelId)
                    putString("namaBengkel", namaBengkel)
                    putString("alamatBengkel", alamatBengkel)
                    putString("jamBuka", jamBuka)
                    putString("jamTutup", jamTutup)

                    putString("layananId", layanan.id)
                    putString("namaLayanan", layanan.namaLayanan)
                    putString("deskripsi", layanan.deskripsi)
                    putDouble("harga", layanan.harga)
                    putString(
                        "jenisKendaraan",
                        layanan.jenisKendaraan
                    )
                    putDouble(
                        "estimasiDurasi",
                        layanan.estimasiDurasi
                    )
                }

                findNavController().navigate(
                    R.id.action_daftarLayananBengkelFragment_to_detailLayananFragment,
                    bundle
                )
            }
        }
    }

    private fun buatBackground(
        warna: Int,
        warnaGaris: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(warna)
            setStroke(dp(1), warnaGaris)
            cornerRadius = dp(16).toFloat()
        }
    }

    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}