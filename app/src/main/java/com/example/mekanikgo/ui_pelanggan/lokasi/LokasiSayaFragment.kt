package com.example.mekanikgo.ui_pelanggan.lokasi

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.LokasiAdapter
import com.example.mekanikgo.model.Lokasi
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LokasiSayaFragment : Fragment(R.layout.fragment_lokasi_saya) {

    private lateinit var tvLokasiSaatIni: TextView
    private lateinit var rvLokasi: RecyclerView
    private lateinit var lokasiAdapter: LokasiAdapter

    private val listLokasi = ArrayList<Lokasi>()

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        tvLokasiSaatIni =
            view.findViewById(R.id.tvLokasiSaatIni)

        rvLokasi =
            view.findViewById(R.id.rvLokasi)

        rvLokasi.layoutManager =
            LinearLayoutManager(requireContext())

        val modePemesanan =
            arguments?.getBoolean("modePemesanan", false) == true

        lokasiAdapter =
            LokasiAdapter(
                listLokasi,
                onClick = { lokasi ->
                    if (modePemesanan) {
                        kirimLokasiKePemesanan(lokasi)
                    } else {
                        pilihLokasi(lokasi)
                    }
                },
                onBukaMaps = { lokasi ->
                    bukaGoogleMaps(lokasi)
                }
            )

        rvLokasi.adapter =
            lokasiAdapter

        val btnBackLokasi =
            view.findViewById<View>(R.id.btnBackLokasi)

        btnBackLokasi.setOnClickListener {
            findNavController().navigateUp()
        }

        val btnTambahLokasi =
            view.findViewById<View>(R.id.btnTambahLokasi)

        btnTambahLokasi.setOnClickListener {
            findNavController().navigate(
                R.id.action_lokasiSayaFragment_to_tambahLokasiFragment
            )
        }

        loadLokasiSaatIni()
        loadLokasiTersimpan()
    }

    private fun loadLokasiSaatIni() {

        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .collection("locations")
            .whereEqualTo("isSelected", true)
            .get()
            .addOnSuccessListener { result ->

                if (result.isEmpty) {
                    tvLokasiSaatIni.text = "Belum ada lokasi dipilih"
                    return@addOnSuccessListener
                }

                val doc = result.documents[0]

                val nama = doc.getString("namaLokasi") ?: ""
                val alamat = doc.getString("alamat") ?: ""
                val patokan = doc.getString("patokan") ?: ""

                tvLokasiSaatIni.text =
                    """
                    $nama
                    $alamat
                    Patokan: $patokan
                    """.trimIndent()
            }
    }

    private fun loadLokasiTersimpan() {

        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .collection("locations")
            .get()
            .addOnSuccessListener { result ->

                listLokasi.clear()

                for (doc in result) {

                    val lokasi =
                        doc.toObject(Lokasi::class.java)

                    lokasi.id = doc.id

                    listLokasi.add(lokasi)
                }

                lokasiAdapter.notifyDataSetChanged()
            }

            .addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    "Gagal memuat lokasi",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun pilihLokasi(
        lokasi: Lokasi
    ) {

        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .collection("locations")
            .get()
            .addOnSuccessListener { result ->

                for (doc in result) {
                    doc.reference.update(
                        "isSelected",
                        false
                    )
                }

                db.collection("users")
                    .document(uid)
                    .collection("locations")
                    .document(lokasi.id)
                    .update(
                        "isSelected",
                        true
                    )
                    .addOnSuccessListener {

                        // Sinkronkan alamat ke dokumen users
                        db.collection("users")
                            .document(uid)
                            .update(
                                "alamat",
                                lokasi.alamat
                            )
                            .addOnSuccessListener {

                                loadLokasiSaatIni()

                                Toast.makeText(
                                    requireContext(),
                                    "Lokasi berhasil dipilih",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
            }
    }

    private fun kirimLokasiKePemesanan(lokasi: Lokasi) {

        val hasil = Bundle().apply {
            putString("lokasiId", lokasi.id)
            putString("namaLokasi", lokasi.namaLokasi)
            putString("alamatLokasi", lokasi.alamat)
            putString("patokanLokasi", lokasi.patokan)
            putString("teleponLokasi", lokasi.telepon)
            putDouble("latitudeLokasi", lokasi.latitude)
            putDouble("longitudeLokasi", lokasi.longitude)
        }

        findNavController()
            .previousBackStackEntry
            ?.savedStateHandle
            ?.set("hasil_lokasi_pemesanan", hasil)

        findNavController().navigateUp()
    }

    // ===== FITUR BARU: Buka koordinat lokasi di aplikasi Google Maps =====
    private fun bukaGoogleMaps(
        lokasi: Lokasi
    ) {

        // Koordinat 0.0, 0.0 berarti lokasi manual belum diisi, jadi tidak dibuka di peta.
        if (lokasi.latitude == 0.0 && lokasi.longitude == 0.0) {
            Toast.makeText(
                requireContext(),
                "Koordinat lokasi belum tersedia",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // Format URI "geo:" ini dibaca langsung oleh app Google Maps
        // (atau app peta lain yang terpasang di device user).
        // Nama lokasi di-encode agar spasi, "&", dan tanda kurung tidak merusak URI.
        val namaAman = Uri.encode(lokasi.namaLokasi)
        val uri = Uri.parse(
            "geo:${lokasi.latitude},${lokasi.longitude}" +
                    "?q=${lokasi.latitude},${lokasi.longitude}($namaAman)"
        )

        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.google.android.apps.maps")

        // Kalau app Google Maps tidak terpasang, coba buka tanpa
        // setPackage supaya device bisa pilih app peta lain yang ada.
        if (intent.resolveActivity(requireContext().packageManager) != null) {

            startActivity(intent)

        } else {

            val intentUmum = Intent(Intent.ACTION_VIEW, uri)

            if (intentUmum.resolveActivity(requireContext().packageManager) != null) {

                startActivity(intentUmum)

            } else {

                Toast.makeText(
                    requireContext(),
                    "Tidak ada aplikasi peta yang terpasang",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}