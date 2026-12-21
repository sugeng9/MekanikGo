
package com.example.mekanikgo.ui_mekanik.dashboard

import android.content.Context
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
import com.example.mekanikgo.model.PesananMasuk
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class DashboardMekanikFragment : Fragment(R.layout.fragment_dashboard_mekanik) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var layoutBelumAdaTugas: LinearLayout
    private lateinit var layoutTugasAktif: LinearLayout
    private lateinit var tvBelumAdaTugas: TextView

    private lateinit var tvNamaPelanggan: TextView
    private lateinit var tvJenisLayanan: TextView
    private lateinit var tvAlamatPelanggan: TextView
    private lateinit var tvStatusPengerjaan: TextView

    private lateinit var btnDetailTugas: Button
    private lateinit var btnLihatPesananMasuk: Button

    private lateinit var tvJumlahHariIni: TextView
    private lateinit var tvJumlahSelesai: TextView

    private lateinit var cardPesananMasuk: androidx.cardview.widget.CardView
    private lateinit var cardPesananSelesai: androidx.cardview.widget.CardView

    // STATUS ON DUTY / OFF DUTY TOGGLE BADGE
    private lateinit var layoutStatusToggle: LinearLayout
    private lateinit var imgStatusDot: ImageView
    private lateinit var tvStatus: TextView
    private var isOnDuty: Boolean = true

    private var tugasAktif: PesananMasuk? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // STATUS BADGE
        layoutStatusToggle = view.findViewById(R.id.btnToggleStatus)
        imgStatusDot = view.findViewById(R.id.imgStatusDot)
        tvStatus = view.findViewById(R.id.tvStatus)

        layoutBelumAdaTugas = view.findViewById(R.id.layoutBelumAdaTugas)
        tvBelumAdaTugas = view.findViewById(R.id.tvBelumAdaTugas)
        layoutTugasAktif = view.findViewById(R.id.layoutTugasAktif)

        tvNamaPelanggan = view.findViewById(R.id.tvNamaPelanggan)
        tvJenisLayanan = view.findViewById(R.id.tvJenisLayanan)
        tvAlamatPelanggan = view.findViewById(R.id.tvAlamatPelanggan)
        tvStatusPengerjaan = view.findViewById(R.id.tvStatusPengerjaan)

        btnDetailTugas = view.findViewById(R.id.btnDetailTugas)
        btnLihatPesananMasuk = view.findViewById(R.id.btnLihatPesananMasuk)

        tvJumlahHariIni = view.findViewById(R.id.tvJumlahHariIni)
        tvJumlahSelesai = view.findViewById(R.id.tvJumlahSelesai)

        cardPesananMasuk = view.findViewById(R.id.cardPesananMasuk)
        cardPesananSelesai = view.findViewById(R.id.cardPesananSelesai)

        loadDataMekanik(view)
        loadStatusMekanik()
        loadJumlahHariIni()
        loadJumlahSelesai()
        loadTugasAktif()

        layoutStatusToggle.setOnClickListener {
            toggleDutyStatus()
        }

        // TOMBOL BANNER: LIHAT PESANAN MASUK
        btnLihatPesananMasuk.setOnClickListener {
            bukaTabPesanan("masuk")
        }

        cardPesananMasuk.setOnClickListener {
            bukaTabPesanan("masuk")
        }

        cardPesananSelesai.setOnClickListener {
            bukaTabPesanan("riwayat")
        }
    }

    private fun bukaTabPesanan(tab: String) {
        val bundle = Bundle().apply {
            putString("tab", tab)
        }

        findNavController().navigate(
            R.id.action_dashboardMekanikFragment_to_orderMekanikFragment,
            bundle
        )
    }

    private fun getBengkelId(): String {
        return requireActivity()
            .getSharedPreferences("mekanik_session", Context.MODE_PRIVATE)
            .getString("bengkelId", "") ?: ""
    }

    private fun loadStatusMekanik() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("mekanik")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) return@addOnSuccessListener

                val boolDuty = doc.getBoolean("isOnDuty")

                val statusText = doc.getString("status")
                    ?: doc.getString("statusMekanik")

                isOnDuty = boolDuty
                    ?: statusText?.equals("Online", ignoreCase = true)
                            ?: true

                updateUiStatus(isOnDuty)
            }
    }

    private fun toggleDutyStatus() {
        val viewRoot = view ?: return
        val uid = auth.currentUser?.uid ?: return

        // MENCEGAH KLIK GANDA SAAT PROSES PENYIMPANAN
        layoutStatusToggle.isClickable = false
        layoutStatusToggle.isEnabled = false

        val targetDutyState = !isOnDuty

        val statusText = if (targetDutyState) "Online" else "Offline"

        val updateData = mapOf(
            "isOnDuty" to targetDutyState,
            "statusMekanik" to statusText,
            "status" to statusText
        )

        db.collection("mekanik")
            .document(uid)
            .set(updateData, SetOptions.merge())
            .addOnSuccessListener {
                layoutStatusToggle.isClickable = true
                layoutStatusToggle.isEnabled = true

                isOnDuty = targetDutyState
                updateUiStatus(isOnDuty)

                val pesan = if (isOnDuty) {
                    "Status Anda sekarang ON DUTY (Online - Siap Menerima Pesanan)"
                } else {
                    "Status Anda sekarang OFF DUTY (Offline - Istirahat)"
                }

                Snackbar.make(viewRoot, pesan, Snackbar.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                layoutStatusToggle.isClickable = true
                layoutStatusToggle.isEnabled = true

                Snackbar.make(
                    viewRoot,
                    "Gagal memperbarui status On Duty: ${e.localizedMessage}",
                    Snackbar.LENGTH_LONG
                ).show()
            }
    }

    private fun updateUiStatus(duty: Boolean) {
        if (duty) {
            layoutStatusToggle.setBackgroundResource(R.drawable.bg_status_online)
            imgStatusDot.setColorFilter(Color.parseColor("#2E7D32"))
            tvStatus.text = "Online"
            tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            tvBelumAdaTugas.text = "Belum ada tugas saat ini"
        } else {
            layoutStatusToggle.setBackgroundResource(R.drawable.bg_chip_unselected)
            imgStatusDot.setColorFilter(Color.parseColor("#757575"))
            tvStatus.text = "Offline"
            tvStatus.setTextColor(Color.parseColor("#757575"))
            tvBelumAdaTugas.text = "Anda sedang Off Duty"
        }
    }

    private fun loadDataMekanik(view: View) {
        val tvHalo = view.findViewById<TextView>(R.id.tvHalo)
        val tvNamaBengkel = view.findViewById<TextView>(R.id.tvNamaBengkel)

        val uid = auth.currentUser?.uid ?: return

        db.collection("mekanik")
            .document(uid)
            .get()
            .addOnSuccessListener { mekanikDoc ->
                val namaMekanik = mekanikDoc.getString("nama") ?: "Mekanik"
                val bengkelId = mekanikDoc.getString("bengkelId") ?: ""

                tvHalo.text = "Halo, $namaMekanik!"

                db.collection("bengkel")
                    .document(bengkelId)
                    .get()
                    .addOnSuccessListener { bengkelDoc ->
                        val namaBengkel =
                            bengkelDoc.getString("namaBengkel") ?: "-"

                        tvNamaBengkel.text = namaBengkel
                    }
            }
    }

    private fun loadTugasAktif() {
        val mekanikId = auth.currentUser?.uid ?: return

        db.collection("pesanan")
            .whereEqualTo("status", "diproses")
            .whereEqualTo("bengkelId", getBengkelId())
            .whereEqualTo("mekanikId", mekanikId)
            .limit(1)
            .get()
            .addOnSuccessListener { result ->

                if (result.isEmpty) {
                    layoutBelumAdaTugas.visibility = View.VISIBLE
                    layoutTugasAktif.visibility = View.GONE
                    return@addOnSuccessListener
                }

                val document = result.documents[0]

                tugasAktif = PesananMasuk(
                    id = document.id,
                    userId = document.getString("userId") ?: "",
                    bengkelId = document.getString("bengkelId") ?: "",
                    layanan = document.getString("layanan") ?: "",
                    merekKendaraan = document.getString("merekKendaraan") ?: "",
                    modelKendaraan = document.getString("modelKendaraan") ?: "",
                    nomorPolisi = document.getString("nomorPolisi") ?: "",
                    keluhan = document.getString("keluhan") ?: "",
                    lokasi = document.getString("lokasi") ?: "",
                    jam = document.getString("jam") ?: "",
                    status = document.getString("status") ?: "",
                    kodePesanan = document.getString("kodePesanan") ?: "",
                    tanggal = document.getString("tanggal") ?: "",
                    namaBengkel = document.getString("namaBengkel") ?: "",
                    alamatBengkel = document.getString("alamatBengkel") ?: "",
                    catatan = document.getString("catatan") ?: ""
                )

                db.collection("users")
                    .document(tugasAktif!!.userId)
                    .get()
                    .addOnSuccessListener { user ->

                        tugasAktif!!.namaPelanggan =
                            user.getString("namaLengkap") ?: "-"

                        layoutBelumAdaTugas.visibility = View.GONE
                        layoutTugasAktif.visibility = View.VISIBLE

                        tvNamaPelanggan.text = tugasAktif!!.namaPelanggan
                        tvJenisLayanan.text = tugasAktif!!.layanan
                        tvAlamatPelanggan.text = tugasAktif!!.lokasi
                        tvStatusPengerjaan.text = "Status : Diproses"

                        btnDetailTugas.setOnClickListener {
                            val bundle = Bundle().apply {
                                putString("id", tugasAktif!!.id)
                                putString("userId", tugasAktif!!.userId)
                                putString("bengkelId", tugasAktif!!.bengkelId)
                                putString("nama", tugasAktif!!.namaPelanggan)
                                putString("layanan", tugasAktif!!.layanan)
                                putString(
                                    "merekKendaraan",
                                    tugasAktif!!.merekKendaraan
                                )
                                putString(
                                    "modelKendaraan",
                                    tugasAktif!!.modelKendaraan
                                )
                                putString(
                                    "nomorPolisi",
                                    tugasAktif!!.nomorPolisi
                                )
                                putString("keluhan", tugasAktif!!.keluhan)
                                putString("lokasi", tugasAktif!!.lokasi)
                                putString("jam", tugasAktif!!.jam)
                                putString("status", tugasAktif!!.status)
                                putString(
                                    "kodePesanan",
                                    tugasAktif!!.kodePesanan
                                )
                                putString("tanggal", tugasAktif!!.tanggal)
                                putString(
                                    "namaBengkel",
                                    tugasAktif!!.namaBengkel
                                )
                                putString(
                                    "alamatBengkel",
                                    tugasAktif!!.alamatBengkel
                                )
                                putString("catatan", tugasAktif!!.catatan)
                            }

                            findNavController().navigate(
                                R.id.detailTugasAktifFragment,
                                bundle
                            )
                        }
                    }
            }
    }

    private fun loadJumlahHariIni() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("mekanik")
            .document(uid)
            .get()
            .addOnSuccessListener { mekanikDoc ->

                val spesialisasiMekanik =
                    mekanikDoc.get("spesialisasi") as? List<*>
                        ?: emptyList<Any>()

                val daftarSpesialisasi = spesialisasiMekanik
                    .filterIsInstance<String>()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }

                db.collection("pesanan")
                    .whereEqualTo("bengkelId", getBengkelId())
                    .whereEqualTo("status", "menunggu")
                    .get()
                    .addOnSuccessListener { result ->

                        var jumlahPesanan = 0

                        for (document in result) {
                            val layanan =
                                document.getString("layanan")?.trim() ?: ""

                            val sesuaiSpesialisasi =
                                daftarSpesialisasi.any {
                                    it.equals(layanan, ignoreCase = true)
                                }

                            if (sesuaiSpesialisasi || daftarSpesialisasi.isEmpty()) {
                                jumlahPesanan++
                            }
                        }

                        tvJumlahHariIni.text = jumlahPesanan.toString()
                    }
            }
    }

    private fun loadJumlahSelesai() {
        val mekanikId = auth.currentUser?.uid ?: return

        db.collection("pesanan")
            .whereEqualTo("bengkelId", getBengkelId())
            .whereEqualTo("status", "selesai")
            .whereEqualTo("mekanikId", mekanikId)
            .get()
            .addOnSuccessListener { result ->
                tvJumlahSelesai.text = result.size().toString()
            }
    }
}
