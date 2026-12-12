package com.example.mekanikgo.ui_pelanggan.search

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.BengkelAdapter
import com.example.mekanikgo.model.Bengkel
import com.google.firebase.firestore.FirebaseFirestore

class SearchFragment : Fragment(R.layout.fragment_search) {

    private val PREF_NAME = "search_history"
    private val KEY_HISTORY = "history"

    private lateinit var etSearch: EditText
    private lateinit var btnSearch: ImageView
    private lateinit var btnBack: ImageView

    private lateinit var rvHasilSearch: RecyclerView

    private lateinit var layoutHasilSearch: LinearLayout
    private lateinit var layoutPopulerSection: LinearLayout

    private lateinit var layoutRiwayat: LinearLayout
    private lateinit var layoutHistory: LinearLayout

    private lateinit var layoutPopuler: LinearLayout
    private lateinit var tvPopuler: TextView

    private val db = FirebaseFirestore.getInstance()

    private val listBengkel = ArrayList<Bengkel>()

    private lateinit var adapter: BengkelAdapter

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        etSearch = view.findViewById(R.id.etSearch)
        btnSearch = view.findViewById(R.id.btnSearch)
        btnBack = view.findViewById(R.id.btnBack)

        rvHasilSearch =
            view.findViewById(R.id.rvHasilSearch)

        layoutHasilSearch =
            view.findViewById(R.id.layoutHasilSearch)

        layoutPopulerSection =
            view.findViewById(R.id.layoutPopulerSection)

        layoutRiwayat =
            view.findViewById(R.id.layoutRiwayat)

        layoutHistory =
            view.findViewById(R.id.layoutHistory)

        layoutPopuler =
            view.findViewById(R.id.layoutPopuler)

        tvPopuler =
            view.findViewById(R.id.tvPopuler)

        adapter = BengkelAdapter(listBengkel) { bengkel ->

            val bundle = Bundle()

            bundle.putString(
                "bengkelId",
                bengkel.id
            )

            findNavController().navigate(
                R.id.action_searchFragment_to_detailBengkelFragment,
                bundle
            )
        }

        rvHasilSearch.layoutManager =
            LinearLayoutManager(requireContext())

        rvHasilSearch.adapter = adapter

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        btnSearch.setOnClickListener {

            val keyword =
                etSearch.text.toString().trim()

            if (keyword.isNotEmpty()) {

                simpanRiwayat(keyword)

                cariBengkel(keyword)
            }
        }

        view.findViewById<TextView>(
            R.id.tvHapusSemua
        ).setOnClickListener {

            hapusSemuaRiwayat()
        }

        tampilkanRiwayat()

