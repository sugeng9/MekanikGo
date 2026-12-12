package com.example.mekanikgo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.model.Bengkel
import com.google.firebase.firestore.FirebaseFirestore

class BengkelAdapter(
    private val listBengkel: ArrayList<Bengkel>,
    private val onClick: (Bengkel) -> Unit
) : RecyclerView.Adapter<BengkelAdapter.ViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val imgBengkel: ImageView =
            itemView.findViewById(R.id.imgBengkel)

        val tvNama: TextView =
            itemView.findViewById(R.id.tvNama)

        val tvAlamat: TextView =
            itemView.findViewById(R.id.tvAlamat)

        val tvJenisBengkel: TextView =
            itemView.findViewById(R.id.tvJenisBengkel)

        val tvJam: TextView =
            itemView.findViewById(R.id.tvJam)

        val tvRating: TextView =
            itemView.findViewById(R.id.tvRating)

        val tvArrow: TextView =
            itemView.findViewById(R.id.tvArrow)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bengkel, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listBengkel.size
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val bengkel = listBengkel[position]

        holder.tvNama.text = bengkel.namaBengkel

        holder.tvAlamat.text = bengkel.alamat

        holder.tvJenisBengkel.text =
            "Bengkel ${bengkel.jenisBengkel}"

        holder.tvJam.text =
            "Buka ${bengkel.jamBuka} - ${bengkel.jamTutup}"

        // Default rating sementara data rating dimuat
        holder.tvRating.text = "⭐ -"

        // Ambil rating berdasarkan nama bengkel
        db.collection("rating")
            .whereEqualTo("bengkelId", bengkel.id)
            .get()
            .addOnSuccessListener { result ->

                // Cek supaya hasil tidak masuk ke card yang sudah
                // dipakai untuk bengkel lain karena RecyclerView
                if (holder.bindingAdapterPosition == position) {

                    if (result.isEmpty) {

                        holder.tvRating.text = "⭐ -"

                    } else {

                        val daftarRating = result.documents.mapNotNull {
                            it.getLong("rating")?.toDouble()
                        }

                        if (daftarRating.isNotEmpty()) {

                            val rataRata =
                                daftarRating.average()

                            holder.tvRating.text =
                                "⭐ ${"%.1f".format(rataRata)}"

                        } else {

                            holder.tvRating.text = "⭐ -"
                        }
                    }
                }
            }
            .addOnFailureListener {

                if (holder.bindingAdapterPosition == position) {
                    holder.tvRating.text = "⭐ -"
                }
            }

        // Foto bengkel
        when (bengkel.fotoBengkel) {

            "prima_jaya" -> {
                holder.imgBengkel.setImageResource(
                    R.drawable.bengkel_prima
                )
            }

            "rezeki_motor" -> {
                holder.imgBengkel.setImageResource(
                    R.drawable.bengkel_rezeki
                )
            }

            "gala_auto" -> {
                holder.imgBengkel.setImageResource(
                    R.drawable.bengkel_gala
                )
            }

            else -> {
                holder.imgBengkel.setImageResource(
                    R.drawable.prima_jaya
                )
            }
        }

        // Klik card tetap membuka detail bengkel
        holder.itemView.setOnClickListener {
            onClick(bengkel)
        }
    }
}