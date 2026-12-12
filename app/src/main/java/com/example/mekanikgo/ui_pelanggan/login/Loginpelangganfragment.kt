package com.example.mekanikgo.ui_pelanggan.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.PilihAktorActivity
import com.example.mekanikgo.R
import com.google.firebase.auth.FirebaseAuth

class Loginpelangganfragment : Fragment() {

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_login_pelanggan,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()

        val sharedPreferences =
            requireContext().getSharedPreferences(
                "MekanikGoPrefs",
                Context.MODE_PRIVATE
            )

        val btnBack = view.findViewById<ImageView>(R.id.btnBackPilihPeran)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)
        val btnRegister = view.findViewById<TextView>(R.id.btnRegister)
        val tvLupaPassword = view.findViewById<TextView>(R.id.tvLupaPassword)
        val cbIngatSaya = view.findViewById<CheckBox>(R.id.cbIngatSaya)

        btnBack?.setOnClickListener {
            val intent = Intent(requireContext(), PilihAktorActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        val emailTersimpan = sharedPreferences.getString("email", "")
        if (!emailTersimpan.isNullOrEmpty()) {
            etEmail.setText(emailTersimpan)
            cbIngatSaya.isChecked = true
        }

        tvLupaPassword.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                etEmail.error = "Masukkan email terlebih dahulu"
                Toast.makeText(
                    requireContext(),
                    "Masukkan email yang terdaftar",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(
                            requireContext(),
                            "Link reset kata sandi telah dikirim ke email Anda",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Gagal mengirim link reset kata sandi: ${task.exception?.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Isi email dan password",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            btnLogin.isEnabled = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (!isAdded) return@addOnCompleteListener
                    btnLogin.isEnabled = true

                    if (task.isSuccessful) {
                        val user = auth.currentUser

                        if (user != null) {
                            user.reload().addOnCompleteListener {
                                if (!isAdded) return@addOnCompleteListener

                                if (user.isEmailVerified) {
                                    proceedLogin(email, cbIngatSaya.isChecked, sharedPreferences)
                                } else {
                                    AlertDialog.Builder(requireContext())
                                        .setTitle("Email Belum Diverifikasi")
                                        .setMessage("Email Anda belum diverifikasi di inbox. Apakah Anda ingin tetap masuk atau mengirim ulang link verifikasi?")
                                        .setPositiveButton("Lanjut Masuk") { dialog, _ ->
                                            proceedLogin(email, cbIngatSaya.isChecked, sharedPreferences)
                                            dialog.dismiss()
                                        }
                                        .setNeutralButton("Kirim Ulang Link") { dialog, _ ->
                                            user.sendEmailVerification().addOnCompleteListener { sendTask ->
                                                if (sendTask.isSuccessful) {
                                                    Toast.makeText(requireContext(), "Email verifikasi berhasil dikirim ulang", Toast.LENGTH_LONG).show()
                                                } else {
                                                    Toast.makeText(requireContext(), "Gagal mengirim email: ${sendTask.exception?.localizedMessage}", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                            dialog.dismiss()
                                        }
                                        .setNegativeButton("Batal") { dialog, _ ->
                                            auth.signOut()
                                            dialog.dismiss()
                                        }
                                        .show()
                                }
                            }
                        } else {
                            Toast.makeText(requireContext(), "Gagal mendapatkan data akun", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        val errorMsg = task.exception?.localizedMessage ?: "Email atau password salah"
                        Toast.makeText(
                            requireContext(),
                            "Gagal Login: $errorMsg",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        btnRegister.setOnClickListener {
            findNavController().navigate(
                R.id.action_loginFragment_to_registerFragment
            )
        }
    }

    private fun proceedLogin(
        email: String,
        rememberMe: Boolean,
        sharedPreferences: android.content.SharedPreferences
    ) {
        if (!isAdded) return

        if (rememberMe) {
            sharedPreferences.edit().putString("email", email).apply()
        } else {
            sharedPreferences.edit().remove("email").apply()
        }

        Toast.makeText(
            requireContext(),
            "Login berhasil",
            Toast.LENGTH_SHORT
        ).show()

        try {
            findNavController().navigate(
                R.id.action_loginFragment_to_homeFragment,
                null,
                androidx.navigation.NavOptions.Builder()
                    .setPopUpTo(R.id.loginFragment, true)
                    .setLaunchSingleTop(true)
                    .build()
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
