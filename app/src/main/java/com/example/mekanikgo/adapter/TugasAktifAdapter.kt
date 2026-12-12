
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

class TugasAktifAdapter(
    private val listTugas: MutableList<PesananMasuk>,
    private val onItemClick: (PesananMasuk) -> Unit
) : RecyclerView.Adapter<TugasAktifAdapter.ViewHolder>() {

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

        val tvStatus: TextView =
            itemView.findViewById(R.id.tvStatus)

        val tvWaktuPesanan: TextView =
            itemView.findViewById(R.id.tvWaktuPesanan)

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

        val tvInfoStatus: TextView =
            itemView.findViewById(R.id.tvInfoStatus)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_tugas_aktif,
                parent,
                false
            )

        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listTugas.size
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val tugas = listTugas[position]

        // STATUS DAN KODE PESANAN
        holder.tvStatus.text = "Tugas Aktif"

        holder.tvKodePesanan.text =
            tugas.kodePesanan.ifEmpty { "-" }

        // WAKTU PESANAN DIBUAT
        holder.tvWaktuPesanan.text =
            if (tugas.waktuPesanan > 0L) {
                val formatTanggal = SimpleDateFormat(
                    "dd MMM yyyy, HH:mm",
                    Locale("id", "ID")
                )

                formatTanggal.format(Date(tugas.waktuPesanan))
            } else {
                "Waktu pesanan tidak tersedia"
            }

        // PROFIL PELANGGAN
        holder.tvNama.text =
            tugas.namaPelanggan.ifEmpty { "-" }

        holder.tvNoTelepon.text =
            tugas.noTelepon.ifEmpty { "-" }

        // MEMUAT FOTO PROFIL PELANGGAN
        Glide.with(holder.itemView.context)
            .load(tugas.fotoProfil)
            .circleCrop()
            .placeholder(R.drawable.ic_person2)
            .error(R.drawable.ic_person2)
            .into(holder.imgFotoPelanggan)

        // DETAIL PESANAN
        holder.tvJam.text =
            "${tugas.tanggal}, ${tugas.jam}"

        holder.tvLayanan.text =
            tugas.layanan.ifEmpty { "-" }

        holder.tvKendaraan.text =
            listOf(
                tugas.merekKendaraan,
                tugas.modelKendaraan,
                tugas.nomorPolisi
            ).filter { it.isNotBlank() }
                .joinToString(" • ")
                .ifEmpty { "-" }

        holder.tvKeluhan.text =
            tugas.keluhan.ifEmpty { "-" }

        holder.tvLokasi.text =
            tugas.lokasi.ifEmpty { "-" }

        // INFORMASI STATUS
        holder.tvInfoStatus.text =
            "Pesanan sedang dalam proses pengerjaan"

        // KLIK UNTUK MEMBUKA DETAIL TUGAS
        holder.itemView.setOnClickListener {
            onItemClick(tugas)
        }
    }

    fun updateData(data: List<PesananMasuk>) {

        android.util.Log.d(
            "ADAPTER",
            "Data masuk = ${data.size}"
        )

        android.util.Log.d(
            "ADAPTER",
            "List sebelum = ${listTugas.size}"
        )

        listTugas.clear()
        listTugas.addAll(data)

        android.util.Log.d(
            "ADAPTER",
            "List sesudah = ${listTugas.size}"
        )

        notifyDataSetChanged()
    }
}
