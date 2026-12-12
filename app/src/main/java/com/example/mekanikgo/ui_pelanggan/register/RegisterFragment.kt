package com.example.mekanikgo.ui_pelanggan.register

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterFragment : Fragment(R.layout.fragment_register) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val etNama = view.findViewById<EditText>(R.id.etNama)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etPhone = view.findViewById<EditText>(R.id.etPhone)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = view.findViewById<EditText>(R.id.etConfirmPassword)
        val cbSetuju = view.findViewById<CheckBox>(R.id.cbSetuju)
        val btnDaftar = view.findViewById<Button>(R.id.btnDaftar)
        val btnKembaliLogin = view.findViewById<TextView>(R.id.btnKembaliLogin)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnKembaliLogin.setOnClickListener {
            findNavController().navigateUp()
        }

        btnDaftar.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (nama.isEmpty()) {
                etNama.error = "Masukkan nama lengkap"
                etNama.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                etEmail.error = "Masukkan email"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (phone.isEmpty()) {
                etPhone.error = "Masukkan nomor telepon"
                etPhone.requestFocus()
                return@setOnClickListener
            }

            if (password.length < 6) {
                etPassword.error = "Kata sandi minimal 6 karakter"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                etConfirmPassword.error = "Konfirmasi kata sandi tidak cocok"
                etConfirmPassword.requestFocus()
                return@setOnClickListener
            }

            if (!cbSetuju.isChecked) {
                Toast.makeText(
                    requireContext(),
                    "Anda harus menyetujui Syarat & Ketentuan",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            btnDaftar.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = auth.currentUser
                        val uid = firebaseUser?.uid ?: ""

                        val userData = hashMapOf<String, Any>(
                            "namaLengkap" to nama,
                            "email" to email,
                            "noTelepon" to phone,
                            "role" to "pelanggan",
                            "alamat" to "",
                            "tanggalLahir" to "",
                            "jenisKelamin" to "Laki-laki",
                            "waktuDibuat" to System.currentTimeMillis()
                        )

                        db.collection("users")
                            .document(uid)
                            .set(userData)
                            .addOnSuccessListener {
                                firebaseUser?.sendEmailVerification()
                                auth.signOut()

                                AlertDialog.Builder(requireContext())
                                    .setTitle("Pendaftaran Berhasil!")
                                    .setMessage(
                                        "Akun Anda berhasil dibuat. Silakan cek inbox/spam email Anda untuk melakukan verifikasi sebelum login."
                                    )
                                    .setPositiveButton("Ke Halaman Login") { dialog, _ ->
                                        dialog.dismiss()
                                        findNavController().navigateUp()
                                    }
                                    .setCancelable(false)
                                    .show()
                            }
                            .addOnFailureListener { e ->
                                btnDaftar.isEnabled = true
                                Toast.makeText(
                                    requireContext(),
                                    "Gagal menyimpan data pengguna: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    } else {
                        btnDaftar.isEnabled = true
                        Toast.makeText(
                            requireContext(),
                            task.exception?.message ?: "Gagal mendaftar. Silakan coba lagi.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }
}