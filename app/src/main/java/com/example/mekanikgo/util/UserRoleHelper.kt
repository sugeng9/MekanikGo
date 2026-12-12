package com.example.mekanikgo.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.example.mekanikgo.MainActivity
import com.example.mekanikgo.ui_mekanik.MekanikActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object UserRoleHelper {

    enum class Role {
        PELANGGAN,
        MEKANIK,
        BELUM_LOGIN
    }

    /**
     * Memeriksa aktor/role pengguna yang sedang login di Firebase Auth & Firestore.
     * Jika terdaftar di koleksi "mekanik", maka role = MEKANIK.
     * Jika tidak, maka role = PELANGGAN.
     */
    fun cekRolePengguna(onResult: (Role) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            onResult(Role.BELUM_LOGIN)
            return
        }

        val uid = user.uid
        val db = FirebaseFirestore.getInstance()

        db.collection("mekanik").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    onResult(Role.MEKANIK)
                } else {
                    onResult(Role.PELANGGAN)
                }
            }
            .addOnFailureListener {
                onResult(Role.PELANGGAN)
            }
    }

    /**
     * Mengarahkan pengguna otomatis ke Activity yang sesuai berdasarkan rolenya.
     */
    fun arahkanSesuaiRole(context: Context) {
        cekRolePengguna { role ->
            val targetClass = when (role) {
                Role.MEKANIK -> MekanikActivity::class.java
                Role.PELANGGAN, Role.BELUM_LOGIN -> MainActivity::class.java
            }

            val intent = Intent(context, targetClass)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            context.startActivity(intent)

            if (context is Activity && !context.isFinishing) {
                context.finish()
            }
        }
    }
}
