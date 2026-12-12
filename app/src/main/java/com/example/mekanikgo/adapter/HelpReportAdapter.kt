package com.example.mekanikgo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.model.HelpReport
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HelpReportAdapter(
    private val listReports: List<HelpReport>
) : RecyclerView.Adapter<HelpReportAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvKategoriReport: TextView = itemView.findViewById(R.id.tvKategoriReport)
        val tvStatusReport: TextView = itemView.findViewById(R.id.tvStatusReport)
        val tvJudulReport: TextView = itemView.findViewById(R.id.tvJudulReport)
        val tvDeskripsiReport: TextView = itemView.findViewById(R.id.tvDeskripsiReport)
        val tvTanggalReport: TextView = itemView.findViewById(R.id.tvTanggalReport)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_help_report, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listReports[position]

        holder.tvKategoriReport.text = item.kategori
        holder.tvJudulReport.text = item.judul
        holder.tvDeskripsiReport.text = item.deskripsi
        holder.tvStatusReport.text = item.status

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        holder.tvTanggalReport.text = dateFormat.format(Date(item.createdAt))

        when (item.status.lowercase()) {
            "menunggu" -> {
                holder.tvStatusReport.setBackgroundResource(R.drawable.bg_status_menunggu)
                holder.tvStatusReport.setTextColor(android.graphics.Color.parseColor("#C58A00"))
            }
            "diproses" -> {
                holder.tvStatusReport.setBackgroundResource(R.drawable.bg_status_proses)
                holder.tvStatusReport.setTextColor(android.graphics.Color.parseColor("#1565C0"))
            }
            "selesai" -> {
                holder.tvStatusReport.setBackgroundResource(R.drawable.bg_status_selesai)
                holder.tvStatusReport.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
            }
            else -> {
                holder.tvStatusReport.setBackgroundResource(R.drawable.bg_status_menunggu)
                holder.tvStatusReport.setTextColor(android.graphics.Color.parseColor("#212121"))
            }
        }
    }

    override fun getItemCount(): Int = listReports.size
}
