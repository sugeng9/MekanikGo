package com.example.mekanikgo.ui_mekanik.pesanan

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.mekanikgo.R
import com.example.mekanikgo.service.LocationTrackingService
import com.example.mekanikgo.util.GeocoderHelper
import com.example.mekanikgo.util.OsmTileSource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.views.MapView

class DetailTugasAktifFragment :
    Fragment(R.layout.fragment_detail_tugas_aktif) {

    private val db = FirebaseFirestore.getInstance()

    private var isTracking: Boolean = false
    private var idPesananTarget: String? = null

    private lateinit var mapViewMekanik: MapView

    private var currentMekanikLat: Double? = null
    private var currentMekanikLng: Double? = null
    private var pelangganLat: Double? = null
    private var pelangganLng: Double? = null
    private var geocodeJob: Job? = null

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false

            val coarseGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

            if (fineGranted || coarseGranted) {
                mulaiTrackingLokasiService()
            } else {
                tampilkanDialogIzinDitolak()
            }
        }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        Configuration.getInstance().load(
            requireContext(),
            requireActivity().getPreferences(Context.MODE_PRIVATE)
        )

        Configuration.getInstance().userAgentValue = "MekanikGo-App/1.0"

        val btnBack =
            view.findViewById<ImageButton>(R.id.btnBack)

        val tvKodePesanan =
            view.findViewById<TextView>(R.id.tvKodePesanan)

        val imgFotoPelanggan =
            view.findViewById<ImageView>(R.id.imgFotoPelanggan)

        val tvNamaPelanggan =
            view.findViewById<TextView>(R.id.tvNamaPelanggan)

        val tvNoTeleponPelanggan =
            view.findViewById<TextView>(R.id.tvNoTeleponPelanggan)

        val tvLayanan =
            view.findViewById<TextView>(R.id.tvLayanan)

        val tvKendaraan =
            view.findViewById<TextView>(R.id.tvKendaraan)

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

        val btnSelesai =
            view.findViewById<Button>(R.id.btnSelesai)

        val tvPermintaanPembatalan =
            view.findViewById<TextView>(R.id.tvPermintaanPembatalan)

        val btnSetujuiPembatalan =
            view.findViewById<Button>(R.id.btnSetujuiPembatalan)

        val btnTolakPembatalan =
            view.findViewById<Button>(R.id.btnTolakPembatalan)

        val cardLiveLocation =
            view.findViewById<View>(R.id.cardLiveLocationMekanik)

        val btnBukaRuteMaps =
            view.findViewById<Button>(R.id.btnBukaRuteMaps)

        mapViewMekanik =
            view.findViewById(R.id.mapViewMekanik)

        mapViewMekanik.setTileSource(OsmTileSource.MAPS_HOT)
        mapViewMekanik.setMultiTouchControls(true)

        val bundle = arguments

        idPesananTarget = bundle?.getString("id")

        val userId = bundle?.getString("userId")

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // =====================================
        // INFORMASI PROFIL PELANGGAN
        // =====================================

        tvNamaPelanggan.text =
            bundle?.getString("nama") ?: "-"

        tvNoTeleponPelanggan.text =
            "Memuat nomor telepon..."

        Glide.with(this)
            .load(R.drawable.ic_profile)
            .placeholder(R.drawable.ic_profile)
            .error(R.drawable.ic_profile)
            .into(imgFotoPelanggan)

        if (!userId.isNullOrBlank()) {

            db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->

                    if (!isAdded) return@addOnSuccessListener

                    if (document.exists()) {

                        val nama =
                            document.getString("namaLengkap")

                        val noTelepon =
                            document.getString("noTelepon")

                        val fotoProfil =
                            document.getString("fotoProfil")

                        tvNamaPelanggan.text =
                            nama?.takeIf { it.isNotBlank() }
                                ?: bundle?.getString("nama")
                                        ?: "-"

                        tvNoTeleponPelanggan.text =
                            noTelepon?.takeIf { it.isNotBlank() }
                                ?: "Nomor telepon tidak tersedia"

                        if (!fotoProfil.isNullOrBlank()) {
                            Glide.with(this)
                                .load(fotoProfil)
                                .placeholder(R.drawable.ic_profile)
                                .error(R.drawable.ic_profile)
                                .into(imgFotoPelanggan)
                        }

                    } else {
                        tvNoTeleponPelanggan.text =
                            "Nomor telepon tidak tersedia"
                    }
                }
                .addOnFailureListener {

                    if (isAdded) {
                        tvNoTeleponPelanggan.text =
                            "Gagal memuat nomor telepon"
                    }
                }

        } else {
            tvNoTeleponPelanggan.text =
                "Nomor telepon tidak tersedia"
        }

        // =====================================
        // MEMANTAU PERMINTAAN PEMBATALAN
        // =====================================

        val idPesananUntukPembatalan = idPesananTarget

        if (idPesananUntukPembatalan != null) {

            db.collection("pesanan")
                .document(idPesananUntukPembatalan)
                .addSnapshotListener { doc, _ ->

                    if (doc != null && doc.exists()) {

                        val statusPermintaan =
                            doc.getString("statusPermintaanPembatalan") ?: ""

                        val menunggu =
                            doc.getString("status") == "diproses" &&
                                    statusPermintaan == "menunggu"

                        tvPermintaanPembatalan.visibility =
                            if (menunggu) View.VISIBLE else View.GONE

                        btnSetujuiPembatalan.visibility =
                            if (menunggu) View.VISIBLE else View.GONE

                        btnTolakPembatalan.visibility =
                            if (menunggu) View.VISIBLE else View.GONE

                        btnSelesai.visibility =
                            if (menunggu) View.GONE else View.VISIBLE

                        if (menunggu) {
                            val alasan =
                                doc.getString("alasanPembatalan")
                                    ?: "Tidak disebutkan"

                            tvPermintaanPembatalan.text =
                                "Pelanggan meminta pembatalan. Alasan: $alasan"
                        }
                    }
                }
        }

        btnSetujuiPembatalan.setOnClickListener {
            putuskanPembatalan(true)
        }

        btnTolakPembatalan.setOnClickListener {
            putuskanPembatalan(false)
        }

        // =====================================
        // INFORMASI PESANAN
        // =====================================

        tvKodePesanan.text =
            bundle?.getString("kodePesanan") ?: "-"

        tvLayanan.text =
            bundle?.getString("layanan") ?: "-"

        val merek =
            bundle?.getString("merekKendaraan")
                ?.takeIf { it.isNotEmpty() } ?: "-"

        val model =
            bundle?.getString("modelKendaraan")
                ?.takeIf { it.isNotEmpty() } ?: "-"

        val nomorPolisi =
            bundle?.getString("nomorPolisi")
                ?.takeIf { it.isNotEmpty() } ?: "-"

        tvKendaraan.text = "$merek $model"
        tvNomorPolisi.text = "Nomor Polisi: $nomorPolisi"

        tvKeluhan.text =
            bundle?.getString("keluhan")
                ?.takeIf { it.isNotEmpty() }
                ?: "Tidak ada keluhan"

        val lokasiPelanggan =
            bundle?.getString("lokasi")
                ?.takeIf { it.isNotEmpty() } ?: "-"

        tvLokasi.text = lokasiPelanggan

        if (lokasiPelanggan.isNotEmpty() && lokasiPelanggan != "-") {
            geocodingPelangganLokasi(lokasiPelanggan)
        }

        tvJam.text =
            bundle?.getString("jam")
                ?.takeIf { it.isNotEmpty() } ?: "-"

        tvTanggal.text =
            bundle?.getString("tanggal")
                ?.takeIf { it.isNotEmpty() } ?: "-"

        tvCatatan.text =
            bundle?.getString("catatan")
                ?.takeIf { it.isNotEmpty() }
                ?: "Tidak ada catatan"

        val status =
            bundle?.getString("status")
                ?.replaceFirstChar { it.uppercase() }
                ?: "Diproses"

        tvStatus.text = status

        // =====================================
        // LIVE LOCATION TRACKING
        // =====================================

        if (status.equals("diproses", ignoreCase = true)) {
            cardLiveLocation.visibility = View.VISIBLE
            cekIzinLaluMulaiTracking()
        } else {
            cardLiveLocation.visibility = View.GONE
        }

        btnBukaRuteMaps.setOnClickListener {
            bukaRuteKePelanggan(lokasiPelanggan)
        }

        // =====================================
        // DIALOG PENYELESAIAN PERBAIKAN
        // =====================================

        btnSelesai.setOnClickListener {

            val dialogView = layoutInflater.inflate(
                R.layout.dialog_selesaikan_perbaikan,
                null
            )

            val etTotalBiaya =
                dialogView.findViewById<EditText>(R.id.etTotalBiaya)

            val dialog = AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .setPositiveButton("Ya, Selesaikan", null)
                .setNegativeButton("Periksa Lagi", null)
                .create()

            dialog.setOnShowListener {

                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener {

                        val inputBiaya =
                            etTotalBiaya.text.toString().trim()

                        val totalBiaya =
                            inputBiaya.toLongOrNull()

                        if (totalBiaya == null || totalBiaya <= 0L) {
                            etTotalBiaya.error =
                                "Masukkan biaya lebih dari Rp0"
                            return@setOnClickListener
                        }

                        dialog.dismiss()
                        updateStatusPesanan(totalBiaya)
                    }
            }

            dialog.show()
        }
    }

    // =====================================
    // IZIN LOKASI
    // =====================================

    private fun cekIzinLaluMulaiTracking() {

        val fineGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            mulaiTrackingLokasiService()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun tampilkanDialogIzinDitolak() {

        AlertDialog.Builder(requireContext())
            .setTitle("Izin Lokasi Diperlukan")
            .setMessage(
                "Fitur Live Location tracking memerlukan izin lokasi agar lokasi real-time Anda dapat diperbarui dan dilihat oleh pelanggan."
            )
            .setPositiveButton("Buka Pengaturan") { _, _ ->

                val intent =
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts(
                            "package",
                            requireContext().packageName,
                            null
                        )
                    }

                startActivity(intent)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // =====================================
    // LOCATION TRACKING SERVICE
    // =====================================

    private fun mulaiTrackingLokasiService() {

        val idPesanan = idPesananTarget ?: return

        isTracking = LocationTrackingService.startTracking(
            requireContext(),
            idPesanan
        )
    }

    private fun hentikanTrackingLokasiService() {

        if (!isTracking) return

        LocationTrackingService.stopTracking(requireContext())
        isTracking = false
    }

    // =====================================
    // GEOCODING LOKASI PELANGGAN
    // =====================================

    private fun geocodingPelangganLokasi(alamat: String) {

        val appContext = context?.applicationContext ?: return

        geocodeJob?.cancel()
        geocodeJob = viewLifecycleOwner.lifecycleScope.launch {
            val result = GeocoderHelper.getFromLocationName(
                context = appContext,
                locationName = alamat,
                maxResults = 1
            )

            if (!isAdded || view == null) return@launch

            result.onSuccess { list ->
                val location = list.firstOrNull()
                if (location != null) {
                    pelangganLat = location.latitude
                    pelangganLng = location.longitude
                }
            }
        }
    }

    // =====================================
    // BUKA RUTE GOOGLE MAPS
    // =====================================

    private fun bukaRuteKePelanggan(lokasi: String) {

        if (lokasi.isEmpty() || lokasi == "-") {
            Toast.makeText(
                requireContext(),
                "Alamat lokasi pelanggan tidak tersedia",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val destination = Uri.encode(lokasi)

        val mapsUrl =
            if (currentMekanikLat != null && currentMekanikLng != null) {
                "https://www.google.com/maps/dir/?api=1&origin=${currentMekanikLat},${currentMekanikLng}&destination=$destination&travelmode=driving"
            } else {
                "https://www.google.com/maps/search/?api=1&query=$destination"
            }

        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(mapsUrl)
        )

        intent.setPackage("com.google.android.apps.maps")

        try {
            startActivity(intent)
        } catch (_: Exception) {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl))
            )
        }
    }

    // =====================================
    // PROSES PERMINTAAN PEMBATALAN
    // =====================================

    private fun putuskanPembatalan(disetujui: Boolean) {

        val idPesanan = idPesananTarget ?: return

        val mekanikId =
            FirebaseAuth.getInstance().currentUser?.uid ?: return

        val pesananRef =
            db.collection("pesanan").document(idPesanan)

        val sekarang = System.currentTimeMillis()

        db.runTransaction { transaction ->

            val snapshot = transaction.get(pesananRef)

            val status = snapshot.getString("status")

            val statusPermintaan =
                snapshot.getString("statusPermintaanPembatalan")

            val pemilikMekanik =
                snapshot.getString("mekanikId")

            if (
                status == "diproses" &&
                statusPermintaan == "menunggu" &&
                pemilikMekanik == mekanikId
            ) {

                val updates = mutableMapOf<String, Any>(
                    "statusPermintaanPembatalan" to
                            if (disetujui) "disetujui" else "ditolak",
                    "waktuKeputusanPembatalan" to sekarang
                )

                if (disetujui) {
                    updates["status"] = "dibatalkan"
                }

                transaction.update(pesananRef, updates)

                snapshot.getString("userId") ?: ""

            } else {
                ""
            }

        }.addOnSuccessListener { userId ->

            if (userId.isBlank()) {
                Toast.makeText(
                    requireContext(),
                    "Permintaan sudah diproses atau bukan tugas Anda.",
                    Toast.LENGTH_LONG
                ).show()
                return@addOnSuccessListener
            }

            val dibatalkan =
                if (disetujui) "dibatalkan" else "diproses"

            val notif = hashMapOf(
                "userId" to userId,
                "bengkelId" to arguments?.getString("bengkelId"),
                "pesananId" to idPesanan,
                "judul" to if (disetujui) {
                    "Pembatalan disetujui"
                } else {
                    "Pembatalan ditolak"
                },
                "pesan" to if (disetujui) {
                    "Mekanik menyetujui pembatalan pesanan Anda."
                } else {
                    "Mekanik menolak pembatalan. Pesanan tetap diproses."
                },
                "kategori" to "pesanan",
                "statusPesanan" to dibatalkan,
                "waktu" to sekarang,
                "dibaca" to false
            )

            db.collection("notifikasi").add(notif)

            if (disetujui) {
                hentikanTrackingLokasiService()
            }

            Toast.makeText(
                requireContext(),
                if (disetujui) {
                    "Pembatalan disetujui"
                } else {
                    "Pembatalan ditolak; pesanan tetap diproses"
                },
                Toast.LENGTH_LONG
            ).show()

            if (disetujui) {
                findNavController().popBackStack()
            }

        }.addOnFailureListener {

            Toast.makeText(
                requireContext(),
                it.message ?: "Gagal memproses permintaan",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // =====================================
    // MENYELESAIKAN PESANAN
    // =====================================

    private fun updateStatusPesanan(totalBiaya: Long) {

        val idPesanan = arguments?.getString("id") ?: return
        val userId = arguments?.getString("userId") ?: return

        val mekanikId =
            FirebaseAuth.getInstance().currentUser?.uid ?: return

        val pesananRef =
            db.collection("pesanan").document(idPesanan)

        val waktuSelesai = System.currentTimeMillis()

        db.runTransaction { transaction ->

            val snapshot = transaction.get(pesananRef)

            val statusSekarang =
                snapshot.getString("status")

            val mekanikPesanan =
                snapshot.getString("mekanikId")

            if (
                statusSekarang == "diproses" &&
                mekanikPesanan == mekanikId
            ) {

                transaction.update(
                    pesananRef,
                    mapOf(
                        "status" to "selesai",
                        "totalBiaya" to totalBiaya,
                        "waktuSelesai" to waktuSelesai
                    )
                )

                true

            } else {
                false
            }

        }.addOnSuccessListener { berhasil ->

            if (berhasil) {

                hentikanTrackingLokasiService()

                val notif = hashMapOf(
                    "userId" to userId,
                    "bengkelId" to arguments?.getString("bengkelId"),
                    "pesananId" to idPesanan,
                    "judul" to "Servis telah selesai",
                    "pesan" to "Servis kendaraan Anda telah selesai. Terima kasih telah menggunakan MekanikGo.",
                    "kategori" to "pesanan",
                    "statusPesanan" to "selesai",
                    "waktu" to System.currentTimeMillis(),
                    "dibaca" to false
                )

                db.collection("notifikasi").add(notif)

                Toast.makeText(
                    requireContext(),
                    "Perbaikan selesai",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().popBackStack()

            } else {

                Toast.makeText(
                    requireContext(),
                    "Pesanan ini sudah tidak dapat diselesaikan.",
                    Toast.LENGTH_LONG
                ).show()
            }

        }.addOnFailureListener {

            Toast.makeText(
                requireContext(),
                it.message ?: "Gagal menyelesaikan perbaikan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // =====================================
    // LIFECYCLE MAP
    // =====================================

    override fun onResume() {
        super.onResume()

        if (::mapViewMekanik.isInitialized) {
            mapViewMekanik.onResume()
        }
    }

    override fun onPause() {
        super.onPause()

        if (::mapViewMekanik.isInitialized) {
            mapViewMekanik.onPause()
        }
    }

    override fun onDestroyView() {
        geocodeJob?.cancel()
        geocodeJob = null
        hentikanTrackingLokasiService()
        super.onDestroyView()
    }
}