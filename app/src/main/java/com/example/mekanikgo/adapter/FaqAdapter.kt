package com.example.mekanikgo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.model.FaqItem

class FaqAdapter(
    private var listFaq: List<FaqItem>
) : RecyclerView.Adapter<FaqAdapter.FaqViewHolder>() {

    inner class FaqViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardFaq: View = itemView.findViewById(R.id.cardFaq)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val tvPertanyaan: TextView = itemView.findViewById(R.id.tvPertanyaan)
        val tvJawaban: TextView = itemView.findViewById(R.id.tvJawaban)
        val imgArrow: ImageView = itemView.findViewById(R.id.imgArrow)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FaqViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_faq, parent, false)
        return FaqViewHolder(view)
    }

    override fun onBindViewHolder(holder: FaqViewHolder, position: Int) {
        val faq = listFaq[position]

        holder.tvKategori.text = faq.kategori
        holder.tvPertanyaan.text = faq.pertanyaan
        holder.tvJawaban.text = faq.jawaban

        if (faq.isExpanded) {
            holder.tvJawaban.visibility = View.VISIBLE
            holder.imgArrow.rotation = 180f
        } else {
            holder.tvJawaban.visibility = View.GONE
            holder.imgArrow.rotation = 0f
        }

        holder.cardFaq.setOnClickListener {
            faq.isExpanded = !faq.isExpanded
            notifyItemChanged(position)
        }
    }

    override fun getItemCount(): Int = listFaq.size

    fun updateList(newList: List<FaqItem>) {
        listFaq = newList
        notifyDataSetChanged()
    }
}
