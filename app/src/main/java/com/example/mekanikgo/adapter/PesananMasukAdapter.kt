
package com.example.mekanikgo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mekanikgo.R
import com.example.mekanikgo.model.PesananMasuk
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PesananMasukAdapter(
    private val listPesanan: MutableList<PesananMasuk>,
    private val onItemClick: (PesananMasuk) -> Unit
) : RecyclerView.Adapter<PesananMasukAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNama: TextView =
            itemView.findViewById(R.id.tvNamaPelanggan)

        val tvNoTelepon: TextView =
            itemView.findViewById(R.id.tvNoTelepon)

        val imgFotoPelanggan: ImageView =
            itemView.findViewById(R.id.imgFotoPelanggan)

        val tvKodePesanan: TextView =
            itemView.findViewById(R.id.tvKodePesanan)

        val tvStatus: TextView =
            itemView.findViewById(R.id.tvStatus)

        val tvWaktuPesanan: TextView =
            itemView.findViewById(R.id.tvWaktuPesanan)

        val tvJam: TextView =
            itemView.findViewById(R.id.tvJam)

        val tvLayanan: TextView =
            itemView.findViewById(R.id.tvLayanan)

        val tvKendaraan: TextView =
            itemView.findViewById(R.id.tvKendaraan)

        val tvKeluhan: TextView =
            itemView.findViewById(R.id.tvKeluhan)

        val tvAlamat: TextView =
            itemView.findViewById(R.id.tvAlamat)

        val tvInfoStatus: TextView =
            itemView.findViewById(R.id.tvInfoStatus)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_order_masuk,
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

        holder.tvStatus.text = "Pesanan Baru"

        holder.tvKodePesanan.text =
            pesanan.kodePesanan.ifEmpty { "-" }

        holder.tvNama.text =
            pesanan.namaPelanggan.ifEmpty { "-" }

        holder.tvNoTelepon.text =
            pesanan.noTelepon.ifEmpty { "-" }

        // Memuat foto profil pelanggan dari Firebase
        Glide.with(holder.itemView.context)
            .load(pesanan.fotoProfil)
            .circleCrop()
            .placeholder(R.drawable.ic_person2)
            .error(R.drawable.ic_person2)
            .into(holder.imgFotoPelanggan)

        // Menampilkan waktu pesanan dibuat
        holder.tvWaktuPesanan.text =
            if (pesanan.waktuPesanan > 0L) {
                val formatWaktu = SimpleDateFormat(
                    "dd MMM yyyy, HH:mm",
                    Locale("id", "ID")
                )

                formatWaktu.format(Date(pesanan.waktuPesanan))
            } else {
                "Waktu tidak tersedia"
            }

        holder.tvJam.text =
            "${pesanan.tanggal}, ${pesanan.jam}"

        holder.tvLayanan.text =
            pesanan.layanan.ifEmpty { "-" }

        holder.tvKendaraan.text =
            listOf(
                pesanan.merekKendaraan,
                pesanan.modelKendaraan,
                pesanan.nomorPolisi
            )
                .filter { it.isNotBlank() }
                .joinToString(" • ")
                .ifEmpty { "-" }

        holder.tvKeluhan.text =
            pesanan.keluhan.ifEmpty { "-" }

        holder.tvAlamat.text =
            pesanan.lokasi.ifEmpty { "-" }

        holder.tvInfoStatus.text =
            "Menunggu konfirmasi dari bengkel"

        holder.itemView.setOnClickListener {
            onItemClick(pesanan)
        }
    }

    fun updateData(data: List<PesananMasuk>) {
        listPesanan.clear()
        listPesanan.addAll(data)
        notifyDataSetChanged()
    }
}
