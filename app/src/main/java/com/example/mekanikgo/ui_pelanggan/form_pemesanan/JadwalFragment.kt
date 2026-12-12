package com.example.mekanikgo.ui_pelanggan.form_pemesanan

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class JadwalFragment : Fragment(R.layout.fragment_jadwal) {

    private var tanggalDipilih = ""
    private var jamDipilih = "Datang Segera"

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // HEADER
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }

        // KOMPONEN JADWAL
        val btnTanggal = view.findViewById<Button>(R.id.btnTanggal)
        val btnJam = view.findViewById<Button>(R.id.btnJam)
        val layoutJamPicker = view.findViewById<View>(R.id.layoutJamPicker)
        val layoutDetailJadwal = view.findViewById<View>(R.id.layoutDetailJadwal)
        val rbSekarang = view.findViewById<RadioButton>(R.id.rbSekarang)
        val rbJadwalkan = view.findViewById<RadioButton>(R.id.rbJadwalkan)

        // TAMPILAN RADIO BUTTON
        rbSekarang?.let {
            updateScheduleText(
                it,
                "Datang Segera",
                "Untuk kebutuhan yang mendesak"
            )
        }

        rbJadwalkan?.let {
            updateScheduleText(
                it,
                "Jadwalkan Kedatangan",
                "Pilih tanggal dan waktu kedatangan"
            )
        }

        // DATA BENGKEL
        val tvNamaBengkel = view.findViewById<TextView>(R.id.tvNamaBengkel)
        val tvAlamatBengkel = view.findViewById<TextView>(R.id.tvAlamatBengkel)
        val tvJamOperasional = view.findViewById<TextView>(R.id.tvJamOperasional)
        val imgBengkel = view.findViewById<ImageView>(R.id.imgBengkelHeader)
        val btnKonfirmasi = view.findViewById<Button>(R.id.btnKonfirmasi)

        // AMBIL DATA DARI STEP 1
        val bengkelId = arguments?.getString("bengkelId") ?: ""
        val namaBengkel = arguments?.getString("namaBengkel") ?: ""
        val alamatBengkel = arguments?.getString("alamatBengkel") ?: ""
        val jamBuka = arguments?.getString("jamBuka") ?: ""
        val jamTutup = arguments?.getString("jamTutup") ?: ""
        val layanan = arguments?.getString("layanan") ?: ""
        val merekKendaraan = arguments?.getString("merekKendaraan") ?: ""
        val modelKendaraan = arguments?.getString("modelKendaraan") ?: ""
        val nomorPolisi = arguments?.getString("nomorPolisi") ?: ""
        val keluhan = arguments?.getString("keluhan") ?: ""
        val lokasi = arguments?.getString("lokasi") ?: ""
        val catatan = arguments?.getString("catatan") ?: ""

        // TAMPILKAN INFORMASI BENGKEL
        val tvStatusBengkel =
            view.findViewById<TextView>(R.id.tvStatusBengkelStep1)

        tvNamaBengkel?.text = namaBengkel
        tvAlamatBengkel?.text = alamatBengkel

        if (
            tvJamOperasional != null &&
            jamBuka.isNotBlank() &&
            jamTutup.isNotBlank()
        ) {
            tvJamOperasional.text = "$jamBuka – $jamTutup"
            tvJamOperasional.visibility = View.VISIBLE
            tvStatusBengkel?.visibility = View.VISIBLE

            perbaruiStatusBengkel(
                tvStatusBengkel,
                jamBuka,
                jamTutup
            )
        } else {
            tvJamOperasional?.visibility = View.GONE
            tvStatusBengkel?.visibility = View.GONE
        }

        // GAMBAR BENGKEL
        when (namaBengkel) {
            "Prima Jaya Service" ->
                imgBengkel?.setImageResource(R.drawable.bengkel_prima)

            "Rezeki Motor" ->
                imgBengkel?.setImageResource(R.drawable.bengkel_rezeki)

            "GALA Auto Service" ->
                imgBengkel?.setImageResource(R.drawable.bengkel_gala)

            else ->
                imgBengkel?.setImageResource(R.drawable.bengkel_prima)
        }

        // PILIH DATANG SEGERA
        rbSekarang?.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                jamDipilih = "Datang Segera"
                setTanggalHariIni()

                layoutDetailJadwal?.visibility = View.GONE
                btnJam?.isEnabled = false
                layoutJamPicker?.alpha = 0.5f

                updateScheduleText(
                    rbSekarang,
                    "Datang Segera",
                    "Untuk kebutuhan yang mendesak"
                )

                rbJadwalkan?.let {
                    updateScheduleText(
                        it,
                        "Jadwalkan Kedatangan",
                        "Pilih tanggal dan waktu kedatangan"
                    )
                }
            }
        }

        // PILIH JADWALKAN KEDATANGAN
        rbJadwalkan?.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                tanggalDipilih = ""
                jamDipilih = ""

                btnTanggal?.text = "Pilih Tanggal"
                btnJam?.text = "Pilih Jam"

                layoutDetailJadwal?.visibility = View.VISIBLE
                btnJam?.isEnabled = true
                layoutJamPicker?.alpha = 1f

                rbSekarang?.let {
                    updateScheduleText(
                        it,
                        "Datang Segera",
                        "Untuk kebutuhan yang mendesak"
                    )
                }

                updateScheduleText(
                    rbJadwalkan,
                    "Jadwalkan Kedatangan",
                    "Pilih tanggal dan waktu kedatangan"
                )
            }
        }

        // KONDISI AWAL
        if (rbSekarang?.isChecked == true) {
            jamDipilih = "Datang Segera"
            setTanggalHariIni()

            layoutDetailJadwal?.visibility = View.GONE
            btnJam?.isEnabled = false
            layoutJamPicker?.alpha = 0.5f

            updateScheduleText(
                rbSekarang,
                "Datang Segera",
                "Untuk kebutuhan yang mendesak"
            )

            rbJadwalkan?.let {
                updateScheduleText(
                    it,
                    "Jadwalkan Kedatangan",
                    "Pilih tanggal dan waktu kedatangan"
                )
            }
        }

        // ==========================================
        // MATERIAL DATE PICKER
        // ==========================================
        btnTanggal?.setOnClickListener {

            val hariIniUtc = MaterialDatePicker.todayInUtcMilliseconds()

            val constraints = CalendarConstraints.Builder()
                .setStart(hariIniUtc)
                .setValidator(
                    DateValidatorPointForward.from(hariIniUtc)
                )
                .build()

            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Pilih Tanggal Kedatangan")
                .setSelection(hariIniUtc)
                .setCalendarConstraints(constraints)
                .build()

            datePicker.addOnPositiveButtonClickListener { tanggalMillis ->

                val formatter = SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.getDefault()
                ).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }

                tanggalDipilih = formatter.format(tanggalMillis)
                btnTanggal.text = tanggalDipilih

                // Tanggal berubah, pelanggan harus memilih ulang jam
                jamDipilih = ""
                btnJam?.text = "Pilih Jam"
            }

            datePicker.show(
                parentFragmentManager,
                "MekanikGoDatePicker"
            )
        }

        // ==========================================
        // MATERIAL TIME PICKER
        // MODE INPUT DIGITAL / KEYBOARD
        // ==========================================
        btnJam?.setOnClickListener {

            val calendar = Calendar.getInstance()

            val timePicker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(calendar.get(Calendar.HOUR_OF_DAY))
                .setMinute(calendar.get(Calendar.MINUTE))
                .setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
                .setTitleText("Pilih Jam Kedatangan")
                .build()

            timePicker.addOnPositiveButtonClickListener {

                val hour = timePicker.hour
                val minute = timePicker.minute

                val jamBaru = String.format(
                    Locale.getDefault(),
                    "%02d:%02d",
                    hour,
                    minute
                )

                // VALIDASI JAM OPERASIONAL
                if (!jamDalamOperasional(jamBaru, jamBuka, jamTutup)) {
                    Toast.makeText(
                        requireContext(),
                        "Maaf, jam yang dipilih di luar jam operasional bengkel ($jamBuka - $jamTutup).",
                        Toast.LENGTH_LONG
                    ).show()
                    return@addOnPositiveButtonClickListener
                }

                // VALIDASI JAM HARI INI
                if (
                    tanggalDipilih.isNotBlank() &&
                    tanggalAdalahHariIni(tanggalDipilih)
                ) {
                    val sekarang = Calendar.getInstance()

                    val menitSekarang =
                        sekarang.get(Calendar.HOUR_OF_DAY) * 60 +
                                sekarang.get(Calendar.MINUTE)

                    val menitDipilih = hour * 60 + minute

                    if (menitDipilih < menitSekarang) {
                        Toast.makeText(
                            requireContext(),
                            "Maaf, jam tersebut sudah lewat. Silakan pilih jam berikutnya.",
                            Toast.LENGTH_LONG
                        ).show()
                        return@addOnPositiveButtonClickListener
                    }
                }

                jamDipilih = jamBaru
                btnJam.text = jamDipilih
            }

            timePicker.show(
                parentFragmentManager,
                "MekanikGoTimePicker"
            )
        }

        // ==========================================
        // TOMBOL LANJUT KE KONFIRMASI
        // ==========================================
        btnKonfirmasi?.setOnClickListener {

            if (rbSekarang?.isChecked == true) {
                if (tanggalDipilih.isBlank()) {
                    setTanggalHariIni()
                }

                jamDipilih = "Datang Segera"
            }

            if (rbJadwalkan?.isChecked == true) {

                if (tanggalDipilih.isBlank()) {
                    Toast.makeText(
                        requireContext(),
                        "Tanggal kedatangan belum dipilih",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                if (jamDipilih.isBlank()) {
                    Toast.makeText(
                        requireContext(),
                        "Jam kedatangan belum dipilih",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                // VALIDASI TANGGAL
                if (!tanggalValid(tanggalDipilih)) {
                    Toast.makeText(
                        requireContext(),
                        "Maaf, tanggal yang dipilih tidak valid. Silakan pilih hari ini atau tanggal berikutnya.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }

                // VALIDASI OPERASIONAL
                if (!jamDalamOperasional(jamDipilih, jamBuka, jamTutup)) {
                    Toast.makeText(
                        requireContext(),
                        "Maaf, jam yang dipilih tidak sesuai dengan jam operasional bengkel ($jamBuka - $jamTutup).",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }

                // VALIDASI JAM SUDAH LEWAT
                if (tanggalAdalahHariIni(tanggalDipilih)) {
                    val sekarang = Calendar.getInstance()

                    val menitSekarang =
                        sekarang.get(Calendar.HOUR_OF_DAY) * 60 +
                                sekarang.get(Calendar.MINUTE)

                    val menitDipilih =
                        konversiKeMenit(jamDipilih) ?: -1

                    if (menitDipilih < menitSekarang) {
                        Toast.makeText(
                            requireContext(),
                            "Maaf, jam tersebut sudah lewat. Silakan pilih jam berikutnya.",
                            Toast.LENGTH_LONG
                        ).show()
                        return@setOnClickListener
                    }
                }
            }

            val bundle = Bundle().apply {
                putString("bengkelId", bengkelId)
                putString("namaBengkel", namaBengkel)
                putString("alamatBengkel", alamatBengkel)
                putString("jamBuka", jamBuka)
                putString("jamTutup", jamTutup)
                putString("layanan", layanan)
                putString("merekKendaraan", merekKendaraan)
                putString("modelKendaraan", modelKendaraan)
                putString("nomorPolisi", nomorPolisi)
                putString("keluhan", keluhan)
                putString("lokasi", lokasi)
                putString("catatan", catatan)
                putString("tanggal", tanggalDipilih)
                putString("jam", jamDipilih)
            }

            findNavController().navigate(
                R.id.action_jadwalFragment_to_konfirmasiFragment,
                bundle
            )
        }
    }

    // ==========================================
    // VALIDASI JAM OPERASIONAL BENGKEL
    // ==========================================
    private fun jamDalamOperasional(
        jam: String,
        jamBuka: String,
        jamTutup: String
    ): Boolean {

        val buka = konversiKeMenit(jamBuka) ?: return false
        val tutup = konversiKeMenit(jamTutup) ?: return false
        val dipilih = konversiKeMenit(jam) ?: return false

        if (buka == tutup) return false

        return if (buka < tutup) {
            dipilih >= buka && dipilih < tutup
        } else {
            dipilih >= buka || dipilih < tutup
        }
    }

    // ==========================================
    // MEMERIKSA APAKAH TANGGAL HARI INI
    // ==========================================
    private fun tanggalAdalahHariIni(tanggal: String): Boolean {
        return try {
            val bagian = tanggal.split("/")

            val hari = bagian[0].toInt()
            val bulan = bagian[1].toInt()
            val tahun = bagian[2].toInt()

            val sekarang = Calendar.getInstance()

            hari == sekarang.get(Calendar.DAY_OF_MONTH) &&
                    bulan == sekarang.get(Calendar.MONTH) + 1 &&
                    tahun == sekarang.get(Calendar.YEAR)

        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // VALIDASI TANGGAL TIDAK BOLEH MASA LAMPAU
    // ==========================================
    private fun tanggalValid(tanggal: String): Boolean {
        return try {
            val bagian = tanggal.split("/")
            if (bagian.size != 3) return false

            val hari = bagian[0].toInt()
            val bulan = bagian[1].toInt()
            val tahun = bagian[2].toInt()

            val dipilih = Calendar.getInstance().apply {
                set(Calendar.YEAR, tahun)
                set(Calendar.MONTH, bulan - 1)
                set(Calendar.DAY_OF_MONTH, hari)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val hariIni = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (
                dipilih.get(Calendar.DAY_OF_MONTH) != hari ||
                dipilih.get(Calendar.MONTH) != bulan - 1 ||
                dipilih.get(Calendar.YEAR) != tahun
            ) {
                return false
            }

            !dipilih.before(hariIni)

        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // MENGATUR TANGGAL HARI INI
    // ==========================================
    private fun setTanggalHariIni() {
        val calendar = Calendar.getInstance()

        tanggalDipilih = String.format(
            Locale.getDefault(),
            "%02d/%02d/%04d",
            calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.YEAR)
        )
    }

    // ==========================================
    // TAMPILAN TEKS RADIO BUTTON
    // ==========================================
    private fun updateScheduleText(
        radioButton: RadioButton,
        title: String,
        subtitle: String
    ) {
        val text = "$title\n$subtitle"
        val spannable = SpannableString(text)

        spannable.setSpan(
            StyleSpan(Typeface.BOLD),
            0,
            title.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spannable.setSpan(
            AbsoluteSizeSpan(14, true),
            0,
            title.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spannable.setSpan(
            AbsoluteSizeSpan(11, true),
            title.length + 1,
            text.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spannable.setSpan(
            ForegroundColorSpan(
                android.graphics.Color.rgb(120, 120, 120)
            ),
            title.length + 1,
            text.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        radioButton.text = spannable
    }

    // ==========================================
    // STATUS BUKA / TUTUP BENGKEL
    // ==========================================
    private fun perbaruiStatusBengkel(
        tvStatus: TextView?,
        jamBuka: String,
        jamTutup: String
    ) {
        if (tvStatus == null) return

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
                android.graphics.Color.parseColor("#2E7D32")
            )
            tvStatus.setBackgroundResource(R.drawable.bg_status_buka)
        } else {
            tvStatus.text = "TUTUP"
            tvStatus.setTextColor(
                android.graphics.Color.parseColor("#C62828")
            )
            tvStatus.setBackgroundResource(R.drawable.bg_status_tutup)
        }
    }

    // ==========================================
    // KONVERSI JAM MENJADI MENIT
    // ==========================================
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
