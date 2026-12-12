
package com.example.mekanikgo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.model.Pesanan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderAdapter(
    private var listPesanan: List<Pesanan>,
    private val onClick: (Pesanan) -> Unit,
    private val onRatingClick: (Pesanan) -> Unit = {},
    private val onBayarClick: (Pesanan) -> Unit = {}
) : RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    private var pesananSudahDinilai: Set<String> = emptySet()

    inner class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvStatus: TextView =
            itemView.findViewById(R.id.tvStatus)

        val tvKodePesanan: TextView =
            itemView.findViewById(R.id.tvKodePesanan)

        val tvWaktuPesanan: TextView =
            itemView.findViewById(R.id.tvWaktuPesanan)

        val imgBengkel: ImageView =
            itemView.findViewById(R.id.imgBengkel)

        val tvNamaBengkel: TextView =
            itemView.findViewById(R.id.tvNamaBengkel)

        val tvJamOperasional: TextView =
            itemView.findViewById(R.id.tvJamOperasional)

        val tvAlamatBengkel: TextView =
            itemView.findViewById(R.id.tvAlamatBengkel)

        val tvJadwal: TextView =
            itemView.findViewById(R.id.tvJadwal)

        val tvLayanan: TextView =
            itemView.findViewById(R.id.tvLayanan)

        val tvKendaraan: TextView =
            itemView.findViewById(R.id.tvKendaraan)

        val tvKeluhan: TextView =
            itemView.findViewById(R.id.tvKeluhan)

        val tvLokasi: TextView =
            itemView.findViewById(R.id.tvLokasi)

        val tvInfoStatus: TextView =
            itemView.findViewById(R.id.tvInfoStatus)

        val layoutActionButtons: LinearLayout =
            itemView.findViewById(R.id.layoutActionButtons)

        val btnBeriRating: Button =
            itemView.findViewById(R.id.btnBeriRating)

        val btnBayarSekarang: Button =
            itemView.findViewById(R.id.btnBayarSekarang)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_order_card,
                parent,
                false
            )

        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listPesanan.size
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val pesanan = listPesanan[position]

        // STATUS DAN KODE PESANAN
        holder.tvStatus.text =
            pesanan.status.replaceFirstChar {
                it.uppercase()
            }

        holder.tvKodePesanan.text =
            pesanan.kodePesanan

        // WAKTU PESANAN DIBUAT
        holder.tvWaktuPesanan.text =
            if (pesanan.waktuPesanan > 0L) {
                val formatTanggal = SimpleDateFormat(
                    "dd MMM yyyy, HH:mm",
                    Locale("id", "ID")
                )

                formatTanggal.format(
                    Date(pesanan.waktuPesanan)
                )
            } else {
                "Waktu pesanan tidak tersedia"
            }

        // INFORMASI BENGKEL
        holder.tvNamaBengkel.text =
            pesanan.namaBengkel

        holder.tvJamOperasional.text =
            "${pesanan.jamBuka} - ${pesanan.jamTutup}"

        holder.tvAlamatBengkel.text =
            pesanan.alamatBengkel

        // DETAIL PESANAN
        holder.tvJadwal.text =
            "${pesanan.tanggal}, ${pesanan.jam}"

        holder.tvLayanan.text =
            pesanan.layanan

        holder.tvKendaraan.text =
            "${pesanan.merekKendaraan} ${pesanan.modelKendaraan} • ${pesanan.nomorPolisi}"

        holder.tvKeluhan.text =
            pesanan.keluhan

        holder.tvLokasi.text =
            pesanan.lokasi

        // INFO STATUS
        holder.tvInfoStatus.text =
            when (pesanan.status.lowercase()) {

                "menunggu" ->
                    "Menunggu konfirmasi dari bengkel"

                "diproses" ->
                    "Mekanik sedang memproses pesanan Anda"

                "selesai" ->
                    "Pesanan telah selesai"

                "dibatalkan" ->
                    "Pesanan dibatalkan"

                else ->
                    "-"
            }

        // KONDISI PESANAN DAN PEMBAYARAN
        val pesananSelesai =
            pesanan.status.equals(
                "selesai",
                ignoreCase = true
            )

        val pembayaranLunas =
            pesanan.statusPembayaran.equals(
                "lunas",
                ignoreCase = true
            )

        val tampilkanTombolBayar =
            pesananSelesai && !pembayaranLunas

        // AREA TOMBOL
        holder.layoutActionButtons.visibility =
            if (pesananSelesai) View.VISIBLE else View.GONE

        // TOMBOL RATING
        if (pesananSelesai) {

            holder.btnBeriRating.visibility =
                View.VISIBLE

            val sudahDinilai =
                pesananSudahDinilai.contains(
                    pesanan.documentId
                )

            holder.btnBeriRating.text =
                if (sudahDinilai) {
                    "Lihat Penilaian"
                } else {
                    "Beri Rating"
                }

            holder.btnBeriRating.setOnClickListener {
                onRatingClick(pesanan)
            }

        } else {

            holder.btnBeriRating.visibility =
                View.GONE

            holder.btnBeriRating.setOnClickListener(null)
        }

        // TOMBOL BAYAR SEKARANG
        if (tampilkanTombolBayar) {

            holder.btnBayarSekarang.visibility =
                View.VISIBLE

            holder.btnBayarSekarang.text =
                "Bayar Sekarang"

            holder.btnBayarSekarang.setOnClickListener {
                onBayarClick(pesanan)
            }

        } else {

            holder.btnBayarSekarang.visibility =
                View.GONE

            holder.btnBayarSekarang.setOnClickListener(null)
        }

        // JARAK ANTAR TOMBOL
        val jarakTombol =
            (4 * holder.itemView.resources.displayMetrics.density).toInt()

        val paramsRating =
            holder.btnBeriRating.layoutParams as LinearLayout.LayoutParams

        val paramsBayar =
            holder.btnBayarSekarang.layoutParams as LinearLayout.LayoutParams

        if (tampilkanTombolBayar) {

            paramsRating.marginEnd = jarakTombol
            paramsBayar.marginStart = jarakTombol

        } else {

            paramsRating.marginEnd = 0
            paramsBayar.marginStart = 0
        }

        holder.btnBeriRating.layoutParams = paramsRating
        holder.btnBayarSekarang.layoutParams = paramsBayar

        // FOTO BENGKEL
        val imageRes =
            when (pesanan.fotoBengkel) {

                "prima_jaya" ->
                    R.drawable.bengkel_prima

                "gala_auto" ->
                    R.drawable.bengkel_gala

                "rezeki_motor" ->
                    R.drawable.bengkel_rezeki

                else ->
                    R.drawable.ic_launcher_background
            }

        holder.imgBengkel.setImageResource(imageRes)

        // KLIK CARD
        holder.itemView.setOnClickListener {
            onClick(pesanan)
        }
    }

    // UPDATE DATA PESANAN
    fun updateData(data: List<Pesanan>) {

        listPesanan = data

        notifyDataSetChanged()
    }

    // UPDATE STATUS RATING
    fun updatePesananSudahDinilai(ids: Set<String>) {

        pesananSudahDinilai = ids

        notifyDataSetChanged()
    }
}
