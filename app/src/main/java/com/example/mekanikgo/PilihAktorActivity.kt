package com.example.mekanikgo

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.mekanikgo.ui_mekanik.MekanikActivity
import com.example.mekanikgo.util.UserRoleHelper
import com.google.firebase.auth.FirebaseAuth

class PilihAktorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Jika pengguna sudah login, arahkan otomatis berdasarkan role
        if (FirebaseAuth.getInstance().currentUser != null) {
            UserRoleHelper.arahkanSesuaiRole(this)
            return
        }

        setContentView(R.layout.activity_pilih_aktor)

        val btnPelanggan = findViewById<View>(R.id.btnMasukPelanggan)
        val btnMekanik = findViewById<View>(R.id.btnMasukMekanik)

        btnPelanggan.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        btnMekanik.setOnClickListener {
            val intent = Intent(this, MekanikActivity::class.java)
            startActivity(intent)
        }
    }
}
