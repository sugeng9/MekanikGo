package com.example.mekanikgo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.model.Notifikasi
import java.util.concurrent.TimeUnit

class NotifikasiAdapter(
    private val listNotifikasi: List<Notifikasi>
) : RecyclerView.Adapter<NotifikasiAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val imgIcon: ImageView =
            itemView.findViewById(R.id.imgIcon)

        val tvJudul: TextView =
            itemView.findViewById(R.id.tvJudul)

        val tvPesan: TextView =
            itemView.findViewById(R.id.tvPesan)

        val tvWaktu: TextView =
            itemView.findViewById(R.id.tvWaktu)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_notifikasi,
                parent,
                false
            )

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val notifikasi = listNotifikasi[position]

        holder.tvJudul.text = notifikasi.judul
        holder.tvPesan.text = notifikasi.pesan
        holder.tvWaktu.text = formatWaktu(notifikasi.waktu)

        val judul = notifikasi.judul.lowercase()

        val iconRes = when {

            // Pembayaran berhasil
            notifikasi.kategori.equals("pembayaran", ignoreCase = true) ||
                    judul.contains("pembayaran") ->
                R.drawable.ic_check_circle

            // Pesanan diterima bengkel
            judul.contains("menerima") ->
                R.drawable.ic_tools

            // Pesanan berhasil dibuat
            judul.contains("berhasil dibuat") ->
                R.drawable.ic_order_created

            // Pesanan dibatalkan
            judul.contains("dibatalkan") ->
                R.drawable.ic_cancel

            // Bengkel menolak
            judul.contains("menolak") ->
                R.drawable.ic_cancel

            // Servis selesai
            judul.contains("selesai") ->
                R.drawable.ic_check_circle

            // Diproses
            judul.contains("diproses") ||
                    judul.contains("menuju") ->
                R.drawable.ic_tools

            else ->
                R.drawable.ic_notification
        }

        holder.imgIcon.setImageResource(iconRes)
    }

    override fun getItemCount(): Int {
        return listNotifikasi.size
    }

    private fun formatWaktu(timestamp: Long): String {

        val selisih = System.currentTimeMillis() - timestamp

        val detik = TimeUnit.MILLISECONDS.toSeconds(selisih)
        val menit = TimeUnit.MILLISECONDS.toMinutes(selisih)
        val jam = TimeUnit.MILLISECONDS.toHours(selisih)
        val hari = TimeUnit.MILLISECONDS.toDays(selisih)

        return when {

            detik < 60 ->
                "Baru saja"

            menit < 60 ->
                "$menit menit yang lalu"

            jam < 24 ->
                "$jam jam yang lalu"

            hari == 1L ->
                "Kemarin"

            else ->
                "$hari hari yang lalu"
        }
    }
}
