package com.example.mekanikgo.ui_pelanggan.informasi_bengkel

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.example.mekanikgo.model.Bengkel
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DetailBengkelFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var imgBengkel: ImageView
    private lateinit var tvNamaBengkel: TextView
    private lateinit var tvAlamat: TextView
    private lateinit var tvJamOperasional: TextView
    private lateinit var tvHariOperasional: TextView
    private lateinit var tvStatusBuka: TextView
    private lateinit var tvRating: TextView
    private lateinit var tvJumlahUlasan: TextView
    private lateinit var tvTentang: TextView
    private lateinit var btnLihatSelengkapnya: TextView

    private lateinit var tvJenisBengkel: TextView
    private lateinit var layoutLayanan: LinearLayout
    private lateinit var btnLihatSemuaLayanan: TextView

    private lateinit var layoutUlasan: LinearLayout
    private lateinit var btnLihatSemuaUlasan: TextView

    // Data yang akan dikirim ke Pemesanan
    private var idBengkelDipilih = ""
    private var namaBengkelDipilih = ""
    private var alamatBengkelDipilih = ""
    private var jamBukaDipilih = ""
    private var jamTutupDipilih = ""
    private var layananDipilih = ArrayList<String>()

    private var semuaLayanan = listOf<String>()
    private var tentangDiperluas = false
    private var layananDiperluas = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_detail_bengkel,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        imgBengkel =
            view.findViewById(R.id.imgBengkel)

        tvNamaBengkel =
            view.findViewById(R.id.tvNamaBengkel)

        tvAlamat =
            view.findViewById(R.id.tvAlamat)

        tvJamOperasional =
            view.findViewById(R.id.tvJamOperasional)

        tvHariOperasional =
            view.findViewById(R.id.tvHariOperasional)

        tvStatusBuka =
            view.findViewById(R.id.tvStatusBuka)

        tvRating =
            view.findViewById(R.id.tvRating)

        tvJumlahUlasan =
            view.findViewById(R.id.tvJumlahUlasan)

        tvTentang =
            view.findViewById(R.id.tvTentang)

        btnLihatSelengkapnya =
            view.findViewById(R.id.btnLihatSelengkapnya)

        tvJenisBengkel =
            view.findViewById(R.id.tvJenisBengkel)

        layoutLayanan =
            view.findViewById(R.id.layoutLayanan)

        btnLihatSemuaLayanan =
            view.findViewById(R.id.btnLihatSemuaLayanan)

        layoutUlasan =
            view.findViewById(R.id.layoutUlasan)

        btnLihatSemuaUlasan =
            view.findViewById(R.id.btnLihatSemuaUlasan)

        val btnBack =
            view.findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        val btnPesanSekarang =
            view.findViewById<Button>(R.id.btnPesanSekarang)

        val bengkelId =
            arguments?.getString("bengkelId")

        if (bengkelId != null) {
            loadDetailBengkel(bengkelId)
        }

        // =========================
        // TENTANG BENGKEL
        // =========================

        btnLihatSelengkapnya.setOnClickListener {

            tentangDiperluas = !tentangDiperluas

            if (tentangDiperluas) {

                tvTentang.maxLines = Integer.MAX_VALUE
                btnLihatSelengkapnya.text =
                    "Tutup"

            } else {

                tvTentang.maxLines = 4
                btnLihatSelengkapnya.text =
                    "Lihat selengkapnya ›"
            }
        }

        // =========================
        // LAYANAN
        // =========================

        btnLihatSemuaLayanan.setOnClickListener {

            layananDiperluas = !layananDiperluas

            tampilkanLayanan(
                semuaLayanan,
                layananDiperluas
            )

            if (layananDiperluas) {
                btnLihatSemuaLayanan.text =
                    "Tampilkan lebih sedikit"
            } else {
                btnLihatSemuaLayanan.text =
                    "Lihat semua layanan ›"
            }
        }

        // =========================
        // ULASAN
        // =========================

        btnLihatSemuaUlasan.setOnClickListener {

            val bengkelId =
                arguments?.getString("bengkelId")

            if (bengkelId.isNullOrBlank()) {
                return@setOnClickListener
            }

            val bundle = Bundle().apply {

                putString(
                    "bengkelId",
                    bengkelId
                )

                putString(
                    "namaBengkel",
                    namaBengkelDipilih
                )
            }

            findNavController().navigate(
                R.id.action_detailBengkelFragment_to_semuaUlasanBengkelFragment,
                bundle
            )
        }

        // =========================
        // PESAN
        // =========================


        btnPesanSekarang.setOnClickListener {

            if (idBengkelDipilih.isBlank()) {
                Toast.makeText(
                    requireContext(),
                    "Data bengkel belum tersedia. Coba lagi.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val bundle = Bundle().apply {
                putString(
                    "bengkelId",
                    idBengkelDipilih
                )
            }

            findNavController().navigate(
                R.id.action_detailBengkelFragment_to_daftarLayananBengkelFragment,
                bundle
            )
        }

    }

    // =========================================================
    // LOAD DETAIL BENGKEL
    // =========================================================

    private fun loadDetailBengkel(id: String) {

        db.collection("bengkel")
            .document(id)
            .get()
            .addOnSuccessListener { document ->

                val bengkel =
                    document.toObject(Bengkel::class.java)

                if (bengkel != null) {

                    // =========================
                    // SIMPAN DATA BOOKING
                    // =========================

                    idBengkelDipilih =
                        document.id

                    namaBengkelDipilih =
                        bengkel.namaBengkel

                    alamatBengkelDipilih =
                        bengkel.alamat

                    jamBukaDipilih =
                        bengkel.jamBuka

                    jamTutupDipilih =
                        bengkel.jamTutup

                    layananDipilih =
                        ArrayList(bengkel.layanan)

                    // =========================
                    // DATA UTAMA
                    // =========================

                    tvNamaBengkel.text =
                        bengkel.namaBengkel

                    tvAlamat.text =
                        bengkel.alamat

                    tvJenisBengkel.text =
                        "Bengkel ${bengkel.jenisBengkel}"

                    tvJamOperasional.text =
                        "${bengkel.jamBuka} - ${bengkel.jamTutup}"

                    tvHariOperasional.text =
                        bengkel.hariOperasional.ifBlank {
                            "Setiap Hari"
                        }

                    // =========================
                    // STATUS BUKA / TUTUP
                    // =========================

                    tampilkanStatusBengkel(
                        bengkel.hariOperasional,
                        bengkel.jamBuka,
                        bengkel.jamTutup
                    )

                    // =========================
                    // TENTANG
                    // =========================

                    tvTentang.text =
                        bengkel.tentang

                    tvTentang.maxLines = 4
                    btnLihatSelengkapnya.visibility =
                        if (bengkel.tentang.isNotBlank())
                            View.VISIBLE
                        else
                            View.GONE

                    // =========================
                    // LAYANAN
                    // =========================

                    semuaLayanan =
                        bengkel.layanan

                    tampilkanLayanan(
                        semuaLayanan,
                        false
                    )

                    // =========================
                    // FOTO
                    // =========================

                    when (bengkel.fotoBengkel) {

                        "prima_jaya" -> {
                            imgBengkel.setImageResource(
                                R.drawable.bengkel_prima
                            )
                        }

                        "rezeki_motor" -> {
                            imgBengkel.setImageResource(
                                R.drawable.bengkel_rezeki
                            )
                        }

                        "gala_auto" -> {
                            imgBengkel.setImageResource(
                                R.drawable.bengkel_gala
                            )
                        }

                        else -> {
                            imgBengkel.setImageResource(
                                R.drawable.prima_jaya
                            )
                        }
                    }

                    // =========================
                    // LOAD RATING
                    // =========================

                    loadRatingBengkel(
                        document.id
                    )
                }
            }

            .addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    "Gagal mengambil detail bengkel",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // =========================================================
    // RATING BENGKEL
    // =========================================================

    private fun loadRatingBengkel(
        bengkelId: String
    ) {

        db.collection("rating")
            .whereEqualTo(
                "bengkelId",
                bengkelId
            )
            .get()
            .addOnSuccessListener { result ->

                if (result.isEmpty) {

                    tvRating.text = "⭐ -"
                    tvJumlahUlasan.text =
                        "Belum ada ulasan"

                    layoutUlasan.removeAllViews()

                    return@addOnSuccessListener
                }

                var totalRating = 0.0

                for (doc in result.documents) {

                    totalRating +=
                        doc.getDouble("rating") ?: 0.0
                }

                val rataRata =
                    totalRating / result.size()

                tvRating.text =
                    "⭐ ${String.format(Locale.US, "%.1f", rataRata)}"

                tvJumlahUlasan.text =
                    "${result.size()} ulasan"

                // Tampilkan dua ulasan terbaru
                val ulasanTerbaru =
                    result.documents
                        .sortedByDescending {
                            it.getLong("waktu") ?: 0L
                        }
                        .take(2)

                tampilkanUlasan(
                    ulasanTerbaru
                )
            }
            .addOnFailureListener {

                tvRating.text = "⭐ -"
                tvJumlahUlasan.text =
                    "Belum ada ulasan"
            }
    }

    // =========================================================
    // TAMPILKAN 2 ULASAN
    // =========================================================

    private fun tampilkanUlasan(
        daftarUlasan: List<com.google.firebase.firestore.DocumentSnapshot>
    ) {

        layoutUlasan.removeAllViews()

        if (daftarUlasan.isEmpty()) {
            return
        }

        for (doc in daftarUlasan) {

            val userId =
                doc.getString("userId") ?: ""

            val rating =
                doc.getDouble("rating") ?: 0.0

            val ulasan =
                doc.getString("ulasan") ?: ""

            val waktu =
                doc.getLong("waktu") ?: 0L

            val card =
                LinearLayout(requireContext()).apply {

                    orientation =
                        LinearLayout.VERTICAL

                    setPadding(
                        14,
                        12,
                        14,
                        12
                    )

                    setBackgroundColor(
                        Color.parseColor("#FAFAFA")
                    )
                }

            val nama =
                TextView(requireContext()).apply {

                    text = "Pelanggan"
                    textSize = 13f
                    setTextColor(
                        Color.parseColor("#222222")
                    )
                    setTypeface(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                    )
                }

            val info =
                TextView(requireContext()).apply {

                    text =
                        "⭐ ${String.format(Locale.US, "%.1f", rating)}"

                    textSize = 12f
                    setTextColor(
                        Color.parseColor("#F4B400")
                    )

                    setPadding(
                        0,
                        4,
                        0,
                        3
                    )
                }

            val isi =
                TextView(requireContext()).apply {

                    text =
                        if (ulasan.isBlank())
                            "Tidak ada ulasan tertulis."
                        else
                            ulasan

                    textSize = 12f

                    setTextColor(
                        Color.parseColor("#666666")
                    )

                    maxLines = 2
                    ellipsize =
                        android.text.TextUtils.TruncateAt.END
                }

            card.addView(nama)
            card.addView(info)
            card.addView(isi)

            val params =
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

            params.bottomMargin = 8

            layoutUlasan.addView(
                card,
                params
            )

            // Ambil nama customer
            if (userId.isNotBlank()) {

                db.collection("users")
                    .document(userId)
                    .get()
                    .addOnSuccessListener { userDoc ->

                        val namaLengkap =
                            userDoc.getString(
                                "namaLengkap"
                            )

                        if (!namaLengkap.isNullOrBlank()) {
                            nama.text =
                                namaLengkap
                        }
                    }
            }
        }
    }

    // =========================================================
    // LAYANAN DALAM BENTUK CHIP
    // =========================================================

    private fun tampilkanLayanan(
        layanan: List<String>,
        tampilkanSemua: Boolean
    ) {

        layoutLayanan.removeAllViews()

        if (layanan.isEmpty()) {

            btnLihatSemuaLayanan.visibility =
                View.GONE

            return
        }

        val jumlahTampil =
            if (tampilkanSemua)
                layanan.size
            else
                minOf(6, layanan.size)

        val data =
            layanan.take(jumlahTampil)

        // Buat baris
        var currentRow: LinearLayout? = null

        for ((index, item) in data.withIndex()) {

            if (index % 2 == 0) {

                currentRow =
                    LinearLayout(requireContext()).apply {

                        orientation =
                            LinearLayout.HORIZONTAL

                        gravity =
                            Gravity.CENTER_VERTICAL

                        layoutParams =
                            LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )

                        setPadding(
                            0,
                            0,
                            0,
                            7
                        )
                    }

                layoutLayanan.addView(
                    currentRow
                )
            }

            val chip =
                TextView(requireContext()).apply {

                    text = item

                    textSize = 11f

                    setTextColor(
                        Color.parseColor("#444444")
                    )

                    setTypeface(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                    )

                    gravity =
                        Gravity.CENTER

                    setPadding(
                        12,
                        9,
                        12,
                        9
                    )

                    background =
                        ContextCompat.getDrawable(
                            requireContext(),
                            R.drawable.bg_layanan_chip
                        )
                }

            val params =
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )

            params.marginEnd = 6

            currentRow?.addView(
                chip,
                params
            )
        }

        if (layanan.size > 6) {

            btnLihatSemuaLayanan.visibility =
                View.VISIBLE

            btnLihatSemuaLayanan.text =
                if (tampilkanSemua)
                    "Tampilkan lebih sedikit"
                else
                    "Lihat semua layanan ›"

        } else {

            btnLihatSemuaLayanan.visibility =
                View.GONE
        }
    }

    // =========================================================
    // STATUS BENGKEL
    // =========================================================

    private fun tampilkanStatusBengkel(
        hariOperasional: String,
        jamBuka: String,
        jamTutup: String
    ) {

        val sekarang =
            Calendar.getInstance()

        val hariSekarang =
            when (
                sekarang.get(Calendar.DAY_OF_WEEK)
            ) {

                Calendar.MONDAY ->
                    "Senin"

                Calendar.TUESDAY ->
                    "Selasa"

                Calendar.WEDNESDAY ->
                    "Rabu"

                Calendar.THURSDAY ->
                    "Kamis"

                Calendar.FRIDAY ->
                    "Jumat"

                Calendar.SATURDAY ->
                    "Sabtu"

                Calendar.SUNDAY ->
                    "Minggu"

                else ->
                    ""
            }

        val hariAktif =
            cekHariOperasional(
                hariOperasional,
                hariSekarang
            )

        val formatJam =
            SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            )

        val jamSekarang =
            formatJam.format(
                sekarang.time
            )

        val sedangBuka =
            hariAktif &&
                    jamDalamRentang(
                        jamSekarang,
                        jamBuka,
                        jamTutup
                    )

        if (sedangBuka) {

            tvStatusBuka.text = "Buka"
            tvStatusBuka.setTextColor(
                Color.parseColor("#43A047")
            )

        } else {

            tvStatusBuka.text = "Tutup"
            tvStatusBuka.setTextColor(
                Color.parseColor("#E53935")
            )
        }
    }

    private fun cekHariOperasional(
        jadwal: String,
        hariSekarang: String
    ): Boolean {

        if (
            jadwal.equals(
                "Setiap Hari",
                ignoreCase = true
            )
        ) {
            return true
        }

        val teks =
            jadwal
                .replace(" ", "")
                .replace("–", "-")
                .replace("—", "-")

        if (teks.contains("-")) {

            val bagian =
                teks.split("-")

            if (bagian.size == 2) {

                val urutanHari =
                    listOf(
                        "Senin",
                        "Selasa",
                        "Rabu",
                        "Kamis",
                        "Jumat",
                        "Sabtu",
                        "Minggu"
                    )

                val awal =
                    urutanHari.indexOf(
                        bagian[0]
                    )

                val akhir =
                    urutanHari.indexOf(
                        bagian[1]
                    )

                val sekarang =
                    urutanHari.indexOf(
                        hariSekarang
                    )

                if (
                    awal >= 0 &&
                    akhir >= 0 &&
                    sekarang >= 0
                ) {

                    return if (awal <= akhir) {
                        sekarang in awal..akhir
                    } else {
                        sekarang >= awal ||
                                sekarang <= akhir
                    }
                }
            }
        }

        return teks.contains(
            hariSekarang,
            ignoreCase = true
        )
    }

    private fun jamDalamRentang(
        sekarang: String,
        buka: String,
        tutup: String
    ): Boolean {

        return try {

            val sekarangMenit =
                ubahKeMenit(sekarang)

            val bukaMenit =
                ubahKeMenit(buka)

            val tutupMenit =
                ubahKeMenit(tutup)

            sekarangMenit in bukaMenit..tutupMenit

        } catch (e: Exception) {

            false
        }
    }

    private fun ubahKeMenit(
        jam: String
    ): Int {

        val bagian =
            jam.split(":")

        val jamAngka =
            bagian[0].toInt()

        val menit =
            if (bagian.size > 1)
                bagian[1].toInt()
            else
                0

        return (
                jamAngka * 60
                ) + menit
    }
}