        loadPencarianPopuler()
    }

    private fun cariBengkel(keyword: String) {

        db.collection("bengkel")
            .get()
            .addOnSuccessListener { result ->

                listBengkel.clear()

                for (document in result) {

                    val bengkel =
                        document.toObject(Bengkel::class.java)

                    bengkel.id = document.id

                    val query =
                        keyword.lowercase()

                    var cocok =
                        bengkel.namaBengkel
                            .lowercase()
                            .contains(query)

                    if (!cocok) {

                        for (layanan in bengkel.layanan) {

                            if (
                                layanan.lowercase()
                                    .contains(query)
                            ) {
                                cocok = true
                                break
                            }
                        }
                    }

                    if (cocok) {
                        listBengkel.add(bengkel)
                    }
                }

                adapter.notifyDataSetChanged()

                layoutRiwayat.visibility = View.GONE
                layoutPopulerSection.visibility = View.GONE
                layoutHasilSearch.visibility = View.VISIBLE
            }
    }

    // =========================================================
    // PENCARIAN POPULER
    // =========================================================

    private fun loadPencarianPopuler() {

        val populer = listOf(
            "Ganti Oli",
            "Servis Ringan",
            "Tambal Ban",
            "Tune Up",
            "Perbaikan Mesin"
        )

        layoutPopuler.removeAllViews()

        for (item in populer) {

            // ROW ITEM
            val row = LinearLayout(requireContext())

            row.orientation =
                LinearLayout.HORIZONTAL

            row.gravity =
                Gravity.CENTER_VERTICAL

            row.setPadding(
                dp(14),
                dp(11),
                dp(10),
                dp(11)
            )

            row.background =
                ContextCompat.getDrawable(
                    requireContext(),
                    R.drawable.bg_search_populer
                )

            val params =
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

            params.setMargins(
                0,
                0,
                0,
                dp(8)
            )

            row.layoutParams = params


            // TEXT
            val tv = TextView(requireContext())

            tv.text = item

            tv.textSize = 13f

            tv.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.text_primary
                )
            )

            tv.typeface =
                android.graphics.Typeface.DEFAULT

            tv.gravity =
                Gravity.CENTER_VERTICAL

            val textParams =
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

            textParams.weight = 1f

            tv.layoutParams =
                textParams


            // ICON TRENDING UP
            val iconTrend =
                ImageView(requireContext())

            iconTrend.setImageResource(
                R.drawable.ic_trending_up
            )

            iconTrend.layoutParams =
                LinearLayout.LayoutParams(
                    dp(22),
                    dp(22)
                )

            iconTrend.setColorFilter(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.primary_yellow
                )
            )

            iconTrend.contentDescription =
                "Populer"


            row.addView(tv)

            row.addView(iconTrend)


            row.setOnClickListener {

                etSearch.setText(item)

                simpanRiwayat(item)

                cariBengkel(item)
            }

            layoutPopuler.addView(row)
        }
    }


    // =========================================================
    // SIMPAN HISTORY
    // =========================================================

    private fun simpanRiwayat(keyword: String) {

        val pref =
            requireContext()
                .getSharedPreferences(
                    PREF_NAME,
                    Context.MODE_PRIVATE
                )

        val history =
            pref.getStringSet(
                KEY_HISTORY,
                mutableSetOf()
            )?.toMutableSet()
                ?: mutableSetOf()

        history.remove(keyword)

        history.add(keyword)

        pref.edit()
            .putStringSet(
                KEY_HISTORY,
                history
            )
            .apply()

        tampilkanRiwayat()
    }


    // =========================================================
    // TAMPILKAN HISTORY
    // =========================================================

    private fun tampilkanRiwayat() {

        layoutHistory.removeAllViews()

        val pref =
            requireContext()
                .getSharedPreferences(
                    PREF_NAME,
                    Context.MODE_PRIVATE
                )

        val history =
            pref.getStringSet(
                KEY_HISTORY,
                mutableSetOf()
            ) ?: mutableSetOf()

        for (item in history.reversed()) {

            // ROW HISTORY
            val row = LinearLayout(requireContext())

            row.orientation =
                LinearLayout.HORIZONTAL

            row.gravity =
                Gravity.CENTER_VERTICAL

            row.setPadding(
                dp(12),
                dp(10),
                dp(10),
                dp(10)
            )

            row.background =
                ContextCompat.getDrawable(
                    requireContext(),
                    R.drawable.bg_search_history
                )

            val params =
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

            params.setMargins(
                0,
                0,
                0,
                dp(8)
            )

            row.layoutParams = params


            // ICON HISTORY
            val iconHistory =
                ImageView(requireContext())

            iconHistory.setImageResource(
                R.drawable.ic_history
            )

            iconHistory.layoutParams =
                LinearLayout.LayoutParams(
                    dp(22),
                    dp(22)
                )

            iconHistory.setColorFilter(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.primary_yellow
                )
            )

            iconHistory.contentDescription =
                "Riwayat"


            // TEXT HISTORY
            val tv = TextView(requireContext())

            tv.text = item

            tv.textSize = 13f

            tv.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.text_primary
                )
            )

            tv.gravity =
                Gravity.CENTER_VERTICAL

            tv.setPadding(
                dp(10),
                0,
                dp(8),
                0
            )

            val textParams =
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

            textParams.weight = 1f

            tv.layoutParams =
                textParams


            // ICON CLOSE
            val iconClose =
                TextView(requireContext())

            iconClose.text = "×"

            iconClose.textSize = 20f

            iconClose.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.primary_yellow
                )
            )

            iconClose.gravity =
                Gravity.CENTER

            iconClose.setPadding(
                dp(6),
                0,
                dp(2),
                0
            )

            iconClose.setOnClickListener {

                hapusRiwayat(item)
            }


            row.addView(iconHistory)

            row.addView(tv)

            row.addView(iconClose)


            // KLIK HISTORY
            tv.setOnClickListener {

                etSearch.setText(item)

                cariBengkel(item)
            }

            row.setOnClickListener {

                etSearch.setText(item)

                cariBengkel(item)
            }

            layoutHistory.addView(row)
        }
    }


    // =========================================================
    // HAPUS SATU HISTORY
    // =========================================================

    private fun hapusRiwayat(keyword: String) {

        val pref =
            requireContext()
                .getSharedPreferences(
                    PREF_NAME,
                    Context.MODE_PRIVATE
                )

        val history =
            pref.getStringSet(
                KEY_HISTORY,
                mutableSetOf()
            )?.toMutableSet()
                ?: mutableSetOf()

        history.remove(keyword)

        pref.edit()
            .putStringSet(
                KEY_HISTORY,
                history
            )
            .apply()

        tampilkanRiwayat()
    }


    // =========================================================
    // HAPUS SEMUA HISTORY
    // =========================================================

    private fun hapusSemuaRiwayat() {

        requireContext()
            .getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
            )
            .edit()
            .remove(KEY_HISTORY)
            .apply()

        tampilkanRiwayat()
    }


    // =========================================================
    // DP → PX
    // =========================================================

    private fun dp(value: Int): Int {

        return (
                value *
                        resources.displayMetrics.density
                ).toInt()
    }
}