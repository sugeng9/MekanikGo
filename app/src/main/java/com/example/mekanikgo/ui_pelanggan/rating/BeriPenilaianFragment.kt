package com.example.mekanikgo.ui_pelanggan.rating

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class BeriPenilaianFragment :
    Fragment(R.layout.fragment_beri_penilaian) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var tvNamaBengkel: TextView
    private lateinit var tvKodePesanan: TextView
    private lateinit var etUlasan: EditText

    private lateinit var tvLabelRating: TextView

    private lateinit var tvStar1: TextView
    private lateinit var tvStar2: TextView
    private lateinit var tvStar3: TextView
    private lateinit var tvStar4: TextView
    private lateinit var tvStar5: TextView

    private lateinit var tvAspek1Star1: TextView
    private lateinit var tvAspek1Star2: TextView
    private lateinit var tvAspek1Star3: TextView
    private lateinit var tvAspek1Star4: TextView
    private lateinit var tvAspek1Star5: TextView

    private lateinit var tvAspek2Star1: TextView
    private lateinit var tvAspek2Star2: TextView
    private lateinit var tvAspek2Star3: TextView
    private lateinit var tvAspek2Star4: TextView
    private lateinit var tvAspek2Star5: TextView

    private lateinit var tvAspek3Star1: TextView
    private lateinit var tvAspek3Star2: TextView
    private lateinit var tvAspek3Star3: TextView
    private lateinit var tvAspek3Star4: TextView
    private lateinit var tvAspek3Star5: TextView

    private lateinit var btnKirimPenilaian: Button

    private var ratingUtama = 0
    private var ratingKetepatanWaktu = 0
    private var ratingKualitasPekerjaan = 0
    private var ratingKeramahan = 0

    // Menandakan rating sudah tersimpan di Firestore
    private var sudahMengirim = false

    // Menandakan user sedang mengedit rating
    private var modeEdit = false

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        tvNamaBengkel =
            view.findViewById(R.id.tvNamaBengkel)

        tvKodePesanan =
            view.findViewById(R.id.tvKodePesanan)

        etUlasan =
            view.findViewById(R.id.etUlasan)

        tvLabelRating =
            view.findViewById(R.id.tvLabelRating)

        btnKirimPenilaian =
            view.findViewById(R.id.btnKirimPenilaian)

        val btnBack =
            view.findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // ==========================================
        // DATA PESANAN
        // ==========================================

        val namaBengkel =
            arguments?.getString("namaBengkel")
                ?: "Nama Bengkel"

        val kodePesanan =
            arguments?.getString("kodePesanan")
                ?: "-"

        tvNamaBengkel.text = namaBengkel
        tvKodePesanan.text = kodePesanan

        // ==========================================
        // RATING UTAMA
        // ==========================================

        tvStar1 =
            view.findViewById(R.id.tvStar1)

        tvStar2 =
            view.findViewById(R.id.tvStar2)

        tvStar3 =
            view.findViewById(R.id.tvStar3)

        tvStar4 =
            view.findViewById(R.id.tvStar4)

        tvStar5 =
            view.findViewById(R.id.tvStar5)

        val starsUtama = listOf(
            tvStar1,
            tvStar2,
            tvStar3,
            tvStar4,
            tvStar5
        )

        starsUtama.forEachIndexed { index, star ->

            star.setOnClickListener {

                if (sudahMengirim && !modeEdit) {
                    return@setOnClickListener
                }

                ratingUtama = index + 1

                updateStars(
                    starsUtama,
                    ratingUtama
                )

                tvLabelRating.text =
                    getLabelRating(ratingUtama)
            }
        }

        // ==========================================
        // ASPEK 1 - KETEPATAN WAKTU
        // ==========================================

        tvAspek1Star1 =
            view.findViewById(R.id.tvAspek1Star1)

        tvAspek1Star2 =
            view.findViewById(R.id.tvAspek1Star2)

        tvAspek1Star3 =
            view.findViewById(R.id.tvAspek1Star3)

        tvAspek1Star4 =
            view.findViewById(R.id.tvAspek1Star4)

        tvAspek1Star5 =
            view.findViewById(R.id.tvAspek1Star5)

        val starsKetepatan = listOf(
            tvAspek1Star1,
            tvAspek1Star2,
            tvAspek1Star3,
            tvAspek1Star4,
            tvAspek1Star5
        )

        starsKetepatan.forEachIndexed { index, star ->

            star.setOnClickListener {

                if (sudahMengirim && !modeEdit) {
                    return@setOnClickListener
                }

                ratingKetepatanWaktu =
                    index + 1

                updateStars(
                    starsKetepatan,
                    ratingKetepatanWaktu
                )
            }
        }

        // ==========================================
        // ASPEK 2 - KUALITAS PEKERJAAN
        // ==========================================

        tvAspek2Star1 =
            view.findViewById(R.id.tvAspek2Star1)

        tvAspek2Star2 =
            view.findViewById(R.id.tvAspek2Star2)

        tvAspek2Star3 =
            view.findViewById(R.id.tvAspek2Star3)

        tvAspek2Star4 =
            view.findViewById(R.id.tvAspek2Star4)

        tvAspek2Star5 =
            view.findViewById(R.id.tvAspek2Star5)

        val starsKualitas = listOf(
            tvAspek2Star1,
            tvAspek2Star2,
            tvAspek2Star3,
            tvAspek2Star4,
            tvAspek2Star5
        )

        starsKualitas.forEachIndexed { index, star ->

            star.setOnClickListener {

                if (sudahMengirim && !modeEdit) {
                    return@setOnClickListener
                }

                ratingKualitasPekerjaan =
                    index + 1

                updateStars(
                    starsKualitas,
                    ratingKualitasPekerjaan
                )
            }
        }

        // ==========================================
        // ASPEK 3 - SIKAP & KERAMAHAN
        // ==========================================

        tvAspek3Star1 =
            view.findViewById(R.id.tvAspek3Star1)

        tvAspek3Star2 =
            view.findViewById(R.id.tvAspek3Star2)

        tvAspek3Star3 =
            view.findViewById(R.id.tvAspek3Star3)

        tvAspek3Star4 =
            view.findViewById(R.id.tvAspek3Star4)

        tvAspek3Star5 =
            view.findViewById(R.id.tvAspek3Star5)

        val starsKeramahan = listOf(
            tvAspek3Star1,
            tvAspek3Star2,
            tvAspek3Star3,
            tvAspek3Star4,
            tvAspek3Star5
        )

        starsKeramahan.forEachIndexed { index, star ->

            star.setOnClickListener {

                if (sudahMengirim && !modeEdit) {
                    return@setOnClickListener
                }

                ratingKeramahan =
                    index + 1

                updateStars(
                    starsKeramahan,
                    ratingKeramahan
                )
            }
        }

        // ==========================================
        // TOMBOL
        // ==========================================

        btnKirimPenilaian.setOnClickListener {

            // ======================================
            // JIKA SUDAH DINILAI DAN BELUM EDIT
            // ======================================

            if (sudahMengirim && !modeEdit) {

                mulaiEditPenilaian()

                return@setOnClickListener
            }

            // ======================================
            // VALIDASI RATING UTAMA
            // ======================================

            if (ratingUtama == 0) {

                tvLabelRating.text =
                    "Silakan pilih rating terlebih dahulu"

                return@setOnClickListener
            }

            // ======================================
            // VALIDASI KETEPATAN WAKTU
            // ======================================

            if (ratingKetepatanWaktu == 0) {

                Toast.makeText(
                    requireContext(),
                    "Silakan beri nilai Ketepatan Waktu.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // ======================================
            // VALIDASI KUALITAS PEKERJAAN
            // ======================================

            if (ratingKualitasPekerjaan == 0) {

                Toast.makeText(
                    requireContext(),
                    "Silakan beri nilai Kualitas Pekerjaan.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // ======================================
            // VALIDASI SIKAP & KERAMAHAN
            // ======================================

            if (ratingKeramahan == 0) {

                Toast.makeText(
                    requireContext(),
                    "Silakan beri nilai Sikap & Keramahan.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // ======================================
            // SIMPAN / UPDATE
            // ======================================

            if (modeEdit) {

                updateRating()

            } else {

                simpanRating()
            }
        }

        // ==========================================
        // CEK RATING SEBELUMNYA
        // ==========================================

        loadRatingSebelumnya(
            starsUtama,
            starsKetepatan,
            starsKualitas,
            starsKeramahan
        )
    }

    // ==========================================
    // LOAD RATING SEBELUMNYA
    // ==========================================

    private fun loadRatingSebelumnya(
        starsUtama: List<TextView>,
        starsKetepatan: List<TextView>,
        starsKualitas: List<TextView>,
        starsKeramahan: List<TextView>
    ) {

        val pesananId =
            arguments?.getString("pesananId")

        val userId =
            auth.currentUser?.uid

        if (
            pesananId.isNullOrEmpty() ||
            userId.isNullOrEmpty()
        ) {
            return
        }

        db.collection("rating")
            .document(pesananId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {

                    // Belum pernah dinilai.
                    return@addOnSuccessListener
                }

                // Pastikan rating milik user yang login
                val pemilikRating =
                    document.getString("userId")

                if (pemilikRating != userId) {
                    return@addOnSuccessListener
                }

                // ==================================
                // AMBIL NILAI
                // ==================================

                ratingUtama =
                    document.getLong("rating")
                        ?.toInt() ?: 0

                ratingKetepatanWaktu =
                    document.getLong("ketepatanWaktu")
                        ?.toInt() ?: 0

                ratingKualitasPekerjaan =
                    document.getLong("kualitasPekerjaan")
                        ?.toInt() ?: 0

                ratingKeramahan =
                    document.getLong("sikapKeramahan")
                        ?.toInt() ?: 0

                // ==================================
                // TAMPILKAN BINTANG
                // ==================================

                updateStars(
                    starsUtama,
                    ratingUtama
                )

                updateStars(
                    starsKetepatan,
                    ratingKetepatanWaktu
                )

                updateStars(
                    starsKualitas,
                    ratingKualitasPekerjaan
                )

                updateStars(
                    starsKeramahan,
                    ratingKeramahan
                )

                tvLabelRating.text =
                    getLabelRating(ratingUtama)

                // ==================================
                // TAMPILKAN ULASAN
                // ==================================

                etUlasan.setText(
                    document.getString("ulasan") ?: ""
                )

                // ==================================
                // MODE LIHAT PENILAIAN
                // ==================================

                sudahMengirim = true
                modeEdit = false

                etUlasan.isEnabled = false
                etUlasan.isFocusable = false
                etUlasan.isFocusableInTouchMode = false
                etUlasan.isClickable = false

                btnKirimPenilaian.isEnabled = true
                btnKirimPenilaian.visibility =
                    View.VISIBLE

                btnKirimPenilaian.text =
                    "Ubah Penilaian"
            }
            .addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    "Gagal memuat penilaian.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // ==========================================
    // MULAI EDIT PENILAIAN
    // ==========================================

    private fun mulaiEditPenilaian() {

        modeEdit = true

        etUlasan.isEnabled = true
        etUlasan.isFocusable = true
        etUlasan.isFocusableInTouchMode = true
        etUlasan.isClickable = true

        btnKirimPenilaian.isEnabled = true
        btnKirimPenilaian.visibility =
            View.VISIBLE

        btnKirimPenilaian.text =
            "Kirim Ulang Penilaian"

        Toast.makeText(
            requireContext(),
            "Silakan ubah penilaian Anda.",
            Toast.LENGTH_SHORT
        ).show()

        etUlasan.requestFocus()
    }

    // ==========================================
    // SIMPAN RATING BARU
    // ==========================================

    private fun simpanRating() {

        val userId =
            auth.currentUser?.uid

        if (userId == null) {

            Toast.makeText(
                requireContext(),
                "Sesi pengguna tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val pesananId =
            arguments?.getString("pesananId")

        val bengkelId =
            arguments?.getString("bengkelId")

        val namaBengkel =
            arguments?.getString("namaBengkel")
                ?: "Nama Bengkel"

        val kodePesanan =
            arguments?.getString("kodePesanan")
                ?: "-"

        if (pesananId.isNullOrEmpty()) {

            Toast.makeText(
                requireContext(),
                "Data pesanan tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (bengkelId.isNullOrEmpty()) {

            Toast.makeText(
                requireContext(),
                "Data bengkel tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val ratingRef =
            db.collection("rating")
                .document(pesananId)

        btnKirimPenilaian.isEnabled = false

        ratingRef.get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    btnKirimPenilaian.isEnabled = true

                    sudahMengirim = true
                    modeEdit = false

                    Toast.makeText(
                        requireContext(),
                        "Pesanan ini sudah diberi rating.",
                        Toast.LENGTH_SHORT
                    ).show()

                    btnKirimPenilaian.text =
                        "Ubah Penilaian"

                    return@addOnSuccessListener
                }

                val ratingData =
                    hashMapOf(
                        "pesananId" to pesananId,
                        "userId" to userId,
                        "bengkelId" to bengkelId,
                        "namaBengkel" to namaBengkel,
                        "kodePesanan" to kodePesanan,

                        "rating" to ratingUtama,

                        "ulasan" to
                                etUlasan.text
                                    .toString()
                                    .trim(),

                        "ketepatanWaktu" to
                                ratingKetepatanWaktu,

                        "kualitasPekerjaan" to
                                ratingKualitasPekerjaan,

                        "sikapKeramahan" to
                                ratingKeramahan,

                        "waktu" to
                                System.currentTimeMillis()
                    )

                ratingRef
                    .set(
                        ratingData,
                        SetOptions.merge()
                    )
                    .addOnSuccessListener {

                        sudahMengirim = true
                        modeEdit = false

                        tampilkanModeLihat()

                        tampilkanDialogBerhasil(
                            "Rating dan ulasan Anda berhasil dikirim."
                        )
                    }
                    .addOnFailureListener {

                        btnKirimPenilaian.isEnabled = true

                        Toast.makeText(
                            requireContext(),
                            "Rating gagal dikirim. Silakan coba lagi.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
            .addOnFailureListener {

                btnKirimPenilaian.isEnabled = true

                Toast.makeText(
                    requireContext(),
                    "Gagal memeriksa rating.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // ==========================================
    // UPDATE RATING
    // ==========================================

    private fun updateRating() {

        val userId =
            auth.currentUser?.uid

        val pesananId =
            arguments?.getString("pesananId")

        val bengkelId =
            arguments?.getString("bengkelId")

        if (
            userId.isNullOrEmpty() ||
            pesananId.isNullOrEmpty() ||
            bengkelId.isNullOrEmpty()
        ) {

            Toast.makeText(
                requireContext(),
                "Data penilaian tidak lengkap.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val ratingRef =
            db.collection("rating")
                .document(pesananId)

        btnKirimPenilaian.isEnabled = false

        ratingRef.get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {

                    btnKirimPenilaian.isEnabled = true

                    Toast.makeText(
                        requireContext(),
                        "Data penilaian tidak ditemukan.",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@addOnSuccessListener
                }

                val pemilikRating =
                    document.getString("userId")

                if (pemilikRating != userId) {

                    btnKirimPenilaian.isEnabled = true

                    Toast.makeText(
                        requireContext(),
                        "Anda tidak dapat mengubah penilaian ini.",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@addOnSuccessListener
                }

                val ratingUpdate =
                    hashMapOf(
                        "rating" to ratingUtama,

                        "ulasan" to
                                etUlasan.text
                                    .toString()
                                    .trim(),

                        "ketepatanWaktu" to
                                ratingKetepatanWaktu,

                        "kualitasPekerjaan" to
                                ratingKualitasPekerjaan,

                        "sikapKeramahan" to
                                ratingKeramahan,

                        "waktu" to
                                System.currentTimeMillis()
                    )

                ratingRef
                    .set(
                        ratingUpdate,
                        SetOptions.merge()
                    )
                    .addOnSuccessListener {

                        sudahMengirim = true
                        modeEdit = false

                        tampilkanModeLihat()

                        tampilkanDialogBerhasil(
                            "Penilaian Anda berhasil diperbarui."
                        )
                    }
                    .addOnFailureListener {

                        btnKirimPenilaian.isEnabled = true

                        Toast.makeText(
                            requireContext(),
                            "Penilaian gagal diperbarui.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
            .addOnFailureListener {

                btnKirimPenilaian.isEnabled = true

                Toast.makeText(
                    requireContext(),
                    "Gagal memeriksa penilaian.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // ==========================================
    // KEMBALI KE MODE LIHAT
    // ==========================================

    private fun tampilkanModeLihat() {

        etUlasan.isEnabled = false
        etUlasan.isFocusable = false
        etUlasan.isFocusableInTouchMode = false
        etUlasan.isClickable = false

        btnKirimPenilaian.isEnabled = true
        btnKirimPenilaian.visibility =
            View.VISIBLE

        btnKirimPenilaian.text =
            "Ubah Penilaian"
    }

    // ==========================================
    // DIALOG BERHASIL
    // ==========================================

    private fun tampilkanDialogBerhasil(
        pesan: String
    ) {

        AlertDialog.Builder(requireContext())
            .setTitle("Berhasil!")
            .setMessage(pesan)
            .setPositiveButton("Selesai") { dialog, _ ->

                dialog.dismiss()

                findNavController().popBackStack()
            }
            .setCancelable(false)
            .show()
    }

    // ==========================================
    // UPDATE BINTANG
    // ==========================================

    private fun updateStars(
        stars: List<TextView>,
        rating: Int
    ) {

        stars.forEachIndexed { index, star ->

            if (index < rating) {

                star.text = "★"

                star.setTextColor(
                    requireContext()
                        .getColor(
                            R.color.primary_yellow
                        )
                )

            } else {

                star.text = "☆"

                star.setTextColor(
                    requireContext()
                        .getColor(
                            R.color.primary_yellow
                        )
                )
            }
        }
    }

    // ==========================================
    // LABEL RATING
    // ==========================================

    private fun getLabelRating(
        rating: Int
    ): String {

        return when (rating) {

            1 -> "Tidak Puas"

            2 -> "Kurang Puas"

            3 -> "Cukup"

            4 -> "Puas"

            5 -> "Sangat Puas"

            else -> "Pilih rating Anda"
        }
    }
}