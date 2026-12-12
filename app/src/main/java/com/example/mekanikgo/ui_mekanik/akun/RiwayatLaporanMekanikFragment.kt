package com.example.mekanikgo.ui_mekanik.akun

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.HelpReportAdapter
import com.example.mekanikgo.model.HelpReport
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RiwayatLaporanMekanikFragment : Fragment(R.layout.fragment_riwayat_laporan_mekanik) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var rvRiwayatLaporan: RecyclerView
    private lateinit var tvEmptyReport: TextView
    private lateinit var adapter: HelpReportAdapter

    private val listReports = ArrayList<HelpReport>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        rvRiwayatLaporan = view.findViewById(R.id.rvRiwayatLaporan)
        tvEmptyReport = view.findViewById(R.id.tvEmptyReport)

        rvRiwayatLaporan.layoutManager = LinearLayoutManager(requireContext())
        adapter = HelpReportAdapter(listReports)
        rvRiwayatLaporan.adapter = adapter

        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }

        loadRiwayatLaporan()
    }

    private fun loadRiwayatLaporan() {
        val mechanicId = auth.currentUser?.uid ?: return

        db.collection("help_reports")
            .whereEqualTo("mechanicId", mechanicId)
            .get()
            .addOnSuccessListener { result ->
                listReports.clear()

                val sortedDocs = result.documents.sortedByDescending {
                    it.getLong("createdAt") ?: 0L
                }

                for (doc in sortedDocs) {
                    val report = HelpReport(
                        id = doc.id,
                        mechanicId = doc.getString("mechanicId") ?: "",
                        kategori = doc.getString("kategori") ?: "",
                        judul = doc.getString("judul") ?: "",
                        deskripsi = doc.getString("deskripsi") ?: "",
                        status = doc.getString("status") ?: "Menunggu",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                    listReports.add(report)
                }

                if (listReports.isEmpty()) {
                    tvEmptyReport.visibility = View.VISIBLE
                    rvRiwayatLaporan.visibility = View.GONE
                } else {
                    tvEmptyReport.visibility = View.GONE
                    rvRiwayatLaporan.visibility = View.VISIBLE
                }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat laporan: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
