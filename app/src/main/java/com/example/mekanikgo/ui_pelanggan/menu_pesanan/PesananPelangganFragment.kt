package com.example.mekanikgo.ui_pelanggan.menu_pesanan

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.OrderAdapter
import com.example.mekanikgo.model.Pesanan
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PesananPelangganFragment :
    Fragment(R.layout.fragment_pesanan_pelanggan) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var rvPesanan: RecyclerView
    private lateinit var adapter: OrderAdapter

    private lateinit var layoutEmptyPesanan: View
    private lateinit var imgEmptyPesanan: ImageView
    private lateinit var tvEmptyTitle: TextView
    private lateinit var tvEmptyDescription: TextView

    private val semuaPesanan = mutableListOf<Pesanan>()

    private var tabTerpilih = "menunggu"

    private lateinit var layoutMenunggu: View
    private lateinit var layoutDiproses: View
    private lateinit var layoutSelesai: View
    private lateinit var layoutDibatalkan: View

    private lateinit var tabMenunggu: TextView
    private lateinit var tabDiproses: TextView
    private lateinit var tabSelesai: TextView
    private lateinit var tabDibatalkan: TextView

    private lateinit var indicatorMenunggu: View
    private lateinit var indicatorDiproses: View
    private lateinit var indicatorSelesai: View
    private lateinit var indicatorDibatalkan: View

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        rvPesanan = view.findViewById(R.id.rvPesanan)
        layoutEmptyPesanan =
            view.findViewById(R.id.layoutEmptyPesanan)

        imgEmptyPesanan =
            view.findViewById(R.id.imgEmptyPesanan)

        tvEmptyTitle =
            view.findViewById(R.id.tvEmptyTitle)

        tvEmptyDescription =
            view.findViewById(R.id.tvEmptyDescription)

        tabMenunggu = view.findViewById(R.id.tabMenunggu)
        tabDiproses = view.findViewById(R.id.tabDiproses)
        tabSelesai = view.findViewById(R.id.tabSelesai)
        tabDibatalkan = view.findViewById(R.id.tabDibatalkan)

        layoutMenunggu = view.findViewById(R.id.layoutMenunggu)
        layoutDiproses = view.findViewById(R.id.layoutDiproses)
        layoutSelesai = view.findViewById(R.id.layoutSelesai)
        layoutDibatalkan = view.findViewById(R.id.layoutDibatalkan)

        indicatorMenunggu = view.findViewById(R.id.indicatorMenunggu)
        indicatorDiproses = view.findViewById(R.id.indicatorDiproses)
        indicatorSelesai = view.findViewById(R.id.indicatorSelesai)
        indicatorDibatalkan = view.findViewById(R.id.indicatorDibatalkan)


        adapter = OrderAdapter(
            emptyList(),

            onClick = { pesanan ->
                val bundle = Bundle().apply {
                    putString("pesananId", pesanan.documentId)
                }

                findNavController().navigate(
                    R.id.action_pesananFragment_to_detailPesananFragment,
                    bundle
                )
            },

            onRatingClick = { pesanan ->
                val bundle = Bundle().apply {
                    putString("pesananId", pesanan.documentId)
                    putString("namaBengkel", pesanan.namaBengkel)
                    putString("kodePesanan", pesanan.kodePesanan)
                    putString("bengkelId", pesanan.bengkelId)
                }

                findNavController().navigate(
                    R.id.action_pesananFragment_to_beriPenilaianFragment,
                    bundle
                )
            },

            onBayarClick = { pesanan ->
                val bundle = Bundle().apply {
                    putString("pesananId", pesanan.documentId)
                }

                findNavController().navigate(
                    R.id.pembayaranFragment,
                    bundle
                )
            }
        )


        rvPesanan.layoutManager =
            LinearLayoutManager(requireContext())

        rvPesanan.adapter = adapter

        layoutMenunggu.setOnClickListener {
            pilihTab("menunggu")
        }

        layoutDiproses.setOnClickListener {
            pilihTab("diproses")
        }

        layoutSelesai.setOnClickListener {
            pilihTab("selesai")
        }

        layoutDibatalkan.setOnClickListener {
            pilihTab("dibatalkan")
        }

        pilihTab(tabTerpilih)

        loadPesananSudahDinilai()
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            loadPesanan()
        }
    }


    private fun perbaruiEmptyState(jumlahPesanan: Int) {

        if (jumlahPesanan > 0) {
            rvPesanan.visibility = View.VISIBLE
            layoutEmptyPesanan.visibility = View.GONE
            return
        }

        rvPesanan.visibility = View.GONE
        layoutEmptyPesanan.visibility = View.VISIBLE

        when (tabTerpilih) {

            "menunggu" -> {
                imgEmptyPesanan.setImageResource(R.drawable.ic_menunggu)

                tvEmptyTitle.text = "Belum Ada Pesanan Menunggu"

                tvEmptyDescription.text =
                    "Pesanan yang masih menunggu konfirmasi akan muncul di sini."
            }

            "diproses" -> {
                imgEmptyPesanan.setImageResource(R.drawable.ic_diproses)

                tvEmptyTitle.text = "Belum Ada Pesanan Diproses"

                tvEmptyDescription.text =
                    "Pesanan yang sedang dikerjakan mekanik akan muncul di sini."
            }

            "selesai" -> {
                imgEmptyPesanan.setImageResource(R.drawable.ic_selesai)

                tvEmptyTitle.text = "Belum Ada Pesanan Selesai"

                tvEmptyDescription.text =
                    "Pesanan yang sudah selesai akan muncul di sini."
            }

            "dibatalkan" -> {
                imgEmptyPesanan.setImageResource(R.drawable.ic_menunggu)

                tvEmptyTitle.text = "Belum Ada Pesanan Dibatalkan"

                tvEmptyDescription.text =
                    "Pesanan yang dibatalkan akan muncul di sini."
            }
        }
    }

    private fun loadPesanan() {

        val uid = auth.currentUser?.uid

        if (uid.isNullOrEmpty()) {
            adapter.updateData(emptyList())
            return
        }

        db.collection("pesanan")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->

                if (!isAdded) return@addOnSuccessListener

                semuaPesanan.clear()

                for (doc in result.documents) {

                    val pesanan = doc.toObject(Pesanan::class.java)
                        ?: continue

                    pesanan.documentId = doc.id

                    // Masukkan pesanan terlebih dahulu.
                    // Data bengkel tidak boleh menghalangi
                    // kartu pesanan untuk ditampilkan.
                    semuaPesanan.add(pesanan)
                }

                semuaPesanan.sortByDescending {
                    it.waktuPesanan
                }

                tampilkanPesananTerpilih()

                // Informasi bengkel diambil terpisah.
                // Jika gagal, kartu pesanan tetap ditampilkan.
                for (pesanan in semuaPesanan) {

                    if (pesanan.bengkelId.isBlank()) {
                        continue
                    }

                    db.collection("bengkel")
                        .document(pesanan.bengkelId)
                        .get()
                        .addOnSuccessListener { bengkel ->

                            if (!isAdded) {
                                return@addOnSuccessListener
                            }

                            if (bengkel.exists()) {

                                pesanan.fotoBengkel =
                                    bengkel.getString("fotoBengkel")
                                        ?: pesanan.fotoBengkel

                                pesanan.jamBuka =
                                    bengkel.getString("jamBuka")
                                        ?: pesanan.jamBuka

                                pesanan.jamTutup =
                                    bengkel.getString("jamTutup")
                                        ?: pesanan.jamTutup

                                pesanan.alamatBengkel =
                                    bengkel.getString("alamat")
                                        ?: pesanan.alamatBengkel
                            }

                            tampilkanPesananTerpilih()
                        }
                }
            }
            .addOnFailureListener { error ->

                if (!isAdded) return@addOnFailureListener

                Toast.makeText(
                    requireContext(),
                    "Gagal memuat pesanan: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun loadPesananSudahDinilai() {

        val uid = auth.currentUser?.uid ?: return

        db.collection("rating")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->

                if (!isAdded) return@addOnSuccessListener

                val pesananSudahDinilai =
                    result.documents
                        .mapNotNull { doc ->
                            doc.getString("pesananId") ?: doc.id
                        }
                        .toSet()

                adapter.updatePesananSudahDinilai(
                    pesananSudahDinilai
                )
            }
    }

    private fun pilihTab(tab: String) {

        tabTerpilih = tab

        indicatorMenunggu.visibility = View.INVISIBLE
        indicatorDiproses.visibility = View.INVISIBLE
        indicatorSelesai.visibility = View.INVISIBLE
        indicatorDibatalkan.visibility = View.INVISIBLE

        val abu = ContextCompat.getColor(
            requireContext(),
            android.R.color.darker_gray
        )

        val hitam = ContextCompat.getColor(
            requireContext(),
            android.R.color.black
        )

        tabMenunggu.setTextColor(abu)
        tabDiproses.setTextColor(abu)
        tabSelesai.setTextColor(abu)
        tabDibatalkan.setTextColor(abu)

        tabMenunggu.typeface = Typeface.DEFAULT
        tabDiproses.typeface = Typeface.DEFAULT
        tabSelesai.typeface = Typeface.DEFAULT
        tabDibatalkan.typeface = Typeface.DEFAULT

        when (tab) {

            "menunggu" -> {
                indicatorMenunggu.visibility = View.VISIBLE
                tabMenunggu.setTextColor(hitam)
                tabMenunggu.typeface = Typeface.DEFAULT_BOLD
            }

            "diproses" -> {
                indicatorDiproses.visibility = View.VISIBLE
                tabDiproses.setTextColor(hitam)
                tabDiproses.typeface = Typeface.DEFAULT_BOLD
            }

            "selesai" -> {
                indicatorSelesai.visibility = View.VISIBLE
                tabSelesai.setTextColor(hitam)
                tabSelesai.typeface = Typeface.DEFAULT_BOLD
            }

            "dibatalkan" -> {
                indicatorDibatalkan.visibility = View.VISIBLE
                tabDibatalkan.setTextColor(hitam)
                tabDibatalkan.typeface = Typeface.DEFAULT_BOLD
            }
        }

        tampilkanPesananTerpilih()
    }

    private fun tampilkanPesananTerpilih() {

        val hasil = semuaPesanan.filter {
            it.status.trim().equals(
                tabTerpilih,
                ignoreCase = true
            )
        }

        adapter.updateData(hasil)
        perbaruiEmptyState(hasil.size)
    }
}