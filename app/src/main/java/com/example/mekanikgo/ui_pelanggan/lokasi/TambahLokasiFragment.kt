package com.example.mekanikgo.ui_pelanggan.lokasi

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class TambahLokasiFragment : Fragment(R.layout.fragment_tambah_lokasi) {

    // 🔥 FIREBASE (WAJIB DI ATAS)
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // ===== FITUR BARU: Lokasi GPS =====
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Referensi view, dipakai lagi di dalam callback izin lokasi
    // (sama seperti pola view lain di fragment ini, cuma diangkat
    // jadi properti class supaya bisa diakses dari permissionLauncher).
    private lateinit var etAlamat: EditText
    private lateinit var tvStatusLokasiGps: TextView
    private lateinit var btnGunakanLokasiSaatIni: Button

    // Koordinat hasil GPS, default 0.0 artinya belum diambil / diisi manual.
    private var latitudeTerpilih = 0.0
    private var longitudeTerpilih = 0.0

    // Launcher buat minta izin lokasi saat runtime (wajib di Android 6+).
    // Didaftarkan di sini (bukan di dalam onClickListener) karena aturan
    // ActivityResultContracts: harus didaftarkan sebelum fragment START.
    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                ambilLokasiSaatIni()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Izin lokasi ditolak. Isi alamat secara manual.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(requireContext())

        val etNama = view.findViewById<EditText>(R.id.etNamaLokasi)
        etAlamat = view.findViewById(R.id.etAlamatLengkap)
        val etPatokan = view.findViewById<EditText>(R.id.etPatokan)
        val btnSimpan = view.findViewById<Button>(R.id.btnSimpanLokasi)

        btnGunakanLokasiSaatIni =
            view.findViewById(R.id.btnGunakanLokasiSaatIni)

        tvStatusLokasiGps =
            view.findViewById(R.id.tvStatusLokasiGps)

        val btnBackTambahLokasi =
            view.findViewById<View>(R.id.btnBackTambahLokasi)

        btnBackTambahLokasi.setOnClickListener {
            findNavController().navigateUp()
        }

        btnGunakanLokasiSaatIni.setOnClickListener {
            cekIzinLaluAmbilLokasi()
        }

        btnSimpan.setOnClickListener {

            val nama = etNama.text.toString().trim()
            val alamat = etAlamat.text.toString().trim()
            val patokan = etPatokan.text.toString().trim()

            // ❗ CEK USER LOGIN
            val userId = auth.currentUser?.uid

            if (userId == null) {
                Toast.makeText(requireContext(), "User belum login", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ❗ CEK INPUT KOSONG
            if (nama.isEmpty() || alamat.isEmpty()) {
                Toast.makeText(requireContext(), "Isi data dengan lengkap", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 🔥 DATA YANG MASUK FIRESTORE
            // latitude/longitude ikut tersimpan kalau user tadi pakai
            // tombol "Gunakan Lokasi Saat Ini". Kalau tidak dipakai,
            // nilainya tetap 0.0 (lokasi manual tanpa koordinat).
            val dataLokasi = hashMapOf(
                "namaLokasi" to nama,
                "alamat" to alamat,
                "patokan" to patokan,
                "latitude" to latitudeTerpilih,
                "longitude" to longitudeTerpilih
            )

            // 🔥 SIMPAN KE SUBCOLLECTION users/{uid}/locations
            db.collection("users")
                .document(userId)
                .collection("locations")
                .add(dataLokasi)
                .addOnSuccessListener {

                    Toast.makeText(
                        requireContext(),
                        "Lokasi berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    // balik ke halaman sebelumnya
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
                .addOnFailureListener {

                    Toast.makeText(
                        requireContext(),
                        "Gagal menyimpan lokasi",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    // Cek dulu apakah izin lokasi sudah diberikan. Kalau belum,
    // minta izin lewat permissionLauncher (hasilnya ditangani di atas,
    // lalu memanggil ambilLokasiSaatIni() lagi kalau diizinkan).
    private fun cekIzinLaluAmbilLokasi() {

        val sudahDiizinkan =
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (sudahDiizinkan) {
            ambilLokasiSaatIni()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    @Suppress("DEPRECATION")
    private fun ambilLokasiSaatIni() {

        if (
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Harusnya tidak pernah sampai sini karena sudah dicek
            // sebelumnya, tapi tetap dijaga untuk keamanan (lint juga
            // mewajibkan pengecekan ini persis sebelum memanggil API lokasi).
            return
        }

        btnGunakanLokasiSaatIni.isEnabled = false
        tvStatusLokasiGps.visibility = View.VISIBLE
        tvStatusLokasiGps.text = "Mengambil lokasi..."

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->

                btnGunakanLokasiSaatIni.isEnabled = true

                if (location == null) {
                    tvStatusLokasiGps.text =
                        "Lokasi tidak ditemukan. Pastikan GPS aktif, lalu coba lagi."
                    return@addOnSuccessListener
                }

                latitudeTerpilih = location.latitude
                longitudeTerpilih = location.longitude

                tvStatusLokasiGps.text =
                    "Koordinat: %.5f, %.5f".format(
                        latitudeTerpilih,
                        longitudeTerpilih
                    )

                // Ubah koordinat jadi alamat yang bisa dibaca orang
                // (reverse geocoding), lalu isikan otomatis ke kolom alamat.
                try {
                    val geocoder =
                        Geocoder(requireContext(), Locale("in", "ID"))

                    val hasil =
                        geocoder.getFromLocation(
                            latitudeTerpilih,
                            longitudeTerpilih,
                            1
                        )

                    if (!hasil.isNullOrEmpty()) {
                        val alamatOtomatis =
                            hasil[0].getAddressLine(0) ?: ""

                        if (alamatOtomatis.isNotEmpty()) {
                            etAlamat.setText(alamatOtomatis)
                        }
                    }
                } catch (e: Exception) {
                    // Geocoder butuh koneksi internet/layanan Google.
                    // Kalau gagal, koordinat tetap tersimpan — user cuma
                    // perlu isi alamat manual.
                    Toast.makeText(
                        requireContext(),
                        "Koordinat diambil, tapi gagal menerjemahkan ke alamat. " +
                                "Isi alamat secara manual.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener {

                btnGunakanLokasiSaatIni.isEnabled = true

                tvStatusLokasiGps.text =
                    "Gagal mengambil lokasi. Pastikan GPS aktif."
            }
    }
}
