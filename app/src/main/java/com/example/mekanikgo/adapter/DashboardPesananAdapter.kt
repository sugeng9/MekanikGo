package com.example.mekanikgo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.model.PesananMasuk

class DashboardPesananAdapter(

    private val listPesanan: MutableList<PesananMasuk>,

    private val onDetailClick: (PesananMasuk) -> Unit

) : RecyclerView.Adapter<DashboardPesananAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNama: TextView =
            itemView.findViewById(R.id.tvNama)

        val tvKeluhan: TextView =
            itemView.findViewById(R.id.tvKeluhan)

        val tvAlamat: TextView =
            itemView.findViewById(R.id.tvAlamat)

        val tvJam: TextView =
            itemView.findViewById(R.id.tvJam)

        val btnDetail: Button =
            itemView.findViewById(R.id.btnDetail)

    }

    override fun onCreateViewHolder(

        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        android.util.Log.d("ADAPTER", "onCreateViewHolder")

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_dashboard_pesanan,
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

        android.util.Log.d("ADAPTER", "onBind = $position")

        val pesanan = listPesanan[position]

        holder.tvNama.text = pesanan.namaPelanggan
        holder.tvKeluhan.text = pesanan.keluhan
        holder.tvAlamat.text = pesanan.lokasi
        holder.tvJam.text = pesanan.jam

        holder.btnDetail.setOnClickListener {

            onDetailClick(pesanan)

        }

    }

    fun updateData(data: List<PesananMasuk>) {

        listPesanan.clear()

        listPesanan.addAll(data)

        notifyDataSetChanged()

    }

}