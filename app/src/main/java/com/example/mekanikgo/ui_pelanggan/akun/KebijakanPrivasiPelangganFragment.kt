package com.example.mekanikgo.ui_pelanggan.akun

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R

class KebijakanPrivasiPelangganFragment : Fragment(R.layout.fragment_kebijakan_privasi_pelanggan) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}
