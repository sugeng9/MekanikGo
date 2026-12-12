
package com.example.mekanikgo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mekanikgo.R
import com.example.mekanikgo.model.PesananMasuk
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

class RiwayatMekanikAdapter :
    RecyclerView.Adapter<RiwayatMekanikAdapter.ViewHolder>() {

    private val listRiwayat = mutableListOf<PesananMasuk>()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    inner class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNama: TextView =
            itemView.findViewById(R.id.tvNama)

        val tvNoTelepon: TextView =
            itemView.findViewById(R.id.tvNoTelepon)

        val imgFotoPelanggan: ImageView =
            itemView.findViewById(R.id.imgFotoPelanggan)

        val tvKodePesanan: TextView =
            itemView.findViewById(R.id.tvKodePesanan)

        val tvWaktuPesanan: TextView =
            itemView.findViewById(R.id.tvWaktuPesanan)

        val tvStatus: TextView =
            itemView.findViewById(R.id.tvStatus)

        val tvStatusSelesai: TextView =
            itemView.findViewById(R.id.tvStatusSelesai)

        val tvLayanan: TextView =
            itemView.findViewById(R.id.tvLayanan)

        val tvKendaraan: TextView =
            itemView.findViewById(R.id.tvKendaraan)

        val tvLokasi: TextView =
            itemView.findViewById(R.id.tvLokasi)

        val tvJam: TextView =
            itemView.findViewById(R.id.tvJam)

        val tvKeluhan: TextView =
            itemView.findViewById(R.id.tvKeluhan)

        val tvCatatan: TextView =
            itemView.findViewById(R.id.tvCatatan)

        val tvTotalBiaya: TextView =
            itemView.findViewById(R.id.tvTotalBiaya)

        val tvMetodePembayaran: TextView =
            itemView.findViewById(R.id.tvMetodePembayaran)

        val tvInfoPembayaran: TextView =
            itemView.findViewById(R.id.tvInfoPembayaranRiwayat)

        val btnKonfirmasiCash: Button =
            itemView.findViewById(R.id.btnKonfirmasiPembayaranCash)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_riwayat_mekanik,
                parent,
                false
            )

        return ViewHolder(view)
    }

    override fun getItemCount(): Int = listRiwayat.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val riwayat = listRiwayat[position]

        val status = riwayat.status.trim().lowercase()

        // HEADER DAN KODE PESANAN
        holder.tvStatus.text = "Riwayat Pesanan"

        holder.tvKodePesanan.text =
            riwayat.kodePesanan.ifEmpty { "-" }

        // WAKTU PESANAN DIBUAT
        holder.tvWaktuPesanan.text =
            if (riwayat.waktuPesanan > 0L) {
                val formatTanggal = SimpleDateFormat(
                    "dd MMM yyyy, HH:mm",
                    Locale("id", "ID")
                )

                formatTanggal.format(Date(riwayat.waktuPesanan))
            } else {
                "Waktu pesanan tidak tersedia"
            }

        // PROFIL PELANGGAN
        holder.tvNama.text =
            riwayat.namaPelanggan.ifEmpty { "-" }

        holder.tvNoTelepon.text =
            riwayat.noTelepon.ifEmpty { "-" }

        Glide.with(holder.itemView.context)
            .load(riwayat.fotoProfil)
            .circleCrop()
            .placeholder(R.drawable.ic_profile)
            .error(R.drawable.ic_profile)
            .into(holder.imgFotoPelanggan)

        // STATUS PESANAN SESUAI FIRESTORE
        when (status) {

            "selesai" -> {
                holder.tvStatusSelesai.text = "SELESAI"
                holder.tvStatusSelesai.setBackgroundResource(
                    R.drawable.bg_status_selesai
                )
            }

            "ditolak" -> {
                holder.tvStatusSelesai.text = "DITOLAK"
                holder.tvStatusSelesai.setBackgroundResource(
                    R.drawable.bg_status_dibatalkan
                )
            }

            "dibatalkan" -> {
                holder.tvStatusSelesai.text = "DIBATALKAN"
                holder.tvStatusSelesai.setBackgroundResource(
                    R.drawable.bg_status_dibatalkan
                )
            }

            else -> {
                holder.tvStatusSelesai.text = status.uppercase()
                holder.tvStatusSelesai.setBackgroundResource(
                    R.drawable.bg_status_dibatalkan
                )
            }
        }

        // DETAIL PESANAN
        holder.tvLayanan.text =
            riwayat.layanan.ifEmpty { "-" }

        holder.tvKendaraan.text =
            listOf(
                riwayat.merekKendaraan,
                riwayat.modelKendaraan,
                riwayat.nomorPolisi
            )
                .filter { it.isNotBlank() }
                .joinToString(" • ")
                .ifEmpty { "-" }

        holder.tvLokasi.text =
            riwayat.lokasi.ifEmpty { "-" }

        holder.tvJam.text =
            riwayat.tanggal.ifEmpty { "-" } +
                    ", " +
                    riwayat.jam.ifEmpty { "-" }

        holder.tvKeluhan.text =
            riwayat.keluhan.ifEmpty { "-" }

        holder.tvCatatan.text =
            riwayat.catatan.ifEmpty { "Tidak ada catatan" }

        // RESET TAMPILAN PEMBAYARAN
        holder.tvTotalBiaya.text = "-"
        holder.tvMetodePembayaran.text = "-"
        holder.tvInfoPembayaran.visibility = View.GONE

        holder.btnKonfirmasiCash.visibility = View.GONE
        holder.btnKonfirmasiCash.setOnClickListener(null)
        holder.btnKonfirmasiCash.isEnabled = true
        holder.btnKonfirmasiCash.text =
            "Konfirmasi Pembayaran Cash"

        // PEMBAYARAN HANYA UNTUK PESANAN SELESAI
        if (status == "selesai" && riwayat.id.isNotBlank()) {
            muatStatusPembayaran(holder, riwayat.id)
        }
    }

    private fun muatStatusPembayaran(
        holder: ViewHolder,
        pesananId: String
    ) {

        db.collection("pesanan")
            .document(pesananId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    return@addOnSuccessListener
                }

                // PASTIKAN HOLDER MASIH MENAMPILKAN PESANAN YANG SAMA
                val posisiSekarang = holder.bindingAdapterPosition

                if (
                    posisiSekarang == RecyclerView.NO_POSITION ||
                    listRiwayat.getOrNull(posisiSekarang)?.id != pesananId
                ) {
                    return@addOnSuccessListener
                }

                // PASTIKAN STATUS PESANAN MASIH SELESAI
                if (
                    document.getString("status")
                        ?.trim()
                        ?.lowercase() != "selesai"
                ) {
                    return@addOnSuccessListener
                }

                // AMBIL BIAYA PERBAIKAN
                val totalBiaya = document.get("totalBiaya")

                val nominal = when (totalBiaya) {
                    is Number -> totalBiaya.toLong()
                    is String -> totalBiaya.toDoubleOrNull()?.toLong()
                    else -> null
                }

                // FORMAT NOMINAL KE RUPIAH
                holder.tvTotalBiaya.text = if (nominal != null) {

                    val simbol =
                        DecimalFormatSymbols(Locale("in", "ID"))

                    val formatRupiah =
                        DecimalFormat("#,##0", simbol)

                    "Rp ${formatRupiah.format(nominal)}"

                } else {
                    "Belum diinput"
                }

                val metode =
                    document.getString("metodePembayaran")
                        .orEmpty()
                        .lowercase()

                val statusBayar =
                    document.getString("statusPembayaran")
                        .orEmpty()
                        .lowercase()

                // TAMPILKAN METODE PEMBAYARAN
                holder.tvMetodePembayaran.text =
                    when (metode) {
                        "cash" -> "CASH"
                        "qris" -> "QRIS"
                        else -> "-"
                    }

                when {

                    // CASH MENUNGGU KONFIRMASI
                    metode == "cash" &&
                            statusBayar == "menunggu_konfirmasi" -> {

                        holder.tvInfoPembayaran.visibility = View.VISIBLE

                        holder.tvInfoPembayaran.text =
                            "Pembayaran Cash: menunggu konfirmasi penerimaan uang."

                        holder.btnKonfirmasiCash.visibility = View.VISIBLE
                        holder.btnKonfirmasiCash.isEnabled = true
                        holder.btnKonfirmasiCash.text =
                            "Konfirmasi Pembayaran Cash"

                        holder.btnKonfirmasiCash.setOnClickListener {
                            tampilkanDialogKonfirmasi(
                                holder,
                                pesananId
                            )
                        }
                    }

                    // PEMBAYARAN SUDAH LUNAS
                    statusBayar == "lunas" -> {

                        holder.tvInfoPembayaran.visibility = View.VISIBLE
                        holder.tvInfoPembayaran.text =
                            "Pembayaran: Lunas"
                    }

                    // QRIS BELUM LUNAS
                    metode == "qris" -> {

                        holder.tvInfoPembayaran.visibility = View.VISIBLE
                        holder.tvInfoPembayaran.text =
                            "Pembayaran QRIS belum lunas."
                    }

                    // METODE BELUM DIPILIH
                    else -> {

                        holder.tvInfoPembayaran.visibility = View.VISIBLE
                        holder.tvInfoPembayaran.text =
                            "Pembayaran belum dipilih pelanggan."
                    }
                }
            }
    }

    private fun tampilkanDialogKonfirmasi(
        holder: ViewHolder,
        pesananId: String
    ) {

        AlertDialog.Builder(holder.itemView.context)
            .setTitle("Konfirmasi Pembayaran Cash")
            .setMessage(
                "Pastikan uang tunai sudah benar-benar diterima dari pelanggan. " +
                        "Setelah dikonfirmasi, status pembayaran akan menjadi Lunas."
            )
            .setPositiveButton("Ya, Uang Diterima") { _, _ ->
                konfirmasiPembayaranCash(holder, pesananId)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun konfirmasiPembayaranCash(
        holder: ViewHolder,
        pesananId: String
    ) {

        val mekanikId = auth.currentUser?.uid

        if (mekanikId.isNullOrBlank()) {

            Toast.makeText(
                holder.itemView.context,
                "Silakan login kembali.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        holder.btnKonfirmasiCash.isEnabled = false
        holder.btnKonfirmasiCash.text = "Memproses..."

        val pesananRef =
            db.collection("pesanan").document(pesananId)

        val pelangganNotifRef =
            db.collection("notifikasi")
                .document("pembayaran_cash_${pesananId}_pelanggan")

        val mekanikNotifRef =
            db.collection("notifikasi")
                .document("pembayaran_cash_${pesananId}_mekanik")

        db.runTransaction { transaction ->

            val snapshot = transaction.get(pesananRef)

            val statusPesanan =
                snapshot.getString("status").orEmpty().lowercase()

            val pemilikMekanik =
                snapshot.getString("mekanikId").orEmpty()

            val metode =
                snapshot.getString("metodePembayaran").orEmpty().lowercase()

            val statusBayar =
                snapshot.getString("statusPembayaran").orEmpty().lowercase()

            if (
                !snapshot.exists() ||
                statusPesanan != "selesai" ||
                pemilikMekanik != mekanikId ||
                metode != "cash" ||
                statusBayar != "menunggu_konfirmasi"
            ) {

                false

            } else {

                val pelangganId =
                    snapshot.getString("userId").orEmpty()

                val waktuSekarang = System.currentTimeMillis()

                // BACA NOTIFIKASI SEBELUM MELAKUKAN PERUBAHAN
                val pelangganNotifSnapshot =
                    if (pelangganId.isNotBlank()) {
                        transaction.get(pelangganNotifRef)
                    } else {
                        null
                    }

                val mekanikNotifSnapshot =
                    transaction.get(mekanikNotifRef)

                // UBAH STATUS PEMBAYARAN MENJADI LUNAS
                transaction.update(
                    pesananRef,
                    mapOf(
                        "statusPembayaran" to "lunas",
                        "waktuPembayaran" to waktuSekarang,
                        "dikonfirmasiOleh" to mekanikId
                    )
                )

                // NOTIFIKASI PELANGGAN
                if (
                    pelangganId.isNotBlank() &&
                    pelangganNotifSnapshot?.exists() == false
                ) {

                    transaction.set(
                        pelangganNotifRef,
                        mapOf(
                            "userId" to pelangganId,
                            "judul" to "Pembayaran Cash Berhasil",
                            "pesan" to
                                    "Pembayaran Cash untuk pesanan $pesananId telah berhasil dikonfirmasi.",
                            "kategori" to "pembayaran",
                            "waktu" to waktuSekarang,
                            "dibaca" to false
                        )
                    )
                }

                // NOTIFIKASI MEKANIK
                if (!mekanikNotifSnapshot.exists()) {

                    transaction.set(
                        mekanikNotifRef,
                        mapOf(
                            "userId" to mekanikId,
                            "judul" to "Pembayaran Cash Diterima",
                            "pesan" to
                                    "Pembayaran Cash untuk pesanan $pesananId dari pelanggan telah berhasil dikonfirmasi.",
                            "kategori" to "pembayaran",
                            "waktu" to waktuSekarang,
                            "dibaca" to false
                        )
                    )
                }

                true
            }

        }.addOnSuccessListener { berhasil ->

            if (berhasil) {

                Toast.makeText(
                    holder.itemView.context,
                    "Pembayaran berhasil dikonfirmasi lunas.",
                    Toast.LENGTH_LONG
                ).show()

                holder.tvMetodePembayaran.text = "CASH"

                holder.btnKonfirmasiCash.visibility = View.GONE

                holder.tvInfoPembayaran.visibility = View.VISIBLE
                holder.tvInfoPembayaran.text = "Pembayaran: Lunas"

            } else {

                Toast.makeText(
                    holder.itemView.context,
                    "Pembayaran tidak dapat dikonfirmasi. Periksa status pesanan dan pembayaran.",
                    Toast.LENGTH_LONG
                ).show()

                muatStatusPembayaran(holder, pesananId)
            }

        }.addOnFailureListener { error ->

            Toast.makeText(
                holder.itemView.context,
                "Gagal mengonfirmasi: ${error.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()

            muatStatusPembayaran(holder, pesananId)
        }
    }

    fun updateData(data: List<PesananMasuk>) {

        listRiwayat.clear()
        listRiwayat.addAll(data)

        notifyDataSetChanged()
    }
}
