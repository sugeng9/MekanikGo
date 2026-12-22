package com.example.mekanikgo.ui_pelanggan.lokasi

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.example.mekanikgo.util.GeocoderHelper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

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
    private var reverseGeocodeJob: Job? = null

    // Launcher buat minta izin lokasi saat runtime (mendukung lokasi presisi & perkiraan Android 12+).
    // Didaftarkan di sini (bukan di dalam onClickListener) karena aturan
    // ActivityResultContracts: harus didaftarkan sebelum fragment START.
    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
            val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineGranted || coarseGranted) {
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

    // Cek dulu apakah izin lokasi (presisi atau perkiraan) sudah diberikan.
    // Kalau belum, minta izin lewat permissionLauncher.
    private fun cekIzinLaluAmbilLokasi() {
        val ctx = requireContext()
        val fineGranted = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            ambilLokasiSaatIni()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun ambilLokasiSaatIni() {
        val ctx = context ?: return
        val fineGranted = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            // Tetap dijaga inline tepat sebelum API lokasi agar lint puas.
            return
        }

        btnGunakanLokasiSaatIni.isEnabled = false
        tvStatusLokasiGps.visibility = View.VISIBLE
        tvStatusLokasiGps.text = "Mengambil lokasi..."

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (!isAdded || view == null) return@addOnSuccessListener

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

                val appContext = requireContext().applicationContext
                reverseGeocodeJob?.cancel()
                reverseGeocodeJob = viewLifecycleOwner.lifecycleScope.launch {
                    val result = GeocoderHelper.getFromLocation(
                        context = appContext,
                        latitude = latitudeTerpilih,
                        longitude = longitudeTerpilih,
                        maxResults = 1
                    )

                    if (!isAdded || view == null) return@launch

                    result.onSuccess { hasil ->
                        val alamatOtomatis =
                            GeocoderHelper.firstNonBlankAddressLine(hasil.firstOrNull())

                        if (alamatOtomatis != null) {
                            etAlamat.setText(alamatOtomatis)
                        }
                    }.onFailure {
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
            }
            .addOnFailureListener {
                if (!isAdded || view == null) return@addOnFailureListener

                btnGunakanLokasiSaatIni.isEnabled = true

                tvStatusLokasiGps.text =
                    "Gagal mengambil lokasi. Pastikan GPS aktif."
            }
    }

    override fun onDestroyView() {
        reverseGeocodeJob?.cancel()
        reverseGeocodeJob = null
        super.onDestroyView()
    }
}