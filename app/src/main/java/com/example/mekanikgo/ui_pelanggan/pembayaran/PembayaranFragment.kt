package com.example.mekanikgo.ui_pelanggan.pembayaran

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.example.mekanikgo.data.remote.qris.QrisWorkerApi
import com.example.mekanikgo.util.QrisQrCodeGenerator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PembayaranFragment : Fragment(R.layout.fragment_pembayaran) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var tvKodePesanan: TextView
    private lateinit var tvNamaBengkel: TextView
    private lateinit var tvTotalPembayaran: TextView
    private lateinit var tvMetodePembayaran: TextView
    private lateinit var tvTanggalPembayaran: TextView
    private lateinit var tvStatusPembayaran: TextView
    private lateinit var rgMetodePembayaran: RadioGroup

    private lateinit var btnBayarSekarang: Button
    private lateinit var tvLabelStatusPembayaran: TextView

    private lateinit var tvJudulMetodePembayaran: TextView
    private lateinit var cardMetodePembayaran: CardView
    private lateinit var tvInfoMetodePembayaran: TextView

    private lateinit var cardAreaQris: CardView
    private lateinit var imgKodeQris: ImageView
    private lateinit var tvInstruksiQris: TextView
    private lateinit var btnCekStatusQris: Button
    private lateinit var btnBagikanUrlQrisDemo: Button
    private lateinit var btnGantiMetodePembayaran: Button

    private var pesananId: String = ""
    private var totalBiaya: Long = 0L
    private var statusPesanan: String = ""
    private var statusPembayaran: String = ""
    private var metodePembayaran: String = ""
    private var sedangMemproses = false
    private var qrisUrl: String = ""
    private var qrGenerateJob: Job? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvKodePesanan = view.findViewById(R.id.tvKodePesananPembayaran)
        tvNamaBengkel = view.findViewById(R.id.tvNamaBengkelPembayaran)
        tvTotalPembayaran = view.findViewById(R.id.tvTotalPembayaran)
        tvMetodePembayaran = view.findViewById(R.id.tvMetodePembayaran)

        tvTanggalPembayaran =
            view.findViewById(R.id.tvTanggalPembayaran)

        tvStatusPembayaran = view.findViewById(R.id.tvStatusPembayaran)
        rgMetodePembayaran = view.findViewById(R.id.rgMetodePembayaran)
        btnBayarSekarang = view.findViewById(R.id.btnBayarSekarang)

        tvLabelStatusPembayaran =
            view.findViewById(R.id.tvLabelStatusPembayaran)

        tvJudulMetodePembayaran =
            view.findViewById(R.id.tvJudulMetodePembayaran)

        cardMetodePembayaran =
            view.findViewById(R.id.cardMetodePembayaran)

        tvInfoMetodePembayaran =
            view.findViewById(R.id.tvInfoMetodePembayaran)

        cardAreaQris = view.findViewById(R.id.cardAreaQris)
        imgKodeQris = view.findViewById(R.id.imgKodeQris)
        tvInstruksiQris = view.findViewById(R.id.tvInstruksiQris)
        btnCekStatusQris = view.findViewById(R.id.btnCekStatusQris)

        btnBagikanUrlQrisDemo =
            view.findViewById(R.id.btnBagikanUrlQrisDemo)

        btnGantiMetodePembayaran =
            view.findViewById(R.id.btnGantiMetodePembayaran)

        view.findViewById<ImageView>(R.id.btnBackPembayaran)
            .setOnClickListener {
                findNavController().popBackStack()
            }

        pesananId = arguments?.getString("pesananId").orEmpty()

        if (pesananId.isBlank()) {
            Toast.makeText(
                requireContext(),
                "Data pesanan tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()

            findNavController().popBackStack()
            return
        }

        btnBayarSekarang.setOnClickListener {
            prosesPembayaran()
        }

        btnCekStatusQris.setOnClickListener {
            cekStatusQris()
        }

        btnBagikanUrlQrisDemo.setOnClickListener {
            bagikanUrlQrisDemo()
        }

        btnGantiMetodePembayaran.setOnClickListener {
            gantiMetodePembayaran()
        }

        loadDetailPembayaran()
    }

    override fun onDestroyView() {
        qrGenerateJob?.cancel()
        qrGenerateJob = null
        super.onDestroyView()
    }

    // Mengatur tampilan pilihan metode.
    private fun aturVisibilitasMetodePembayaran(tampilkan: Boolean) {
        val visibility =
            if (tampilkan) View.VISIBLE else View.GONE

        tvJudulMetodePembayaran.visibility = visibility
        cardMetodePembayaran.visibility = visibility
        tvInfoMetodePembayaran.visibility = View.VISIBLE

        if (!tampilkan) {
            rgMetodePembayaran.clearCheck()
        }
    }

    // Mengubah isi informasi sesuai metode pembayaran.
    private fun aturInformasiPembayaran(metode: String) {
        tvInfoMetodePembayaran.text = when (metode) {
            "cash" -> {
                "Pembayaran Cash akan dikonfirmasi oleh mekanik setelah uang diterima."
            }

            "qris" -> {
                "Pembayaran QRIS dilakukan dengan memindai kode QR yang tersedia di bawah ini menggunakan aplikasi pembayaran yang mendukung QRIS."
            }

            else -> {
                "Pembayaran Cash akan dikonfirmasi oleh mekanik setelah uang diterima. Pembayaran QRIS dilakukan dengan memindai kode QR."
            }
        }
    }

    // Mengatur posisi tombol ganti metode.
    private fun aturPosisiTombolGantiMetode(metode: String) {
        val parent = btnGantiMetodePembayaran.parent as? LinearLayout
            ?: return

        parent.removeView(btnGantiMetodePembayaran)

        val posisiLabel = parent.indexOfChild(tvLabelStatusPembayaran)

        if (posisiLabel >= 0) {
            parent.addView(
                btnGantiMetodePembayaran,
                posisiLabel + 1
            )
        }
    }

    private fun tampilkanLabelStatus(teks: String) {
        tvLabelStatusPembayaran.text = teks
        tvLabelStatusPembayaran.visibility = View.VISIBLE
        btnBayarSekarang.visibility = View.GONE
    }

    private fun sembunyikanLabelStatus() {
        tvLabelStatusPembayaran.visibility = View.GONE
    }

    // Menampilkan tanggal pembayaran ketika status sudah lunas.
    private fun tampilkanTanggalPembayaran(waktuPembayaran: Long) {
        if (statusPembayaran == "lunas" && waktuPembayaran > 0L) {
            val formatTanggal = SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                Locale("id", "ID")
            )

            tvTanggalPembayaran.text =
                "Dibayar pada: ${formatTanggal.format(Date(waktuPembayaran))}"

            tvTanggalPembayaran.visibility = View.VISIBLE
        } else {
            tvTanggalPembayaran.text = ""
            tvTanggalPembayaran.visibility = View.GONE
        }
    }

    private fun loadDetailPembayaran() {
        db.collection("pesanan")
            .document(pesananId)
            .get()
            .addOnSuccessListener { doc ->
                if (!isAdded) return@addOnSuccessListener

                if (!doc.exists()) {
                    Toast.makeText(
                        requireContext(),
                        "Pesanan tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()

                    findNavController().popBackStack()
                    return@addOnSuccessListener
                }

                val uidLogin = auth.currentUser?.uid.orEmpty()
                val pemilikPesanan = doc.getString("userId").orEmpty()

                if (uidLogin.isBlank() || uidLogin != pemilikPesanan) {
                    Toast.makeText(
                        requireContext(),
                        "Anda tidak memiliki akses ke pesanan ini",
                        Toast.LENGTH_LONG
                    ).show()

                    findNavController().popBackStack()
                    return@addOnSuccessListener
                }

                btnGantiMetodePembayaran.visibility = View.GONE
                sembunyikanLabelStatus()

                statusPesanan =
                    doc.getString("status").orEmpty().lowercase()

                statusPembayaran =
                    doc.getString("statusPembayaran").orEmpty().lowercase()

                metodePembayaran =
                    doc.getString("metodePembayaran").orEmpty().lowercase()

                // Membaca waktu pembayaran dari Firestore.
                val waktuPembayaran =
                    doc.getLong("waktuPembayaran")
                        ?: doc.getDouble("waktuPembayaran")?.toLong()
                        ?: 0L

                // Tanggal hanya tampil jika pembayaran sudah lunas.
                tampilkanTanggalPembayaran(waktuPembayaran)

                val kodePesanan =
                    doc.getString("kodePesanan").orEmpty()

                val namaBengkel =
                    doc.getString("namaBengkel").orEmpty()

                val biayaLong = doc.getLong("totalBiaya")
                val biayaDouble = doc.getDouble("totalBiaya")

                totalBiaya =
                    biayaLong ?: biayaDouble?.toLong() ?: 0L

                tvKodePesanan.text =
                    if (kodePesanan.isBlank()) "-" else kodePesanan

                tvNamaBengkel.text =
                    if (namaBengkel.isBlank()) "-" else namaBengkel

                tvTotalPembayaran.text = formatRupiah(totalBiaya)

                tvMetodePembayaran.text = when (metodePembayaran) {
                    "qris" -> "QRIS"
                    "cash" -> "Cash (Tunai)"
                    else -> "Belum dipilih"
                }

                // Pembayaran hanya tersedia setelah pesanan selesai.
                if (statusPesanan != "selesai") {
                    qrGenerateJob?.cancel()
                    aturVisibilitasMetodePembayaran(false)
                    aturInformasiPembayaran("")
                    cardAreaQris.visibility = View.GONE
                    btnBagikanUrlQrisDemo.visibility = View.GONE
                    btnGantiMetodePembayaran.visibility = View.GONE
                    sembunyikanLabelStatus()

                    tvStatusPembayaran.text =
                        "Pembayaran hanya tersedia setelah pesanan selesai."

                    btnBayarSekarang.visibility = View.VISIBLE
                    btnBayarSekarang.isEnabled = false
                    return@addOnSuccessListener
                }

                // Total biaya belum tersedia.
                if (totalBiaya <= 0L) {
                    qrGenerateJob?.cancel()
                    aturVisibilitasMetodePembayaran(false)
                    aturInformasiPembayaran("")
                    cardAreaQris.visibility = View.GONE
                    btnBagikanUrlQrisDemo.visibility = View.GONE
                    btnGantiMetodePembayaran.visibility = View.GONE
                    sembunyikanLabelStatus()

                    tvStatusPembayaran.text =
                        "Total biaya belum tersedia dari mekanik."

                    btnBayarSekarang.visibility = View.VISIBLE
                    btnBayarSekarang.isEnabled = false
                    return@addOnSuccessListener
                }

                when {
                    // PEMBAYARAN SUDAH LUNAS
                    statusPembayaran == "lunas" -> {
                        qrGenerateJob?.cancel()
                        aturVisibilitasMetodePembayaran(false)
                        aturInformasiPembayaran(metodePembayaran)

                        cardAreaQris.visibility = View.GONE
                        btnBagikanUrlQrisDemo.visibility = View.GONE
                        btnGantiMetodePembayaran.visibility = View.GONE
                        sembunyikanLabelStatus()

                        tvStatusPembayaran.text =
                            "Pembayaran sudah lunas."

                        btnBayarSekarang.visibility = View.VISIBLE
                        btnBayarSekarang.text = "Sudah Lunas"
                        btnBayarSekarang.isEnabled = false
                    }

                    // CASH MENUNGGU KONFIRMASI
                    statusPembayaran == "menunggu_konfirmasi" &&
                            metodePembayaran == "cash" -> {

                        qrGenerateJob?.cancel()
                        aturVisibilitasMetodePembayaran(false)
                        aturInformasiPembayaran("cash")

                        cardAreaQris.visibility = View.GONE
                        btnBagikanUrlQrisDemo.visibility = View.GONE

                        tvStatusPembayaran.text =
                            "Menunggu mekanik mengonfirmasi penerimaan uang Cash."

                        tampilkanLabelStatus("Menunggu Konfirmasi")

                        aturPosisiTombolGantiMetode("cash")
                        btnGantiMetodePembayaran.visibility = View.VISIBLE
                    }

                    // QRIS MENUNGGU PEMBAYARAN
                    statusPembayaran == "pending" &&
                            metodePembayaran == "qris" -> {

                        aturVisibilitasMetodePembayaran(false)
                        aturInformasiPembayaran("qris")

                        cardAreaQris.visibility = View.GONE

                        rgMetodePembayaran.check(R.id.rbQris)

                        val qrString =
                            doc.getString("qrString").orEmpty()

                        qrisUrl =
                            doc.getString("qrisUrl").orEmpty()

                        btnBagikanUrlQrisDemo.visibility =
                            if (qrisUrl.isNotBlank()) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }

                        tampilkanQris(qrString)

                        tvStatusPembayaran.text =
                            "QRIS sudah dibuat. Silakan selesaikan pembayaran."

                        tampilkanLabelStatus("QRIS Sudah Dibuat")

                        aturPosisiTombolGantiMetode("qris")
                        btnGantiMetodePembayaran.visibility = View.VISIBLE
                    }

                    // BELUM MEMILIH METODE PEMBAYARAN
                    else -> {
                        qrGenerateJob?.cancel()
                        aturVisibilitasMetodePembayaran(true)
                        aturInformasiPembayaran("")

                        cardAreaQris.visibility = View.GONE
                        btnBagikanUrlQrisDemo.visibility = View.GONE
                        btnGantiMetodePembayaran.visibility = View.GONE
                        sembunyikanLabelStatus()

                        btnBayarSekarang.visibility = View.VISIBLE
                        btnBayarSekarang.text = "Bayar Sekarang"
                        btnBayarSekarang.isEnabled = true

                        tvStatusPembayaran.text =
                            if (statusPembayaran == "kedaluwarsa") {
                                "QRIS sebelumnya sudah kedaluwarsa. Silakan buat pembayaran baru."
                            } else {
                                "Silakan pilih metode pembayaran."
                            }
                    }
                }
            }
            .addOnFailureListener {
                if (!isAdded) return@addOnFailureListener

                tvStatusPembayaran.text =
                    "Gagal memuat data pembayaran. Periksa koneksi internet."

                btnBayarSekarang.isEnabled = false
            }
    }

    private fun prosesPembayaran() {
        if (sedangMemproses) return

        if (statusPesanan != "selesai") {
            Toast.makeText(
                requireContext(),
                "Pesanan belum selesai",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (totalBiaya <= 0L) {
            Toast.makeText(
                requireContext(),
                "Total biaya belum tersedia",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (statusPembayaran == "lunas") {
            loadDetailPembayaran()
            return
        }

        when (rgMetodePembayaran.checkedRadioButtonId) {
            R.id.rbCash -> simpanPilihanCash()
            R.id.rbQris -> buatPembayaranQris()

            else -> {
                Toast.makeText(
                    requireContext(),
                    "Pilih metode pembayaran terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun buatPembayaranQris() {
        if (sedangMemproses) return

        if (statusPembayaran == "lunas") {
            loadDetailPembayaran()
            return
        }

        sedangMemproses = true

        btnBayarSekarang.isEnabled = false
        btnBayarSekarang.text = "Membuat QRIS..."

        tvStatusPembayaran.text =
            "Sedang menghubungkan ke server pembayaran QRIS..."

        QrisWorkerApi.createQris(pesananId) { result ->
            if (!isAdded) return@createQris

            sedangMemproses = false

            result.onSuccess { response ->

                if (!response.success) {
                    btnBayarSekarang.isEnabled = true
                    btnBayarSekarang.text = "Bayar Sekarang"

                    tvStatusPembayaran.text =
                        response.message ?: "Gagal membuat QRIS."

                    return@onSuccess
                }

                statusPembayaran = "pending"
                metodePembayaran = "qris"

                tvMetodePembayaran.text = "QRIS"

                aturVisibilitasMetodePembayaran(false)
                aturInformasiPembayaran("qris")

                val qrString = response.qrString.orEmpty()
                qrisUrl = response.qrUrl.orEmpty()

                btnBagikanUrlQrisDemo.visibility =
                    if (qrisUrl.isNotBlank()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

                if (qrString.isBlank()) {
                    cardAreaQris.visibility = View.VISIBLE

                    imgKodeQris.setImageDrawable(null)

                    tvInstruksiQris.text =
                        "Data QR belum tersedia. Gunakan tombol cek status atau muat ulang halaman."

                    tvStatusPembayaran.text =
                        "Transaksi berhasil dibuat, tetapi data QR belum diterima. Silakan cek status pembayaran."

                    tampilkanLabelStatus("QRIS Sudah Dibuat")

                    aturPosisiTombolGantiMetode("qris")
                    btnGantiMetodePembayaran.visibility = View.VISIBLE

                    return@onSuccess
                }

                tampilkanQris(qrString)

                tvStatusPembayaran.text =
                    "QRIS berhasil dibuat. Silakan lakukan pembayaran."

                tampilkanLabelStatus("QRIS Sudah Dibuat")

                aturPosisiTombolGantiMetode("qris")
                btnGantiMetodePembayaran.visibility = View.VISIBLE

                Toast.makeText(
                    requireContext(),
                    "QRIS berhasil dibuat",
                    Toast.LENGTH_LONG
                ).show()
            }

            result.onFailure { error ->
                btnBayarSekarang.visibility = View.VISIBLE
                btnBayarSekarang.isEnabled = true
                btnBayarSekarang.text = "Bayar Sekarang"

                tvStatusPembayaran.text =
                    error.localizedMessage ?: "Gagal membuat QRIS."

                Toast.makeText(
                    requireContext(),
                    "Gagal membuat QRIS: ${error.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun tampilkanQris(qrString: String) {
        if (!isAdded || view == null) return

        qrGenerateJob?.cancel()
        cardAreaQris.visibility = View.VISIBLE

        if (qrString.isBlank()) {
            imgKodeQris.setImageDrawable(null)

            tvInstruksiQris.text =
                "Kode QR belum tersedia. Silakan periksa status pembayaran."

            return
        }

        imgKodeQris.setImageDrawable(null)
        tvInstruksiQris.text = "Sedang menyiapkan kode QR..."

        qrGenerateJob = viewLifecycleOwner.lifecycleScope.launch {
            try {
                val bitmap = withContext(Dispatchers.Default) {
                    QrisQrCodeGenerator.generateBitmap(
                        qrString = qrString,
                        size = QrisQrCodeGenerator.DEFAULT_SIZE
                    )
                }

                if (!isAdded || view == null || cardAreaQris.visibility != View.VISIBLE) {
                    return@launch
                }

                imgKodeQris.setImageBitmap(bitmap)

                tvInstruksiQris.text =
                    "Pengujian QRIS ini menggunakan Midtrans Sandbox. Untuk simulasi, bagikan URL QRIS ke laptop lalu buka melalui Midtrans Sandbox Simulator. Jangan gunakan saldo sungguhan."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isAdded || view == null) return@launch

                imgKodeQris.setImageDrawable(null)

                tvInstruksiQris.text =
                    "Kode QR gagal ditampilkan: ${e.localizedMessage}"

                Toast.makeText(
                    requireContext(),
                    "Gagal menampilkan kode QR",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun bagikanUrlQrisDemo() {
        if (qrisUrl.isBlank()) {
            Toast.makeText(
                requireContext(),
                "URL QRIS belum tersedia. Silakan muat ulang data pembayaran.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, qrisUrl)
            }

            startActivity(
                Intent.createChooser(intent, "Bagikan URL QRIS Sandbox")
            )
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Tidak dapat membuka menu berbagi: ${e.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun cekStatusQris() {
        if (sedangMemproses) return

        sedangMemproses = true

        btnCekStatusQris.isEnabled = false
        btnCekStatusQris.text = "Memeriksa..."

        tvStatusPembayaran.text =
            "Sedang memeriksa status transaksi QRIS..."

        QrisWorkerApi.checkStatus(pesananId) { result ->
            if (!isAdded) return@checkStatus

            sedangMemproses = false

            btnCekStatusQris.isEnabled = true
            btnCekStatusQris.text = "Cek Status Pembayaran"

            result.onSuccess { response ->

                val status = response.statusPembayaran
                    ?.lowercase()
                    .orEmpty()

                when (status) {

                    // QRIS SUDAH LUNAS
                    "lunas" -> {
                        qrGenerateJob?.cancel()
                        statusPembayaran = "lunas"

                        btnGantiMetodePembayaran.visibility = View.GONE
                        sembunyikanLabelStatus()

                        aturVisibilitasMetodePembayaran(false)

                        cardAreaQris.visibility = View.GONE
                        btnBagikanUrlQrisDemo.visibility = View.GONE

                        tvStatusPembayaran.text =
                            "Pembayaran QRIS berhasil dan sudah lunas."

                        btnBayarSekarang.visibility = View.VISIBLE
                        btnBayarSekarang.text = "Sudah Lunas"
                        btnBayarSekarang.isEnabled = false

                        Toast.makeText(
                            requireContext(),
                            "Pembayaran berhasil diterima!",
                            Toast.LENGTH_LONG
                        ).show()

                        // Muat ulang data agar waktuPembayaran dari Firestore tampil.
                        loadDetailPembayaran()
                    }

                    // QRIS KEDALUWARSA
                    "kedaluwarsa", "expire" -> {
                        qrGenerateJob?.cancel()
                        statusPembayaran = "kedaluwarsa"

                        btnGantiMetodePembayaran.visibility = View.GONE
                        sembunyikanLabelStatus()

                        aturVisibilitasMetodePembayaran(true)
                        aturInformasiPembayaran("")

                        cardAreaQris.visibility = View.GONE
                        btnBagikanUrlQrisDemo.visibility = View.GONE

                        tvStatusPembayaran.text =
                            "QRIS sudah kedaluwarsa. Silakan buat pembayaran baru."

                        btnBayarSekarang.visibility = View.VISIBLE
                        btnBayarSekarang.text = "Bayar Sekarang"
                        btnBayarSekarang.isEnabled = true

                        Toast.makeText(
                            requireContext(),
                            "QRIS sudah kedaluwarsa",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    // QRIS MASIH MENUNGGU PEMBAYARAN
                    "pending" -> {
                        statusPembayaran = "pending"

                        aturInformasiPembayaran("qris")

                        tampilkanLabelStatus("QRIS Sudah Dibuat")

                        aturPosisiTombolGantiMetode("qris")
                        btnGantiMetodePembayaran.visibility = View.VISIBLE

                        tvStatusPembayaran.text =
                            "Pembayaran belum diterima. Silakan selesaikan pemindaian QRIS."

                        Toast.makeText(
                            requireContext(),
                            "Pembayaran masih menunggu",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    else -> {
                        tvStatusPembayaran.text =
                            response.message
                                ?: "Status pembayaran belum dapat dipastikan."
                    }
                }
            }

            result.onFailure { error ->
                tvStatusPembayaran.text =
                    "Gagal memeriksa pembayaran: ${error.localizedMessage}"

                Toast.makeText(
                    requireContext(),
                    "Gagal memeriksa status QRIS",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun simpanPilihanCash() {
        val uidLogin = auth.currentUser?.uid.orEmpty()

        if (uidLogin.isBlank()) {
            Toast.makeText(
                requireContext(),
                "Silakan login kembali",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        sedangMemproses = true
        btnBayarSekarang.isEnabled = false

        db.collection("pesanan")
            .document(pesananId)
            .get()
            .addOnSuccessListener { doc ->
                if (!isAdded) return@addOnSuccessListener

                if (!doc.exists() || doc.getString("userId") != uidLogin) {
                    sedangMemproses = false
                    btnBayarSekarang.isEnabled = true

                    Toast.makeText(
                        requireContext(),
                        "Data pesanan tidak valid",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@addOnSuccessListener
                }

                val statusTerbaru =
                    doc.getString("status").orEmpty().lowercase()

                val statusBayarTerbaru =
                    doc.getString("statusPembayaran").orEmpty().lowercase()

                if (statusTerbaru != "selesai") {
                    sedangMemproses = false

                    Toast.makeText(
                        requireContext(),
                        "Pesanan belum selesai",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadDetailPembayaran()
                    return@addOnSuccessListener
                }

                if (statusBayarTerbaru == "lunas") {
                    sedangMemproses = false
                    loadDetailPembayaran()
                    return@addOnSuccessListener
                }

                if (statusBayarTerbaru == "menunggu_konfirmasi") {
                    sedangMemproses = false
                    loadDetailPembayaran()
                    return@addOnSuccessListener
                }

                if (statusBayarTerbaru == "pending") {
                    sedangMemproses = false

                    Toast.makeText(
                        requireContext(),
                        "Masih ada transaksi QRIS yang menunggu pembayaran.",
                        Toast.LENGTH_LONG
                    ).show()

                    loadDetailPembayaran()
                    return@addOnSuccessListener
                }

                val dataPembayaran = hashMapOf<String, Any>(
                    "metodePembayaran" to "cash",
                    "statusPembayaran" to "menunggu_konfirmasi",
                    "waktuPilihPembayaran" to System.currentTimeMillis()
                )

                db.collection("pesanan")
                    .document(pesananId)
                    .update(dataPembayaran)
                    .addOnSuccessListener {
                        if (!isAdded) return@addOnSuccessListener

                        sedangMemproses = false

                        statusPembayaran = "menunggu_konfirmasi"
                        metodePembayaran = "cash"

                        tvMetodePembayaran.text = "Cash (Tunai)"

                        aturVisibilitasMetodePembayaran(false)
                        aturInformasiPembayaran("cash")

                        cardAreaQris.visibility = View.GONE
                        btnBagikanUrlQrisDemo.visibility = View.GONE

                        tvStatusPembayaran.text =
                            "Pilihan Cash tersimpan. Silakan berikan uang kepada mekanik dan tunggu konfirmasi penerimaan."

                        tampilkanLabelStatus("Menunggu Konfirmasi")

                        aturPosisiTombolGantiMetode("cash")
                        btnGantiMetodePembayaran.visibility = View.VISIBLE

                        Toast.makeText(
                            requireContext(),
                            "Pilihan Cash berhasil disimpan",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    .addOnFailureListener {
                        if (!isAdded) return@addOnFailureListener

                        sedangMemproses = false
                        btnBayarSekarang.isEnabled = true

                        Toast.makeText(
                            requireContext(),
                            "Gagal menyimpan pembayaran: ${it.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .addOnFailureListener {
                if (!isAdded) return@addOnFailureListener

                sedangMemproses = false
                btnBayarSekarang.isEnabled = true

                Toast.makeText(
                    requireContext(),
                    "Gagal memeriksa pesanan",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun gantiMetodePembayaran() {
        if (sedangMemproses) return

        if (statusPembayaran == "lunas") {
            loadDetailPembayaran()
            return
        }

        val bolehGanti =
            (statusPembayaran == "menunggu_konfirmasi" &&
                    metodePembayaran == "cash") ||
                    (statusPembayaran == "pending" &&
                            metodePembayaran == "qris")

        if (!bolehGanti) {
            Toast.makeText(
                requireContext(),
                "Metode pembayaran tidak dapat diganti pada status ini.",
                Toast.LENGTH_LONG
            ).show()

            loadDetailPembayaran()
            return
        }

        sedangMemproses = true

        btnGantiMetodePembayaran.isEnabled = false
        btnGantiMetodePembayaran.text = "Memproses..."

        btnBayarSekarang.isEnabled = false

        tvStatusPembayaran.text =
            "Sedang membatalkan pilihan metode pembayaran sebelumnya..."

        QrisWorkerApi.switchPaymentMethod(pesananId) { result ->
            if (!isAdded) return@switchPaymentMethod

            sedangMemproses = false

            result.onSuccess { response ->

                if (!response.success) {
                    btnGantiMetodePembayaran.isEnabled = true
                    btnGantiMetodePembayaran.text =
                        "Ganti Metode Pembayaran"

                    loadDetailPembayaran()
                    return@onSuccess
                }

                qrGenerateJob?.cancel()

                statusPembayaran = "belum_dibayar"
                metodePembayaran = ""
                qrisUrl = ""

                btnGantiMetodePembayaran.visibility = View.GONE
                btnGantiMetodePembayaran.isEnabled = true
                btnGantiMetodePembayaran.text =
                    "Ganti Metode Pembayaran"

                cardAreaQris.visibility = View.GONE
                btnBagikanUrlQrisDemo.visibility = View.GONE

                imgKodeQris.setImageDrawable(null)

                aturVisibilitasMetodePembayaran(true)
                aturInformasiPembayaran("")
                sembunyikanLabelStatus()

                btnBayarSekarang.visibility = View.VISIBLE
                btnBayarSekarang.text = "Bayar Sekarang"
                btnBayarSekarang.isEnabled = true

                tvMetodePembayaran.text = "Belum dipilih"

                tvStatusPembayaran.text =
                    "Silakan pilih metode pembayaran yang baru."

                Toast.makeText(
                    requireContext(),
                    "Metode pembayaran sebelumnya berhasil dibatalkan.",
                    Toast.LENGTH_LONG
                ).show()

                loadDetailPembayaran()
            }

            result.onFailure { error ->
                btnGantiMetodePembayaran.isEnabled = true
                btnGantiMetodePembayaran.text =
                    "Ganti Metode Pembayaran"

                btnBayarSekarang.isEnabled = false

                tvStatusPembayaran.text =
                    error.localizedMessage
                        ?: "Gagal mengganti metode pembayaran."

                Toast.makeText(
                    requireContext(),
                    "Gagal mengganti metode pembayaran: ${error.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()

                loadDetailPembayaran()
            }
        }
    }

    private fun formatRupiah(nominal: Long): String {
        val format =
            NumberFormat.getCurrencyInstance(Locale("in", "ID"))

        format.maximumFractionDigits = 0
        format.minimumFractionDigits = 0

        return format.format(nominal)
    }
}