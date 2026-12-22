package com.example.mekanikgo.ui_pelanggan.menu_pesanan

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.example.mekanikgo.util.GeocoderHelper
import com.example.mekanikgo.util.OsmTileSource
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.card.MaterialCardView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailPesananPelangganFragment :
    Fragment(R.layout.fragment_detail_pesanan_pelanggan) {

    private val db = FirebaseFirestore.getInstance()
    private var pesananListener: ListenerRegistration? = null
    private var geocodeJob: Job? = null
    private var lastGeocodedLokasi: String? = null

    private lateinit var tvStatus: TextView
    private lateinit var tvKodePesanan: TextView
    private lateinit var tvWaktuPesanan: TextView
    private lateinit var tvNamaBengkel: TextView
    private lateinit var tvAlamatBengkel: TextView
    private lateinit var tvLayanan: TextView
    private lateinit var tvKendaraan: TextView
    private lateinit var tvKeluhan: TextView
    private lateinit var tvCatatan: TextView
    private lateinit var tvJadwal: TextView
    private lateinit var tvLokasi: TextView

    private lateinit var cardStatusPesanan: MaterialCardView
    private lateinit var viewStatusIcon: MaterialCardView
    private lateinit var imgStatusIcon: ImageView
    private lateinit var layoutInfoStatus: View
    private lateinit var tvInfoStatus: TextView
    private lateinit var imgFotoBengkelDetail: ImageView
    private lateinit var tvJamOperasionalBengkelDetail: TextView

    private lateinit var cardLiveLocationMekanik: CardView
    private lateinit var tvInfoLiveLocation: TextView
    private lateinit var btnLacakMekanik: Button
    private lateinit var mapViewPelanggan: MapView

    private lateinit var btnBatalkanPesanan: View
    private lateinit var btnChatMekanik: View
    private lateinit var btnBeriRating: View

    private lateinit var cardPembayaran: CardView
    private lateinit var tvTotalBiayaPesanan: TextView
    private lateinit var tvStatusPembayaranPesanan: TextView
    private lateinit var btnBayarSekarang: Button

    private var mekanikMarker: Marker? = null
    private var pelangganMarker: Marker? = null
    private var routePolyline: Polyline? = null

    private var mekanikLat: Double? = null
    private var mekanikLng: Double? = null
    private var pelangganLat: Double? = null
    private var pelangganLng: Double? = null
    private var lokasiPelangganString = ""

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

        tvStatus = view.findViewById(R.id.tvStatus)
        tvKodePesanan = view.findViewById(R.id.tvKodePesanan)
        tvWaktuPesanan = view.findViewById(R.id.tvWaktuPesanan)
        tvNamaBengkel = view.findViewById(R.id.tvNamaBengkel)
        tvAlamatBengkel = view.findViewById(R.id.tvAlamatBengkel)
        imgFotoBengkelDetail =
            view.findViewById(R.id.imgFotoBengkelDetail)

        tvJamOperasionalBengkelDetail =
            view.findViewById(R.id.tvJamOperasionalBengkelDetail)
        tvLayanan = view.findViewById(R.id.tvLayanan)

        tvKendaraan = view.findViewById(R.id.tvKendaraan)
        tvKeluhan = view.findViewById(R.id.tvKeluhan)
        tvCatatan = view.findViewById(R.id.tvCatatan)
        tvJadwal = view.findViewById(R.id.tvJadwal)
        tvLokasi = view.findViewById(R.id.tvLokasi)

        cardStatusPesanan = view.findViewById(R.id.cardStatusPesanan)
        viewStatusIcon = view.findViewById(R.id.viewStatusIcon)
        imgStatusIcon = view.findViewById(R.id.imgStatusIcon)
        layoutInfoStatus = view.findViewById(R.id.layoutInfoStatus)
        tvInfoStatus = view.findViewById(R.id.tvInfoStatus)

        cardLiveLocationMekanik =
            view.findViewById(R.id.cardLiveLocationMekanik)
        tvInfoLiveLocation =
            view.findViewById(R.id.tvInfoLiveLocation)
        btnLacakMekanik =
            view.findViewById(R.id.btnLacakMekanik)
        mapViewPelanggan =
            view.findViewById(R.id.mapViewPelanggan)

        mapViewPelanggan.setTileSource(OsmTileSource.MAPS_HOT)
        mapViewPelanggan.setMultiTouchControls(true)

        btnBatalkanPesanan =
            view.findViewById(R.id.btnBatalkanPesanan)
        btnChatMekanik =
            view.findViewById(R.id.btnChatMekanik)
        btnBeriRating =
            view.findViewById(R.id.btnBeriRating)

        cardPembayaran =
            view.findViewById(R.id.cardPembayaran)
        tvTotalBiayaPesanan =
            view.findViewById(R.id.tvTotalBiayaPesanan)
        tvStatusPembayaranPesanan =
            view.findViewById(R.id.tvStatusPembayaranPesanan)
        btnBayarSekarang =
            view.findViewById(R.id.btnBayarSekarang)

        view.findViewById<ImageView>(R.id.btnBack)
            .setOnClickListener {
                findNavController().popBackStack()
            }

        btnLacakMekanik.setOnClickListener {
            bukaRuteMekanikDiMaps(
                mekanikLat,
                mekanikLng,
                lokasiPelangganString
            )
        }

        val pesananId = arguments?.getString("pesananId") ?: return
        loadPesanan(pesananId)
    }

    // ==========================================
    // TAMPILAN STATUS DAN KETERANGAN
    // ==========================================

    private fun buatBackground(
        warna: Int,
        radius: Float
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(warna)
            cornerRadius = radius
        }
    }

    private fun aturTampilanStatus(status: String) {

        val warnaLatar: Int
        val warnaIkon: Int
        val warnaTeksIkon: Int
        val warnaKotakInfo: Int
        val warnaTeksInfo: Int
        val ikon: Int
        val keterangan: String

        when (status.lowercase()) {

            "menunggu" -> {
                warnaLatar = Color.parseColor("#FFF2D2")
                warnaIkon = Color.parseColor("#FFC21A")
                warnaTeksIkon = Color.parseColor("#493B16")
                warnaKotakInfo = Color.parseColor("#FFF4D5")
                warnaTeksInfo = Color.parseColor("#493B16")
                ikon = R.drawable.schedule
                keterangan =
                    "Mekanik akan segera menerima pesanan Anda"
            }

            "diproses" -> {
                warnaLatar = Color.parseColor("#E7F0FF")
                warnaIkon = Color.parseColor("#1877F2")
                warnaTeksIkon = Color.WHITE
                warnaKotakInfo = Color.parseColor("#EAF3FF")
                warnaTeksInfo = Color.parseColor("#234D7D")
                ikon = R.drawable.ic_tools
                keterangan =
                    "Mekanik telah menerima pesanan dan sedang mempersiapkan layanan untuk Anda"
            }

            "selesai" -> {
                warnaLatar = Color.parseColor("#E0F3E9")
                warnaIkon = Color.parseColor("#16834A")
                warnaTeksIkon = Color.WHITE
                warnaKotakInfo = Color.parseColor("#E8F5E9")
                warnaTeksInfo = Color.parseColor("#245B2A")
                ikon = R.drawable.ic_check_circle
                keterangan =
                    "Pesanan telah selesai. Terima kasih telah menggunakan MekanikGo!"
            }

            "dibatalkan" -> {
                warnaLatar = Color.parseColor("#E8E8ED")
                warnaIkon = Color.parseColor("#414650")
                warnaTeksIkon = Color.WHITE
                warnaKotakInfo = Color.parseColor("#FDECEC")
                warnaTeksInfo = Color.parseColor("#8B2929")
                ikon = R.drawable.close
                keterangan =
                    "Pesanan ini telah dibatalkan"
            }
            
            "ditolak" -> {
                warnaLatar = Color.parseColor("#FDECEC")
                warnaIkon = Color.parseColor("#D32F2F")
                warnaTeksIkon = Color.WHITE
                warnaKotakInfo = Color.parseColor("#FDECEC")
                warnaTeksInfo = Color.parseColor("#8B2929")
                ikon = R.drawable.close
                keterangan =
                    "Maaf, pesanan Anda ditolak oleh bengkel"
            }


            else -> {
                warnaLatar = Color.parseColor("#FFF2D2")
                warnaIkon = Color.parseColor("#FFC21A")
                warnaTeksIkon = Color.parseColor("#493B16")
                warnaKotakInfo = Color.parseColor("#FFF4D5")
                warnaTeksInfo = Color.parseColor("#493B16")
                ikon = R.drawable.schedule
                keterangan = "Informasi status pesanan"
            }
        }

        // Kotak utama status: rounded tanpa outline
        cardStatusPesanan.setCardBackgroundColor(warnaLatar)
        cardStatusPesanan.strokeWidth = 0

        // Latar belakang ikon
        viewStatusIcon.setCardBackgroundColor(warnaIkon)

        // Ikon dan warna ikon
        imgStatusIcon.setImageResource(ikon)
        imgStatusIcon.setColorFilter(warnaTeksIkon)

        // Kotak informasi status
        layoutInfoStatus.background =
            buatBackground(warnaKotakInfo, 28f)

        tvInfoStatus.setTextColor(warnaTeksInfo)
        tvInfoStatus.text = keterangan
        layoutInfoStatus.visibility = View.VISIBLE
    }

    // ==========================================
    // MEMUAT DATA PESANAN
    // ==========================================

    private fun loadPesanan(pesananId: String) {

        pesananListener?.remove()

        pesananListener = db.collection("pesanan")
            .document(pesananId)
            .addSnapshotListener { doc, error ->

                if (!isAdded || view == null || error != null || doc == null || !doc.exists()) {
                    return@addSnapshotListener
                }

                val status = doc.getString("status") ?: ""
                val kodePesanan = doc.getString("kodePesanan") ?: ""
                val waktuPesanan =
                    doc.getLong("waktuPesanan")
                        ?: doc.getDouble("waktuPesanan")?.toLong()
                        ?: 0L
                val namaBengkel = doc.getString("namaBengkel") ?: ""
                val layanan = doc.getString("layanan") ?: ""
                val merekKendaraan = doc.getString("merekKendaraan") ?: ""
                val modelKendaraan = doc.getString("modelKendaraan") ?: ""
                val nomorPolisi = doc.getString("nomorPolisi") ?: ""
                val keluhan = doc.getString("keluhan") ?: "-"
                val catatan = doc.getString("catatan") ?: "-"
                val lokasi = doc.getString("lokasi") ?: ""
                val tanggal = doc.getString("tanggal") ?: ""
                val jam = doc.getString("jam") ?: ""
                val bengkelId = doc.getString("bengkelId") ?: ""
                val userId = doc.getString("userId") ?: ""
                val mekanikId = doc.getString("mekanikId") ?: ""

                val statusPermintaanPembatalan =
                    doc.getString("statusPermintaanPembatalan") ?: ""

                val statusPembayaran =
                    doc.getString("statusPembayaran") ?: "belum_dibayar"

                val totalBiaya =
                    doc.getLong("totalBiaya")
                        ?: doc.getDouble("totalBiaya")?.toLong()
                        ?: 0L

                val mLat = doc.getDouble("mekanikLat")
                val mLng = doc.getDouble("mekanikLng")
                val pLat = doc.getDouble("pelangganLat")
                val pLng = doc.getDouble("pelangganLng")

                lokasiPelangganString = lokasi

                if (pLat != null && pLng != null &&
                    (pLat != 0.0 || pLng != 0.0)
                ) {
                    pelangganLat = pLat
                    pelangganLng = pLng
                } else if (
                    lokasi.isNotEmpty() &&
                    (pelangganLat == null || pelangganLat == 0.0)
                ) {
                    geocodingPelangganLokasi(lokasi)
                }

                // Data utama pesanan
                tvKodePesanan.text = kodePesanan

                tvWaktuPesanan.text =
                    if (waktuPesanan > 0L) {
                        val formatWaktu = SimpleDateFormat(
                            "dd MMM yyyy, HH:mm",
                            Locale.forLanguageTag("id-ID")
                        )

                        formatWaktu.format(Date(waktuPesanan))
                    } else {
                        "Waktu pesanan tidak tersedia"
                    }

                tvNamaBengkel.text =
                    if (namaBengkel.isNotBlank()) namaBengkel else "-"

                tvLayanan.text =
                    if (layanan.isNotBlank()) layanan else "-"

                tvKendaraan.text =
                    listOf(merekKendaraan, modelKendaraan)
                        .filter { it.isNotBlank() }
                        .joinToString(" ") +
                            (if (nomorPolisi.isNotBlank()) " • $nomorPolisi" else "")

                tvKeluhan.text =
                    if (keluhan.isNotBlank()) keluhan else "-"

                tvCatatan.text =
                    if (catatan.isNotBlank()) catatan else "-"

                tvJadwal.text =
                    if (jam == "Datang Segera") {
                        "Datang Segera"
                    } else {
                        "$tanggal • $jam"
                    }

                tvLokasi.text =
                    if (lokasi.isNotBlank()) lokasi else "-"

                // Warna status dan kotak keterangan
                aturTampilanStatus(status)

                var namaMekanik = ""

                // ==========================================
                // STATUS MENUNGGU
                // ==========================================

                when (status.lowercase()) {

                    "menunggu" -> {
                        cardLiveLocationMekanik.visibility = View.GONE
                        btnBatalkanPesanan.visibility = View.VISIBLE
                        btnChatMekanik.visibility = View.GONE
                        btnBeriRating.visibility = View.GONE
                        cardPembayaran.visibility = View.GONE
                        btnBayarSekarang.visibility = View.GONE

                        tvStatus.text = "Menunggu Konfirmasi Bengkel"
                    }

                    // ==========================================
                    // STATUS DIPROSES
                    // ==========================================

                    "diproses" -> {

                        val menungguKeputusan =
                            statusPermintaanPembatalan == "menunggu"

                        btnBatalkanPesanan.visibility =
                            if (menungguKeputusan) View.GONE else View.VISIBLE

                        btnBeriRating.visibility = View.GONE
                        cardPembayaran.visibility = View.GONE
                        btnBayarSekarang.visibility = View.GONE

                        tvStatus.text =
                            if (menungguKeputusan) {
                                "Menunggu Keputusan Pembatalan"
                            } else {
                                "Pesanan Sedang Diproses"
                            }

                        if (menungguKeputusan) {
                            tvInfoStatus.text =
                                "Permintaan pembatalan Anda sedang menunggu keputusan mekanik"
                        } else {
                            tvInfoStatus.text =
                                "Mekanik sedang menuju atau mempersiapkan kedatangan ke lokasi Anda"
                        }

                        cardLiveLocationMekanik.visibility = View.VISIBLE

                        if (mLat != null && mLng != null &&
                            (mLat != 0.0 || mLng != 0.0)
                        ) {
                            mekanikLat = mLat
                            mekanikLng = mLng

                            tvInfoLiveLocation.text =
                                "Mekanik sedang dalam perjalanan menuju tempat Anda..."

                            btnLacakMekanik.visibility = View.VISIBLE

                            updatePetaPelanggan(
                                mLat,
                                mLng,
                                pelangganLat,
                                pelangganLng
                            )
                        } else {
                            tvInfoLiveLocation.text =
                                "Mekanik belum mengaktifkan lokasi atau lokasi sedang diperbarui..."

                            btnLacakMekanik.visibility = View.GONE
                        }

                        if (mekanikId.isNotEmpty()) {
                            btnChatMekanik.visibility = View.VISIBLE

                            btnChatMekanik.setOnClickListener {
                                val bundle = Bundle().apply {
                                    putString("pesananId", pesananId)
                                    putString("userId", userId)
                                    putString("mekanikId", mekanikId)
                                    putString("bengkelId", bengkelId)
                                }

                                findNavController().navigate(
                                    R.id.chatDetailPelangganFragment,
                                    bundle
                                )
                            }

                            db.collection("mekanik")
                                .document(mekanikId)
                                .get()
                                .addOnSuccessListener { mDoc ->
                                    namaMekanik =
                                        mDoc.getString("nama") ?: ""
                                }
                        } else {
                            btnChatMekanik.visibility = View.GONE
                        }
                    }

                    // ==========================================
                    // STATUS SELESAI
                    // ==========================================

                    "selesai" -> {
                        cardLiveLocationMekanik.visibility = View.GONE
                        btnBatalkanPesanan.visibility = View.GONE
                        btnChatMekanik.visibility = View.GONE
                        btnBeriRating.visibility = View.VISIBLE
                        cardPembayaran.visibility = View.VISIBLE
                        btnBayarSekarang.visibility = View.VISIBLE

                        tvStatus.text = "Pesanan Selesai"

                        val formatRupiah =
                            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
                                .apply {
                                    maximumFractionDigits = 0
                                    minimumFractionDigits = 0
                                }

                        tvTotalBiayaPesanan.text =
                            formatRupiah.format(totalBiaya)

                        tvStatusPembayaranPesanan.text =
                            when (statusPembayaran.lowercase()) {
                                "lunas" ->
                                    "Status pembayaran: Lunas"

                                "menunggu_konfirmasi" ->
                                    "Status pembayaran: Menunggu konfirmasi Cash"

                                else ->
                                    if (totalBiaya > 0L) {
                                        "Status pembayaran: Belum dibayar"
                                    } else {
                                        "Total biaya belum tersedia"
                                    }
                            }

                        btnBayarSekarang.text =
                            if (statusPembayaran.equals("lunas", true)) {
                                "Lihat Pembayaran"
                            } else {
                                "Bayar Sekarang"
                            }

                        btnBayarSekarang.isEnabled = totalBiaya > 0L

                        btnBayarSekarang.setOnClickListener {
                            val bundlePembayaran = Bundle().apply {
                                putString("pesananId", pesananId)
                            }

                            findNavController().navigate(
                                R.id.pembayaranFragment,
                                bundlePembayaran
                            )
                        }

                        btnBeriRating.setOnClickListener {
                            val bundle = Bundle().apply {
                                putString("pesananId", pesananId)
                                putString("namaBengkel", namaBengkel)
                                putString("kodePesanan", kodePesanan)
                                putString("bengkelId", bengkelId)
                            }

                            findNavController().navigate(
                                R.id.action_detailPesananFragment_to_beriPenilaianFragment,
                                bundle
                            )
                        }
                    }

                    // ==========================================
                    // STATUS DIBATALKAN
                    // ==========================================

                    "dibatalkan" -> {
                        cardLiveLocationMekanik.visibility = View.GONE
                        btnBatalkanPesanan.visibility = View.GONE
                        btnChatMekanik.visibility = View.GONE
                        btnBeriRating.visibility = View.GONE
                        cardPembayaran.visibility = View.GONE
                        btnBayarSekarang.visibility = View.GONE

                        tvStatus.text = "Pesanan Dibatalkan"
                    }
                    
                    // ==========================================
                    // STATUS DITOLAK
                    // ==========================================

                    "ditolak" -> {
                        cardLiveLocationMekanik.visibility = View.GONE
                        btnBatalkanPesanan.visibility = View.GONE
                        btnChatMekanik.visibility = View.GONE
                        btnBeriRating.visibility = View.GONE
                        cardPembayaran.visibility = View.GONE
                        btnBayarSekarang.visibility = View.GONE

                        tvStatus.text = "Pesanan Ditolak"
                    }

                }

                // ==========================================
                // MODE RIWAYAT PESANAN (READ ONLY)
                // ==========================================

                val modeRiwayat =
                    arguments?.getBoolean("modeRiwayat", false) ?: false

                if (modeRiwayat) {
                    cardLiveLocationMekanik.visibility = View.GONE
                    btnBatalkanPesanan.visibility = View.GONE
                    btnChatMekanik.visibility = View.GONE
                    btnBeriRating.visibility = View.GONE
                    btnBayarSekarang.visibility = View.GONE
                }

                // Ambil alamat bengkel dari Firestore
                if (bengkelId.isNotBlank()) {
                    db.collection("bengkel")
                        .document(bengkelId)
                        .get()
                        .addOnSuccessListener { bengkel ->

                            tvAlamatBengkel.text =
                                bengkel.getString("alamat") ?: "-"

                            val jamBuka = bengkel.getString("jamBuka") ?: ""
                            val jamTutup = bengkel.getString("jamTutup") ?: ""

                            tvJamOperasionalBengkelDetail.text =
                                if (jamBuka.isNotBlank() && jamTutup.isNotBlank()) {
                                    "$jamBuka - $jamTutup"
                                } else {
                                    "Jam operasional belum tersedia"
                                }

                            when (namaBengkel) {
                                "Prima Jaya Service" ->
                                    imgFotoBengkelDetail.setImageResource(R.drawable.bengkel_prima)

                                "Rezeki Motor" ->
                                    imgFotoBengkelDetail.setImageResource(R.drawable.bengkel_rezeki)

                                "GALA Auto Service" ->
                                    imgFotoBengkelDetail.setImageResource(R.drawable.bengkel_gala)

                                else ->
                                    imgFotoBengkelDetail.setImageResource(R.drawable.bengkel_rezeki)
                            }
                        }
                }

                // Tombol pembatalan
                btnBatalkanPesanan.setOnClickListener {
                    tampilkanDialogPembatalan(
                        pesananId,
                        userId,
                        bengkelId,
                        layanan,
                        namaMekanik,
                        status,
                        tanggal,
                        jam,
                        mekanikId
                    )
                }
            }
    }

    // ==========================================
    // UPDATE PETA PELANGGAN
    // ==========================================

    private fun updatePetaPelanggan(
        mLat: Double,
        mLng: Double,
        pLat: Double?,
        pLng: Double?
    ) {
        val mekanikPoint = GeoPoint(mLat, mLng)

        mapViewPelanggan.controller.setZoom(15.0)
        mapViewPelanggan.controller.setCenter(mekanikPoint)

        if (mekanikMarker == null) {
            mekanikMarker = Marker(mapViewPelanggan).apply {
                title = "Mekanik"
                snippet = "Posisi Terkini Mekanik"
                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
                mapViewPelanggan.overlays.add(this)
            }
        }

        mekanikMarker?.position = mekanikPoint

        if (pLat != null && pLng != null &&
            (pLat != 0.0 || pLng != 0.0)
        ) {
            val pelangganPoint = GeoPoint(pLat, pLng)

            if (pelangganMarker == null) {
                pelangganMarker = Marker(mapViewPelanggan).apply {
                    title = "Lokasi Anda (Pelanggan)"
                    setAnchor(
                        Marker.ANCHOR_CENTER,
                        Marker.ANCHOR_BOTTOM
                    )
                    mapViewPelanggan.overlays.add(this)
                }
            }

            pelangganMarker?.position = pelangganPoint

            if (routePolyline == null) {
                routePolyline = Polyline(mapViewPelanggan).apply {
                    outlinePaint.color =
                        Color.parseColor("#1565C0")
                    outlinePaint.strokeWidth = 10f
                    mapViewPelanggan.overlays.add(this)
                }
            }

            routePolyline?.setPoints(
                listOf(mekanikPoint, pelangganPoint)
            )
        }

        mapViewPelanggan.invalidate()
    }

    // ==========================================
    // GEOCODING LOKASI PELANGGAN
    // ==========================================

    private fun geocodingPelangganLokasi(alamat: String) {
        val appContext = context?.applicationContext ?: return
        if (geocodeJob?.isActive == true && lastGeocodedLokasi == alamat) return

        lastGeocodedLokasi = alamat
        geocodeJob?.cancel()
        geocodeJob = viewLifecycleOwner.lifecycleScope.launch {
            val result = GeocoderHelper.getFromLocationName(
                context = appContext,
                locationName = alamat,
                maxResults = 1
            )

            if (!isAdded || view == null) return@launch

            result.onSuccess { list ->
                val location = list.firstOrNull() ?: return@onSuccess
                pelangganLat = location.latitude
                pelangganLng = location.longitude

                val mLat = mekanikLat
                val mLng = mekanikLng
                if (mLat != null && mLng != null) {
                    updatePetaPelanggan(
                        mLat,
                        mLng,
                        pelangganLat,
                        pelangganLng
                    )
                }
            }
        }
    }

    // ==========================================
    // BUKA RUTE MEKANIK DI GOOGLE MAPS
    // ==========================================

    private fun bukaRuteMekanikDiMaps(
        mLat: Double?,
        mLng: Double?,
        lokasiPelanggan: String
    ) {
        if (mLat == null || mLng == null ||
            (mLat == 0.0 && mLng == 0.0)
        ) {
            Toast.makeText(
                requireContext(),
                "Koordinat lokasi mekanik belum tersedia",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val originParam = "$mLat,$mLng"

        val destinationParam =
            if (lokasiPelanggan.isNotEmpty() &&
                lokasiPelanggan != "-"
            ) {
                Uri.encode(lokasiPelanggan)
            } else {
                "$mLat,$mLng"
            }

        val mapsUrl =
            "https://www.google.com/maps/dir/?api=1&origin=$originParam&destination=$destinationParam&travelmode=driving"

        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(mapsUrl)
        )

        intent.setPackage("com.google.android.apps.maps")

        try {
            startActivity(intent)
        } catch (_: Exception) {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(mapsUrl)
                )
            )
        }
    }

    // ==========================================
    // DIALOG PEMBATALAN PESANAN
    // ==========================================

    private fun tampilkanDialogPembatalan(
        pesananId: String,
        userId: String,
        bengkelId: String,
        layanan: String,
        namaMekanik: String = "",
        status: String,
        tanggal: String,
        jam: String,
        mekanikId: String
    ) {
        val bottomSheetDialog =
            BottomSheetDialog(requireContext())

        val dialogView =
            layoutInflater.inflate(
                R.layout.dialog_konfirmasi_pembatalan,
                null
            )

        bottomSheetDialog.setContentView(dialogView)

        val tvDeskripsi =
            dialogView.findViewById<TextView>(
                R.id.tvDeskripsiPembatalan
            )

        if (status == "diproses" && tvDeskripsi != null) {
            tvDeskripsi.text =
                "Pesanan sudah diterima mekanik dan mekanik mungkin sedang bersiap menuju lokasi. Pembatalan harus mendapat persetujuan mekanik terlebih dahulu. Pesanan tetap diproses sampai mekanik mengambil keputusan."
        }

        val radioGroup =
            dialogView.findViewById<RadioGroup>(
                R.id.rgAlasanPembatalan
            )

        val btnBatalModal =
            dialogView.findViewById<View>(
                R.id.btnBatalModal
            )

        val btnYaBatalkanModal =
            dialogView.findViewById<View>(
                R.id.btnYaBatalkanModal
            )

        btnBatalModal?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        btnYaBatalkanModal?.setOnClickListener {
            val selectedId =
                radioGroup?.checkedRadioButtonId ?: -1

            val alasan =
                if (selectedId != -1) {
                    dialogView.findViewById<RadioButton>(
                        selectedId
                    )?.text?.toString() ?: "Lainnya"
                } else {
                    "Tidak disebutkan"
                }

            batalkanPesanan(
                pesananId,
                userId,
                bengkelId,
                layanan,
                alasan,
                status,
                tanggal,
                jam,
                mekanikId
            )

            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()
    }

    // ==========================================
    // MENGHITUNG MENIT MENUJU JADWAL
    // ==========================================

    private fun menitMenujuJadwal(
        tanggal: String,
        jam: String
    ): Long? {
        if (jam.isBlank() ||
            jam.equals("Datang Segera", ignoreCase = true)
        ) {
            return null
        }

        val jamMulai =
            Regex("^\\s*(\\d{1,2}:\\d{2})")
                .find(jam)
                ?.groupValues
                ?.get(1)
                ?: return null

        return try {
            val format =
                SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale.forLanguageTag("id-ID")
                ).apply {
                    isLenient = false
                }

            val waktuJadwal =
                format.parse("$tanggal $jamMulai")
                    ?: return null

            (waktuJadwal.time -
                    System.currentTimeMillis()) / 60000L

        } catch (_: Exception) {
            null
        }
    }

    // ==========================================
    // PROSES PEMBATALAN PESANAN
    // ==========================================

    private fun batalkanPesanan(
        pesananId: String,
        userId: String,
        bengkelId: String,
        layanan: String,
        alasan: String,
        statusSaatDialog: String,
        tanggal: String,
        jam: String,
        mekanikId: String
    ) {
        val pesananRef =
            db.collection("pesanan").document(pesananId)

        val sekarang = System.currentTimeMillis()

        db.runTransaction { transaction ->

            val snapshot = transaction.get(pesananRef)

            val statusSekarang =
                snapshot.getString("status")

            val statusPermintaan =
                snapshot.getString("statusPermintaanPembatalan")
                    ?: ""

            if (statusSekarang == "menunggu") {

                transaction.update(
                    pesananRef,
                    mapOf(
                        "status" to "dibatalkan",
                        "alasanPembatalan" to alasan,
                        "waktuPembatalan" to sekarang
                    )
                )

                "langsung"

            } else if (
                statusSekarang == "diproses" &&
                statusPermintaan != "menunggu"
            ) {

                transaction.update(
                    pesananRef,
                    mapOf(
                        "alasanPembatalan" to alasan,
                        "waktuPermintaanPembatalan" to sekarang,
                        "statusPermintaanPembatalan" to "menunggu"
                    )
                )

                "persetujuan"

            } else {
                null
            }

        }.addOnSuccessListener { hasil ->

            if (hasil == null) {
                Toast.makeText(
                    requireContext(),
                    "Pesanan sudah berubah dan tidak dapat dibatalkan.",
                    Toast.LENGTH_LONG
                ).show()
                return@addOnSuccessListener
            }

            val menunggu = hasil == "persetujuan"

            val judul =
                if (menunggu) {
                    "Permintaan pembatalan pesanan"
                } else {
                    "Pesanan dibatalkan"
                }

            val pesan =
                if (menunggu) {
                    "Pelanggan meminta pembatalan. Alasan: $alasan. Mohon tinjau pada detail tugas aktif."
                } else {
                    "Pesanan dibatalkan. Alasan: $alasan"
                }

            val waktu = System.currentTimeMillis()
            val batch = db.batch()

            if (userId.isNotBlank()) {
                val notifPelanggan =
                    db.collection("notifikasi").document()

                batch.set(
                    notifPelanggan,
                    hashMapOf(
                        "userId" to userId,
                        "bengkelId" to bengkelId,
                        "pesananId" to pesananId,
                        "judul" to if (menunggu) {
                            "Permintaan pembatalan dikirim"
                        } else {
                            "Pesanan dibatalkan"
                        },
                        "pesan" to if (menunggu) {
                            "Permintaan pembatalan Anda menunggu keputusan mekanik."
                        } else {
                            "Pesanan Anda berhasil dibatalkan. Alasan: $alasan"
                        },
                        "kategori" to "pesanan",
                        "statusPesanan" to if (menunggu) {
                            "diproses"
                        } else {
                            "dibatalkan"
                        },
                        "waktu" to waktu,
                        "dibaca" to false
                    )
                )
            }

            if (
                mekanikId.isNotBlank() &&
                statusSaatDialog == "diproses"
            ) {
                val notifMekanik =
                    db.collection("notifikasi").document()

                batch.set(
                    notifMekanik,
                    hashMapOf(
                        "userId" to mekanikId,
                        "bengkelId" to bengkelId,
                        "pesananId" to pesananId,
                        "judul" to if (menunggu) {
                            judul
                        } else {
                            "Pesanan dibatalkan pelanggan"
                        },
                        "pesan" to if (menunggu) {
                            pesan
                        } else {
                            "Pelanggan membatalkan pesanan. Alasan: $alasan"
                        },
                        "kategori" to "pesanan",
                        "statusPesanan" to if (menunggu) {
                            "diproses"
                        } else {
                            "dibatalkan"
                        },
                        "waktu" to waktu,
                        "dibaca" to false
                    )
                )
            }

            batch.commit().addOnFailureListener { e ->
                Toast.makeText(
                    requireContext(),
                    "Data tersimpan, tetapi notifikasi gagal dikirim: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

            if (menunggu) {
                Toast.makeText(
                    requireContext(),
                    "Permintaan dikirim. Tunggu keputusan mekanik.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Pesanan berhasil dibatalkan",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().popBackStack()
            }

        }.addOnFailureListener {
            Toast.makeText(
                requireContext(),
                it.message ?: "Gagal memproses pembatalan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ==========================================
    // LIFECYCLE PETA
    // ==========================================

    override fun onResume() {
        super.onResume()

        if (::mapViewPelanggan.isInitialized) {
            mapViewPelanggan.onResume()
        }
    }

    override fun onPause() {
        super.onPause()

        if (::mapViewPelanggan.isInitialized) {
            mapViewPelanggan.onPause()
        }
    }

    override fun onDestroyView() {
        geocodeJob?.cancel()
        geocodeJob = null
        lastGeocodedLokasi = null
        pesananListener?.remove()
        pesananListener = null
        super.onDestroyView()
    }
}
