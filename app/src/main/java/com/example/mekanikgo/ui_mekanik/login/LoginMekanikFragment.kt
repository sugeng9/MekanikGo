package com.example.mekanikgo.ui_mekanik.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.PilihAktorActivity
import com.example.mekanikgo.R
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginMekanikFragment : Fragment(R.layout.fragment_login_mekanik) {

    private lateinit var auth: FirebaseAuth

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var cbSetujuPrivasi: CheckBox
    private lateinit var tvBacaKebijakanPrivasi: TextView
    private lateinit var btnLogin: Button
    private var btnBack: ImageView? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()

        btnBack = view.findViewById(R.id.btnBackPilihPeran)
        etEmail = view.findViewById(R.id.etEmail)
        etPassword = view.findViewById(R.id.etPassword)
        cbSetujuPrivasi = view.findViewById(R.id.cbSetujuPrivasi)
        tvBacaKebijakanPrivasi = view.findViewById(R.id.tvBacaKebijakanPrivasi)
        btnLogin = view.findViewById(R.id.btnLogin)

        btnBack?.setOnClickListener {
            val intent = Intent(requireContext(), PilihAktorActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // TAUTAN BACA KEBIJAKAN PRIVASI
        tvBacaKebijakanPrivasi.setOnClickListener {
            findNavController().navigate(R.id.kebijakanPrivasiMekanikFragment)
        }

        // CHECKBOX PERSETUJUAN MEMPENGARUHI TOMBOL
        cbSetujuPrivasi.setOnCheckedChangeListener { _, isChecked ->
            btnLogin.isEnabled = isChecked
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Isi email dan password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!cbSetujuPrivasi.isChecked) {
                Toast.makeText(requireContext(), "Anda harus menyetujui Kebijakan Privasi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnLogin.isEnabled = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    if (!isAdded) return@addOnSuccessListener
                    val uid = auth.currentUser?.uid ?: return@addOnSuccessListener

                    FirebaseFirestore.getInstance()
                        .collection("mekanik")
                        .document(uid)
                        .get()
                        .addOnSuccessListener { doc ->
                            if (!isAdded) return@addOnSuccessListener
                            btnLogin.isEnabled = true

                            if (doc.exists()) {
                                val bengkelId = doc.getString("bengkelId") ?: ""

                                requireActivity()
                                    .getSharedPreferences("mekanik_session", 0)
                                    .edit()
                                    .putString("bengkelId", bengkelId)
                                    .apply()

                                Toast.makeText(requireContext(), "Login berhasil", Toast.LENGTH_SHORT).show()

                                findNavController().navigate(
                                    R.id.action_loginMekanikFragment_to_dashboardMekanikFragment,
                                    null,
                                    androidx.navigation.navOptions {
                                        popUpTo(R.id.loginMekanikFragment) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                )
                            } else {
                                auth.signOut()
                                Toast.makeText(
                                    requireContext(),
                                    "Akun ini tidak terdaftar sebagai mekanik",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                        .addOnFailureListener { e ->
                            if (!isAdded) return@addOnFailureListener
                            btnLogin.isEnabled = true
                            auth.signOut()
                            Toast.makeText(
                                requireContext(),
                                "Gagal mengambil data mekanik: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
                .addOnFailureListener { e ->
                    if (!isAdded) return@addOnFailureListener
                    btnLogin.isEnabled = true
                    Toast.makeText(
                        requireContext(),
                        "Email atau kata sandi salah: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}
