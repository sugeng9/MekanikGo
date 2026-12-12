package com.example.mekanikgo.ui_mekanik.notifikasi

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.NotifikasiAdapter
import com.example.mekanikgo.model.Notifikasi
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.mekanikgo.ui_mekanik.MekanikActivity
import com.google.android.material.bottomnavigation.BottomNavigationView


class NotifikasiMekanikFragment :
    Fragment(R.layout.fragment_notifikasi_mekanik) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var rvNotifikasi: RecyclerView
    private lateinit var adapter: NotifikasiAdapter

    private val listNotifikasi = ArrayList<Notifikasi>()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        rvNotifikasi = view.findViewById(R.id.rvNotifikasi)

        rvNotifikasi.layoutManager =
            LinearLayoutManager(requireContext())

        adapter = NotifikasiAdapter(listNotifikasi)

        rvNotifikasi.adapter = adapter

        (requireActivity() as MekanikActivity)
            .findViewById<BottomNavigationView>(R.id.bottomNavigationMekanik)
            .removeBadge(R.id.notifikasiMekanikFragment)

        loadNotifikasi()
    }

    private fun loadNotifikasi() {

        val mekanikId = auth.currentUser?.uid ?: return

        db.collection("notifikasi")
            .whereEqualTo("userId", mekanikId)
            .get()
            .addOnSuccessListener { result ->

                listNotifikasi.clear()

                val dataUrut =
                    result.documents.sortedByDescending {
                        it.getLong("waktu") ?: 0L
                    }

                for (doc in dataUrut) {

                    val judul =
                        doc.getString("judul") ?: ""

                    val pesan =
                        doc.getString("pesan") ?: ""

                    val kategori =
                        doc.getString("kategori") ?: ""

                    val waktu =
                        doc.getLong("waktu") ?: 0L

                    listNotifikasi.add(
                        Notifikasi(
                            judul = judul,
                            pesan = pesan,
                            kategori = kategori,
                            waktu = waktu,
                            icon = R.drawable.ic_notification
                        )
                    )
                }

                adapter.notifyDataSetChanged()

                tandaiNotifikasiSudahDibaca()

            }
    }

    private fun tandaiNotifikasiSudahDibaca() {

        val mekanikId = auth.currentUser?.uid ?: return

        db.collection("notifikasi")
            .whereEqualTo("userId", mekanikId)
            .whereEqualTo("dibaca", false)
            .get()
            .addOnSuccessListener { result ->

                for (doc in result.documents) {

                    doc.reference.update(
                        "dibaca",
                        true
                    )

                }

            }

    }
}