package com.example.mekanikgo.ui_pelanggan.informasi_bengkel

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SemuaUlasanBengkelFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var tvNamaBengkel: TextView
    private lateinit var tvJumlahUlasan: TextView
    private lateinit var layoutUlasan: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_semua_ulasan_bengkel,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack =
            view.findViewById<ImageView>(R.id.btnBack)

        tvNamaBengkel =
            view.findViewById(R.id.tvNamaBengkel)

        tvJumlahUlasan =
            view.findViewById(R.id.tvJumlahUlasan)

        layoutUlasan =
            view.findViewById(R.id.layoutUlasan)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        val bengkelId =
            arguments?.getString("bengkelId")

        val namaBengkel =
            arguments?.getString("namaBengkel") ?: "Bengkel"

        tvNamaBengkel.text = namaBengkel

        if (!bengkelId.isNullOrBlank()) {
            loadSemuaUlasan(bengkelId)
        }
    }

    private fun loadSemuaUlasan(
        bengkelId: String
    ) {

        db.collection("rating")
            .whereEqualTo("bengkelId", bengkelId)
            .get()
            .addOnSuccessListener { result ->

                layoutUlasan.removeAllViews()

                tvJumlahUlasan.text =
                    "${result.size()} ulasan"

                if (result.isEmpty) {

                    val tv =
                        TextView(requireContext()).apply {

                            text =
                                "Belum ada ulasan untuk bengkel ini."

                            textSize = 14f
                            setTextColor(
                                Color.parseColor("#777777")
                            )

                            setPadding(
                                0,
                                20,
                                0,
                                20
                            )
                        }

                    layoutUlasan.addView(tv)

                    return@addOnSuccessListener
                }

                val daftarUlasan =
                    result.documents.sortedByDescending {
                        it.getLong("waktu") ?: 0L
                    }

                for (doc in daftarUlasan) {

                    tampilkanUlasan(doc)
                }
            }
            .addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    "Gagal mengambil ulasan",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun tampilkanUlasan(
        doc: com.google.firebase.firestore.DocumentSnapshot
    ) {

        val userId =
            doc.getString("userId") ?: ""

        val rating =
            doc.getDouble("rating") ?: 0.0

        val ulasan =
            doc.getString("ulasan") ?: ""

        val waktu =
            doc.getLong("waktu") ?: 0L

        val card =
            LinearLayout(requireContext()).apply {

                orientation =
                    LinearLayout.VERTICAL

                setPadding(
                    16,
                    14,
                    16,
                    14
                )

                background =
                    androidx.core.content.ContextCompat.getDrawable(
                        requireContext(),
                        R.drawable.bg_review_card
                    )
            }

        val nama =
            TextView(requireContext()).apply {

                text = "Pelanggan"
                textSize = 14f

                setTextColor(
                    Color.parseColor("#222222")
                )

                setTypeface(
                    Typeface.DEFAULT,
                    Typeface.BOLD
                )
            }

        val ratingText =
            TextView(requireContext()).apply {

                text =
                    "⭐ ${String.format(Locale.US, "%.1f", rating)}"

                textSize = 13f

                setTextColor(
                    Color.parseColor("#F4B400")
                )

                setPadding(
                    0,
                    5,
                    0,
                    2
                )
            }

        val tanggal =
            TextView(requireContext()).apply {

                text =
                    if (waktu > 0) {
                        SimpleDateFormat(
                            "dd MMM yyyy",
                            Locale("id", "ID")
                        ).format(Date(waktu))
                    } else {
                        ""
                    }

                textSize = 11f

                setTextColor(
                    Color.parseColor("#999999")
                )
            }

        val isi =
            TextView(requireContext()).apply {

                text =
                    if (ulasan.isBlank())
                        "Tidak ada ulasan tertulis."
                    else
                        ulasan

                textSize = 13f

                setTextColor(
                    Color.parseColor("#555555")
                )

                setPadding(
                    0,
                    10,
                    0,
                    0
                )
            }

        card.addView(nama)
        card.addView(ratingText)
        card.addView(tanggal)
        card.addView(isi)

        val params =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

        params.bottomMargin = 12

        layoutUlasan.addView(
            card,
            params
        )

        if (userId.isNotBlank()) {

            db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { userDoc ->

                    val namaLengkap =
                        userDoc.getString("namaLengkap")

                    if (!namaLengkap.isNullOrBlank()) {
                        nama.text = namaLengkap
                    }
                }
        }
    }
}