package com.example.mekanikgo.ui_pelanggan.akun

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UbahPasswordPelangganFragment :
    Fragment(R.layout.fragment_ubah_password_pelanggan) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var etPasswordLama: EditText
    private lateinit var etPasswordBaru: EditText
    private lateinit var etKonfirmasiPassword: EditText

    private lateinit var btnSimpanPassword: Button
    private lateinit var btnResetViaEmail: Button
    private lateinit var tvInfoEmailTerdaftar: TextView
    private lateinit var btnBack: ImageView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etPasswordLama = view.findViewById(R.id.etPasswordLama)
        etPasswordBaru = view.findViewById(R.id.etPasswordBaru)
        etKonfirmasiPassword = view.findViewById(R.id.etKonfirmasiPassword)

        btnSimpanPassword = view.findViewById(R.id.btnSimpanPassword)
        btnResetViaEmail = view.findViewById(R.id.btnResetViaEmail)
        tvInfoEmailTerdaftar = view.findViewById(R.id.tvInfoEmailTerdaftar)
        btnBack = view.findViewById(R.id.btnBack)

        val userEmail = auth.currentUser?.email ?: ""
        if (userEmail.isNotBlank()) {
            tvInfoEmailTerdaftar.text = "Link verifikasi akan dikirim ke email terdaftar: $userEmail"
        }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnSimpanPassword.setOnClickListener {
            ubahPassword()
        }

        btnResetViaEmail.setOnClickListener {
            kirimVerifikasiResetEmail(userEmail)
        }
    }

    private fun ubahPassword() {
        val user = auth.currentUser
        if (user == null || user.email == null) {
            Toast.makeText(
                requireContext(),
                "Pengguna belum login",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val passwordLama = etPasswordLama.text.toString().trim()
        val passwordBaru = etPasswordBaru.text.toString().trim()
        val konfirmasi = etKonfirmasiPassword.text.toString().trim()

        if (passwordLama.isEmpty() || passwordBaru.isEmpty() || konfirmasi.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Semua data harus diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (passwordBaru.length < 6) {
            Toast.makeText(
                requireContext(),
                "Password baru minimal 6 karakter",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (passwordBaru != konfirmasi) {
            Toast.makeText(
                requireContext(),
                "Konfirmasi password tidak sesuai",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnSimpanPassword.isEnabled = false

        val credential = EmailAuthProvider.getCredential(
            user.email!!,
            passwordLama
        )

        user.reauthenticate(credential)
            .addOnSuccessListener {
                user.updatePassword(passwordBaru)
                    .addOnSuccessListener {
                        btnSimpanPassword.isEnabled = true

                        val notifAkun = hashMapOf(
                            "userId" to user.uid,
                            "judul" to "Kata Sandi Berhasil Diubah",
                            "pesan" to "Kata sandi akun Anda telah berhasil diperbarui. Jika bukan Anda yang melakukan perubahan ini, segera amankan akun Anda.",
                            "kategori" to "akun",
                            "waktu" to System.currentTimeMillis(),
                            "dibaca" to false
                        )
                        db.collection("notifikasi").add(notifAkun)

                        Toast.makeText(
                            requireContext(),
                            "Password berhasil diubah",
                            Toast.LENGTH_SHORT
                        ).show()

                        findNavController().navigateUp()
                    }
                    .addOnFailureListener { e ->
                        btnSimpanPassword.isEnabled = true
                        Toast.makeText(
                            requireContext(),
                            "Gagal mengubah password: ${e.localizedMessage}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
            .addOnFailureListener {
                btnSimpanPassword.isEnabled = true
                Toast.makeText(
                    requireContext(),
                    "Password lama salah. Gunakan tombol verifikasi email jika lupa.",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun kirimVerifikasiResetEmail(email: String) {
        if (email.isBlank()) {
            Toast.makeText(requireContext(), "Email akun tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        btnResetViaEmail.isEnabled = false

        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                btnResetViaEmail.isEnabled = true

                val user = auth.currentUser
                if (user != null) {
                    val notifAkun = hashMapOf(
                        "userId" to user.uid,
                        "judul" to "Verifikasi Reset Sandi Dikirim",
                        "pesan" to "Link verifikasi reset kata sandi telah dikirim ke email terdaftar Anda ($email). Cek inbox/spam email Anda.",
                        "kategori" to "akun",
                        "waktu" to System.currentTimeMillis(),
                        "dibaca" to false
                    )
                    db.collection("notifikasi").add(notifAkun)
                }

                AlertDialog.Builder(requireContext())
                    .setTitle("Email Verifikasi Dikirim")
                    .setMessage("Link verifikasi reset password telah dikirim ke email terdaftar:\n$email\n\nSilakan cek inbox atau folder spam email Anda untuk memperbarui kata sandi.")
                    .setPositiveButton("Mengerti") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
            .addOnFailureListener { e ->
                btnResetViaEmail.isEnabled = true
                Toast.makeText(
                    requireContext(),
                    "Gagal mengirim email: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
