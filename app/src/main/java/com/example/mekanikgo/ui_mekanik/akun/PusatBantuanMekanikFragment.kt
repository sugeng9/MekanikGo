package com.example.mekanikgo.ui_mekanik.akun

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.FaqAdapter
import com.example.mekanikgo.model.FaqItem
import com.example.mekanikgo.model.HelpReport
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PusatBantuanMekanikFragment : Fragment(R.layout.fragment_pusat_bantuan_mekanik) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var rvFaq: RecyclerView
    private lateinit var etSearchFaq: EditText
    private lateinit var tvEmptyFaq: TextView
    private lateinit var adapter: FaqAdapter

    private val masterFaqList = ArrayList<FaqItem>()
    private val filteredFaqList = ArrayList<FaqItem>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val btnHubungiAdmin = view.findViewById<Button>(R.id.btnHubungiAdmin)
        val btnLaporkanMasalah = view.findViewById<Button>(R.id.btnLaporkanMasalah)
        val btnRiwayatLaporan = view.findViewById<Button>(R.id.btnRiwayatLaporan)

        rvFaq = view.findViewById(R.id.rvFaq)
        etSearchFaq = view.findViewById(R.id.etSearchFaq)
        tvEmptyFaq = view.findViewById(R.id.tvEmptyFaq)

        rvFaq.layoutManager = LinearLayoutManager(requireContext())
        adapter = FaqAdapter(filteredFaqList)
        rvFaq.adapter = adapter

        initDataFaq()

        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }

        // HUBUNGI ADMIN BENGKEL (INTENT WHATSAPP)
        btnHubungiAdmin?.setOnClickListener {
            val noWaAdmin = "6281234567890"
            val pesan = "Halo Admin MekanikGo, saya Mitra Mekanik butuh bantuan terkait tugas."
            val url = "https://api.whatsapp.com/send?phone=$noWaAdmin&text=${Uri.encode(pesan)}"
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(requireContext(), "Aplikasi WhatsApp tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        }

        // LAPORKAN MASALAH (MODAL FORM)
        btnLaporkanMasalah?.setOnClickListener {
            tampilkanFormLaporkanMasalah()
        }

        // RIWAYAT LAPORAN SAYA
        btnRiwayatLaporan?.setOnClickListener {
            findNavController().navigate(R.id.action_pusatBantuanMekanikFragment_to_riwayatLaporanMekanikFragment)
        }

        // SEARCH FAQ FILTER
        etSearchFaq.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterFaq(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun initDataFaq() {
        masterFaqList.clear()

        // 1. Akun & Login
        masterFaqList.add(
            FaqItem(
                id = 1,
                kategori = "Akun & Login",
                pertanyaan = "Bagaimana jika saya lupa kata sandi akun mekanik?",
                jawaban = "Gunakan fitur 'Ubah Password' di menu Akun dan klik 'Verifikasi Reset via Email Terdaftar'. Link reset kata sandi akan otomatis dikirim ke email terdaftar Anda."
            )
        )

        // 2. Pesanan Masuk (terima/tolak pesanan)
        masterFaqList.add(
            FaqItem(
                id = 2,
                kategori = "Pesanan Masuk",
                pertanyaan = "Berapa lama batas waktu konfirmasi pesanan masuk?",
                jawaban = "Mekanik diberikan waktu maksimal 5-10 menit untuk meninjau detail pesanan dan menekan 'Terima Pesanan' atau 'Tolak' sebelum pesanan dilihkan ke mekanik lain."
            )
        )

        // 3. Status On Duty / Off Duty
        masterFaqList.add(
            FaqItem(
                id = 3,
                kategori = "Status On Duty / Off Duty",
                pertanyaan = "Bagaimana cara mengubah status aktif bertugas?",
                jawaban = "Di halaman Dashboard Mekanik, geser tombol saklar Status Online / Offline. Saat 'Online', Anda akan otomatis menerima notifikasi pesanan masuk yang sesuai dengan spesialisasi Anda."
            )
        )

        // 4. Navigasi & Lokasi Pelanggan
        masterFaqList.add(
            FaqItem(
                id = 4,
                kategori = "Navigasi & Lokasi Pelanggan",
                pertanyaan = "Bagaimana cara melacak rute menuju lokasi rumah/kos pelanggan?",
                jawaban = "Buka halaman 'Detail Tugas Aktif' ➔ Tekan tombol '🗺 Buka Navigasi di Google Maps'. Aplikasi akan otomatis membuka navigasi rute tercepat menuju patokan pelanggan."
            )
        )

        // 5. Pembayaran & Pendapatan
        masterFaqList.add(
            FaqItem(
                id = 5,
                kategori = "Pembayaran & Pendapatan",
                pertanyaan = "Bagaimana sistem pembayaran hasil perbaikan servis?",
                jawaban = "Pembayaran dilakukan sesuai kesepakatan harga perbaikan dan jenis layanan. Seluruh data transaksi tercatat di menu 'Riwayat Pekerjaan' pada profil mekanik."
            )
        )

        // 6. Kendala Aplikasi
        masterFaqList.add(
            FaqItem(
                id = 6,
                kategori = "Kendala Aplikasi",
                pertanyaan = "Apa yang harus dilakukan jika peta atau fitur GPS tidak memperbarui lokasi?",
                jawaban = "Pastikan izin akses lokasi GPS di HP Anda telah diset ke 'Izinkan Sepanjang Waktu / Presisi'. Jika masih terkendala, gunakan tombol 'Laporkan Masalah' di atas."
            )
        )

        filteredFaqList.clear()
        filteredFaqList.addAll(masterFaqList)
        adapter.notifyDataSetChanged()
    }

    private fun filterFaq(query: String) {
        val q = query.lowercase().trim()
        filteredFaqList.clear()

        if (q.isEmpty()) {
            filteredFaqList.addAll(masterFaqList)
        } else {
            for (item in masterFaqList) {
                if (item.pertanyaan.lowercase().contains(q) ||
                    item.jawaban.lowercase().contains(q) ||
                    item.kategori.lowercase().contains(q)
                ) {
                    filteredFaqList.add(item)
                }
            }
        }

        if (filteredFaqList.isEmpty()) {
            tvEmptyFaq.visibility = View.VISIBLE
        } else {
            tvEmptyFaq.visibility = View.GONE
        }

        adapter.notifyDataSetChanged()
    }

    private fun tampilkanFormLaporkanMasalah() {
        val dialog = BottomSheetDialog(requireContext())
        val dialogView = layoutInflater.inflate(R.layout.dialog_laporkan_masalah, null)
        dialog.setContentView(dialogView)

        val spKategori = dialogView.findViewById<Spinner>(R.id.spKategori)
        val etJudul = dialogView.findViewById<EditText>(R.id.etJudul)
        val etDeskripsi = dialogView.findViewById<EditText>(R.id.etDeskripsi)
        val btnBatal = dialogView.findViewById<View>(R.id.btnBatalReport)
        val btnKirim = dialogView.findViewById<Button>(R.id.btnKirimReport)

        val opsiKategori = listOf(
            "Akun & Login",
            "Pesanan Masuk",
            "Status On Duty / Off Duty",
            "Navigasi & Lokasi Pelanggan",
            "Pembayaran & Pendapatan",
            "Kendala Aplikasi"
        )

        val adapterSpinner = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            opsiKategori
        )
        spKategori.adapter = adapterSpinner

        btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        btnKirim.setOnClickListener {
            val kategori = spKategori.selectedItem?.toString() ?: ""
            val judul = etJudul.text.toString().trim()
            val deskripsi = etDeskripsi.text.toString().trim()

            if (judul.isEmpty()) {
                etJudul.error = "Judul laporan tidak boleh kosong"
                return@setOnClickListener
            }

            if (deskripsi.isEmpty()) {
                etDeskripsi.error = "Deskripsi laporan tidak boleh kosong"
                return@setOnClickListener
            }

            val mechanicId = auth.currentUser?.uid ?: ""
            if (mechanicId.isEmpty()) {
                Toast.makeText(requireContext(), "Sesi akun tidak valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnKirim.isEnabled = false

            val report = HelpReport(
                mechanicId = mechanicId,
                kategori = kategori,
                judul = judul,
                deskripsi = deskripsi,
                status = "Menunggu",
                createdAt = System.currentTimeMillis()
            )

            db.collection("help_reports")
                .add(report)
                .addOnSuccessListener {
                    btnKirim.isEnabled = true
                    dialog.dismiss()
                    Toast.makeText(requireContext(), "Laporan kendala berhasil dikirim", Toast.LENGTH_SHORT).show()

                    findNavController().navigate(R.id.action_pusatBantuanMekanikFragment_to_riwayatLaporanMekanikFragment)
                }
                .addOnFailureListener { e ->
                    btnKirim.isEnabled = true
                    Toast.makeText(requireContext(), "Gagal mengirim laporan: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
        }

        dialog.show()
    }
}
