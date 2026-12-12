package com.example.mekanikgo.ui_pelanggan.akun

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.mekanikgo.PilihAktorActivity
import com.example.mekanikgo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AkunPelangganFragment : Fragment(R.layout.fragment_akun_pelanggan) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var imgProfil: ImageView
    private lateinit var tvNama: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvTelepon: TextView
    private lateinit var tvAlamat: TextView
    private lateinit var tvTanggalLahir: TextView
    private lateinit var tvJenisKelamin: TextView

    private lateinit var btnEditProfil: Button
    private lateinit var btnLogout: Button

    private lateinit var menuRiwayat: View
    private lateinit var menuPassword: LinearLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        imgProfil = view.findViewById(R.id.imgProfil)
        tvNama = view.findViewById(R.id.tvNama)
        tvEmail = view.findViewById(R.id.tvEmail)
        tvTelepon = view.findViewById(R.id.tvTelepon)
        tvAlamat = view.findViewById(R.id.tvAlamat)
        tvTanggalLahir = view.findViewById(R.id.tvTanggalLahir)
        tvJenisKelamin = view.findViewById(R.id.tvJenisKelamin)

        btnEditProfil = view.findViewById(R.id.btnEditProfil)
        btnLogout = view.findViewById(R.id.btnLogout)

        btnEditProfil.setOnClickListener {
            findNavController().navigate(
                R.id.action_akunFragment_to_editProfilFragment
            )
        }

        btnLogout.setOnClickListener {
            auth.signOut()

            requireContext()
                .getSharedPreferences("MekanikGoPrefs", Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()

            val intent = Intent(requireContext(), PilihAktorActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        menuRiwayat = view.findViewById(R.id.menuRiwayat)
        menuRiwayat.setOnClickListener {
            findNavController().navigate(
                R.id.action_akunFragment_to_riwayatPesananFragment
            )
        }

        menuPassword = view.findViewById(R.id.menuPassword)
        menuPassword.setOnClickListener {
            findNavController().navigate(
                R.id.action_akunFragment_to_ubahPasswordFragment
            )
        }

        val menuBantuan = view.findViewById<View>(R.id.menuBantuan)
        menuBantuan?.setOnClickListener {
            findNavController().navigate(
                R.id.action_akunFragment_to_pusatBantuanPelangganFragment
            )
        }

        val menuPrivacy = view.findViewById<View>(R.id.menuPrivacy)
        menuPrivacy?.setOnClickListener {
            findNavController().navigate(
                R.id.action_akunFragment_to_kebijakanPrivasiPelangganFragment
            )
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfil()
    }

    private fun loadProfil() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists() || !isAdded) return@addOnSuccessListener

                tvNama.text = doc.getString("namaLengkap") ?: "-"
                tvEmail.text = doc.getString("email") ?: "-"
                tvTelepon.text = doc.getString("noTelepon") ?: "-"
                tvAlamat.text = doc.getString("alamat")?.takeIf { it.isNotBlank() } ?: "Belum diisi"
                tvTanggalLahir.text = doc.getString("tanggalLahir")?.takeIf { it.isNotBlank() } ?: "Belum diisi"
                tvJenisKelamin.text = doc.getString("jenisKelamin")?.takeIf { it.isNotBlank() } ?: "Belum diisi"

                val fotoUrl = doc.getString("fotoProfil") ?: ""
                if (fotoUrl.isNotBlank()) {
                    Glide.with(this)
                        .load(fotoUrl)
                        .circleCrop()
                        .placeholder(R.drawable.ic_profile)
                        .error(R.drawable.ic_profile)
                        .into(imgProfil)
                } else {
                    imgProfil.setImageResource(R.drawable.ic_profile)
                }
            }
            .addOnFailureListener {
                if (!isAdded) return@addOnFailureListener
                tvNama.text = "-"
                tvEmail.text = "-"
                tvTelepon.text = "-"
                tvAlamat.text = "Belum diisi"
                tvTanggalLahir.text = "Belum diisi"
                tvJenisKelamin.text = "Belum diisi"
            }
    }
}
