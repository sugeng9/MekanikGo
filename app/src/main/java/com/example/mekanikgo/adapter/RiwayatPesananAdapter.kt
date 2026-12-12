
package com.example.mekanikgo.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.model.RiwayatPesanan

class RiwayatPesananAdapter(
    private val listRiwayat: ArrayList<RiwayatPesanan>,
    private val onItemClick: (RiwayatPesanan) -> Unit
) : RecyclerView.Adapter<RiwayatPesananAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvNamaBengkel: TextView =
            itemView.findViewById(R.id.tvNamaBengkel)

        val tvTanggal: TextView =
            itemView.findViewById(R.id.tvTanggal)

        val tvLayanan: TextView =
            itemView.findViewById(R.id.tvLayanan)

        val tvStatus: TextView =
            itemView.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_riwayat_pesanan, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val riwayat = listRiwayat[position]

        holder.tvNamaBengkel.text = riwayat.namaBengkel
        holder.tvTanggal.text = riwayat.tanggal
        holder.tvLayanan.text = riwayat.layanan
        holder.tvStatus.text = riwayat.status

        when (riwayat.status) {

            "Selesai" -> {
                holder.tvStatus.setTextColor(
                    Color.parseColor("#2E7D32")
                )

                holder.tvStatus.background = GradientDrawable().apply {
                    setColor(Color.parseColor("#E8F5E9"))
                    cornerRadius = 30f
                }
            }

            "Dibatalkan" -> {
                holder.tvStatus.setTextColor(
                    Color.parseColor("#C62828")
                )

                holder.tvStatus.background = GradientDrawable().apply {
                    setColor(Color.parseColor("#FFEBEE"))
                    cornerRadius = 30f
                }
            }

            "Ditolak" -> {
                holder.tvStatus.setTextColor(
                    Color.parseColor("#C62828")
                )

                holder.tvStatus.background = GradientDrawable().apply {
                    setColor(Color.parseColor("#FFEBEE"))
                    cornerRadius = 30f
                }
            }
        }

        holder.itemView.setOnClickListener {
            onItemClick(riwayat)
        }
    }

    override fun getItemCount(): Int = listRiwayat.size
}
