package com.example.mekanikgo.ui_mekanik.akun

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.mekanikgo.PilihAktorActivity
import com.example.mekanikgo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AkunMekanikFragment : Fragment(R.layout.fragment_akun_mekanik) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var imgProfil: ImageView
    private lateinit var tvNama: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvTelepon: TextView

    private lateinit var btnEdit: Button
    private lateinit var btnLogout: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        imgProfil = view.findViewById(R.id.imgProfil)
        tvNama = view.findViewById(R.id.tvNama)
        tvEmail = view.findViewById(R.id.tvEmail)
        tvTelepon = view.findViewById(R.id.tvTelepon)

        btnEdit = view.findViewById(R.id.btnEditProfil)
        btnLogout = view.findViewById(R.id.btnLogout)

        btnEdit.setOnClickListener {
            findNavController().navigate(R.id.editProfilMekanikFragment)
        }

        view.findViewById<View>(R.id.menuRiwayat).setOnClickListener {
            findNavController().navigate(R.id.riwayatPekerjaanFragment)
        }

        view.findViewById<View>(R.id.menuPassword).setOnClickListener {
            findNavController().navigate(R.id.ubahPasswordMekanikFragment)
        }

        view.findViewById<View>(R.id.menuBantuan).setOnClickListener {
            findNavController().navigate(R.id.pusatBantuanMekanikFragment)
        }

        view.findViewById<View>(R.id.menuPrivacy).setOnClickListener {
            findNavController().navigate(R.id.kebijakanPrivasiMekanikFragment)
        }

        btnLogout.setOnClickListener {
            auth.signOut()

            requireActivity()
                .getSharedPreferences("mekanik_session", Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()

            val intent = Intent(requireContext(), PilihAktorActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfil()
    }

    private fun loadProfil() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("mekanik")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists() || !isAdded) return@addOnSuccessListener

                tvNama.text = doc.getString("nama") ?: "-"
                tvEmail.text = doc.getString("email") ?: "-"
                tvTelepon.text = doc.getString("noTelepon") ?: "-"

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
    }
}
