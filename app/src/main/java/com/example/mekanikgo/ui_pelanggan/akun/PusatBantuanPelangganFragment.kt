package com.example.mekanikgo.ui_pelanggan.akun

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mekanikgo.R

class PusatBantuanPelangganFragment : Fragment(R.layout.fragment_pusat_bantuan_pelanggan) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val btnChatWA = view.findViewById<Button>(R.id.btnChatWA)
        val btnTeleponHelpdesk = view.findViewById<Button>(R.id.btnTeleponHelpdesk)

        val cardFaq1 = view.findViewById<View>(R.id.cardFaq1)
        val tvJawabanFaq1 = view.findViewById<TextView>(R.id.tvJawabanFaq1)
        val arrowFaq1 = view.findViewById<ImageView>(R.id.arrowFaq1)

        val cardFaq2 = view.findViewById<View>(R.id.cardFaq2)
        val tvJawabanFaq2 = view.findViewById<TextView>(R.id.tvJawabanFaq2)
        val arrowFaq2 = view.findViewById<ImageView>(R.id.arrowFaq2)

        val cardFaq3 = view.findViewById<View>(R.id.cardFaq3)
        val tvJawabanFaq3 = view.findViewById<TextView>(R.id.tvJawabanFaq3)
        val arrowFaq3 = view.findViewById<ImageView>(R.id.arrowFaq3)

        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }

        // CHAT WHATSAPP HELPDESK
        btnChatWA?.setOnClickListener {
            val noWa = "6281234567890"
            val pesan = "Halo Tim Helpdesk MekanikGo, saya butuh bantuan mengenai pemesanan."
            val url = "https://api.whatsapp.com/send?phone=$noWa&text=${Uri.encode(pesan)}"
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(requireContext(), "Aplikasi WhatsApp tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        }

        // TELEPON CALL CENTER
        btnTeleponHelpdesk?.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:081234567890"))
            startActivity(intent)
        }

        // TOGGLE FAQ ACCORDION 1
        cardFaq1?.setOnClickListener {
            toggleFaq(tvJawabanFaq1, arrowFaq1)
        }

        // TOGGLE FAQ ACCORDION 2
        cardFaq2?.setOnClickListener {
            toggleFaq(tvJawabanFaq2, arrowFaq2)
        }

        // TOGGLE FAQ ACCORDION 3
        cardFaq3?.setOnClickListener {
            toggleFaq(tvJawabanFaq3, arrowFaq3)
        }
    }

    private fun toggleFaq(tvJawaban: TextView, arrowIcon: ImageView) {
        if (tvJawaban.visibility == View.VISIBLE) {
            tvJawaban.visibility = View.GONE
            arrowIcon.rotation = 0f
        } else {
            tvJawaban.visibility = View.VISIBLE
            arrowIcon.rotation = 180f
        }
    }
}
