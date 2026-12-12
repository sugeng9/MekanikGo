package com.example.mekanikgo.ui_pelanggan.beranda

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import android.widget.ImageView
import com.example.mekanikgo.adapter.BengkelAdapter
import com.example.mekanikgo.model.Bengkel
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Button
import android.widget.TextView
import com.google.firebase.auth.FirebaseAuth
import com.example.mekanikgo.MainActivity

class BerandaPelangganFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var bengkelAdapter: BengkelAdapter

    private val listBengkel = ArrayList<Bengkel>()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var tvLokasi: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_beranda_pelanggan, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val btnNotification =
            view.findViewById<ImageView>(R.id.btnNotification)

        btnNotification.setOnClickListener {

            findNavController().navigate(
                R.id.action_homeFragment_to_notifikasiFragment
            )

        }

        val cardServisMotor =
            view.findViewById<View>(R.id.cardServisMotor)

        cardServisMotor.setOnClickListener {

            findNavController().navigate(
                R.id.action_homeFragment_to_servisMotorFragment
            )

        }

        val cardGantiAki =
            view.findViewById<View>(R.id.cardGantiAki)

        cardGantiAki.setOnClickListener {

            findNavController().navigate(
                R.id.action_homeFragment_to_gantiAkiFragment
            )

        }

        val cardGantiOli =
            view.findViewById<View>(R.id.cardGantiOli)

        cardGantiOli.setOnClickListener {

            findNavController().navigate(
                R.id.action_homeFragment_to_gantiOliFragment
            )

        }

        val cardGantiBan =
            view.findViewById<View>(R.id.cardGantiBan)

        cardGantiBan.setOnClickListener {

            findNavController().navigate(
                R.id.action_homeFragment_to_gantiBanFragment
            )

        }

        val cardServisRem =
            view.findViewById<View>(R.id.cardServisRem)

        cardServisRem.setOnClickListener {

            findNavController().navigate(
                R.id.action_homeFragment_to_servisRemFragment
            )

        }

        recyclerView = view.findViewById(R.id.rvBengkel)

        tvLokasi=view.findViewById(R.id.tvAlamatHome)

        recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerView.isNestedScrollingEnabled = false

        bengkelAdapter = BengkelAdapter(listBengkel) { bengkel ->

            val bundle = Bundle()
            bundle.putString("bengkelId", bengkel.id)

            findNavController().navigate(
                R.id.action_homeFragment_to_detailBengkelFragment,
                bundle
            )

        }

        recyclerView.adapter = bengkelAdapter

        loadDataBengkel()
        loadAlamatUser()

        val cardLokasi = view.findViewById<View>(R.id.cardLokasi)

        cardLokasi.setOnClickListener {
            findNavController().navigate(R.id.lokasiSayaFragment)
        }

        val btnPesanSekarang =
            view.findViewById<Button>(R.id.btnPesanSekarang)

        btnPesanSekarang.setOnClickListener {
            findNavController().navigate(R.id.searchFragment)
        }

        val layoutSearch =
            view.findViewById<View>(R.id.layoutSearch)

        layoutSearch.setOnClickListener {

            findNavController().navigate(
                R.id.action_homeFragment_to_searchFragment
            )

        }
    }

    private fun loadDataBengkel() {

        db.collection("bengkel")
            .get()
            .addOnSuccessListener { result ->

                listBengkel.clear()

                for (document in result) {

                    val bengkel =
                        document.toObject(Bengkel::class.java)

                    bengkel.id = document.id

                    listBengkel.add(bengkel)
                }

                bengkelAdapter.notifyDataSetChanged()
            }

            .addOnFailureListener { error ->

                Toast.makeText(
                    requireContext(),
                    "Gagal mengambil data: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun loadAlamatUser() {

        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .collection("locations")
            .whereEqualTo("isSelected", true)
            .get()
            .addOnSuccessListener { result ->

                if (result.isEmpty) {
                    tvLokasi.text = "Pilih lokasi"
                    return@addOnSuccessListener
                }

                val alamat =
                    result.documents[0].getString("alamat")
                        ?: "Pilih lokasi"

                tvLokasi.text = alamat
            }
    }

}