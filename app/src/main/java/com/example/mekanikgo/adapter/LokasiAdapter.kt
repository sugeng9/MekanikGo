package com.example.mekanikgo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.model.Lokasi

class LokasiAdapter(
    private val listLokasi: ArrayList<Lokasi>,
    private val onClick: (Lokasi) -> Unit,
    private val onBukaMaps: (Lokasi) -> Unit
) : RecyclerView.Adapter<LokasiAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNamaLokasi: TextView =
            itemView.findViewById(R.id.tvNamaLokasi)

        val tvAlamatLokasi: TextView =
            itemView.findViewById(R.id.tvAlamatLokasi)

        val tvPatokanLokasi: TextView =
            itemView.findViewById(R.id.tvPatokanLokasi)

        val tvBukaMaps: TextView =
            itemView.findViewById(R.id.tvBukaMaps)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_lokasi,
                parent,
                false
            )

        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listLokasi.size
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val lokasi = listLokasi[position]

        holder.tvNamaLokasi.text =
            lokasi.namaLokasi

        holder.tvAlamatLokasi.text =
            lokasi.alamat

        holder.tvPatokanLokasi.text =
            "Patokan:  ${lokasi.patokan}"

        // Tombol "Buka di Google Maps" cuma muncul kalau lokasi ini
        // punya koordinat GPS tersimpan (bukan 0.0, 0.0).
        val adaKoordinat =
            lokasi.latitude != 0.0 || lokasi.longitude != 0.0

        if (adaKoordinat) {

            holder.tvBukaMaps.visibility = View.VISIBLE

            holder.tvBukaMaps.setOnClickListener {
                onBukaMaps(lokasi)
            }

        } else {

            holder.tvBukaMaps.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onClick(lokasi)
        }
    }
}
