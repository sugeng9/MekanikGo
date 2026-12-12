package com.example.mekanikgo.ui_mekanik.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.ChatAdapter
import com.example.mekanikgo.model.ChatMessage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions

class ChatDetailMekanikFragment : Fragment() {

    private val db =
        FirebaseFirestore.getInstance()

    private val auth =
        FirebaseAuth.getInstance()

    private lateinit var rvPesan: RecyclerView
    private lateinit var etPesan: EditText
    private lateinit var btnKirim: ImageButton
    private lateinit var tvNamaChat: TextView

    private lateinit var adapter: ChatAdapter

    private var pesananId = ""
    private var customerId = ""
    private var mekanikId = ""
    private var bengkelId = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_chat_detail_mekanik,
            container,
            false
        )

        rvPesan =
            view.findViewById(R.id.rvPesan)

        etPesan =
            view.findViewById(R.id.etPesan)

        btnKirim =
            view.findViewById(R.id.btnKirim)

        tvNamaChat =
            view.findViewById(R.id.tvNamaChat)

        val btnBack =
            view.findViewById<ImageButton>(
                R.id.btnBack
            )

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        mekanikId =
            auth.currentUser?.uid ?: ""

        pesananId =
            arguments?.getString(
                "pesananId"
            ) ?: ""

        customerId =
            arguments?.getString(
                "userId"
            ) ?: ""

        bengkelId =
            arguments?.getString(
                "bengkelId"
            ) ?: ""

        if (
            mekanikId.isEmpty() ||
            customerId.isEmpty() ||
            pesananId.isEmpty()
        ) {

            Toast.makeText(
                requireContext(),
                "Data chat tidak lengkap.",
                Toast.LENGTH_SHORT
            ).show()

            findNavController().popBackStack()

            return view
        }

        adapter =
            ChatAdapter(mekanikId)

        rvPesan.layoutManager =
            LinearLayoutManager(
                requireContext()
            ).apply {
                stackFromEnd = true
            }

        rvPesan.adapter =
            adapter

        loadNamaPelanggan()
        listenPesan()

        btnKirim.setOnClickListener {
            kirimPesan()
        }

        return view
    }

    // =========================================================
    // NAMA PELANGGAN
    // =========================================================

    private fun loadNamaPelanggan() {

        db.collection("users")
            .document(customerId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    return@addOnSuccessListener
                }

                val nama =
                    document.getString(
                        "namaLengkap"
                    ) ?: "Pelanggan"

                tvNamaChat.text =
                    nama
            }
    }

    // =========================================================
    // MEMUAT PESAN REALTIME
    // =========================================================

    private fun listenPesan() {

        db.collection("chats")
            .document(pesananId)
            .collection("messages")
            .orderBy(
                "waktu",
                Query.Direction.ASCENDING
            )
            .addSnapshotListener { result, error ->

                if (error != null) {

                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat pesan.",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@addSnapshotListener
                }

                val data =
                    result?.documents
                        ?.mapNotNull { document ->

                            document.toObject(
                                ChatMessage::class.java
                            )
                        }
                        ?: emptyList()

                adapter.setMessages(data)

                markPesanSebagaiDibaca(
                    result?.documents ?: emptyList()
                )

                if (data.isNotEmpty()) {

                    rvPesan.scrollToPosition(
                        data.size - 1
                    )
                }
            }
    }

    private fun markPesanSebagaiDibaca(
        documents: List<com.google.firebase.firestore.DocumentSnapshot>
    ) {

        val batch =
            db.batch()

        var adaPerubahan = false

        for (document in documents) {

            val penerimaId =
                document.getString(
                    "penerimaId"
                ) ?: ""

            val dibaca =
                document.getBoolean(
                    "dibaca"
                ) ?: false

            if (
                penerimaId == mekanikId &&
                !dibaca
            ) {

                batch.update(
                    document.reference,
                    "dibaca",
                    true
                )

                adaPerubahan = true
            }
        }

        if (adaPerubahan) {

            batch.commit()
        }
    }

    // =========================================================
    // KIRIM PESAN
    // =========================================================

    private fun kirimPesan() {

        val isi =
            etPesan.text
                .toString()
                .trim()

        if (isi.isEmpty()) {
            return
        }

        val message =
            hashMapOf(
                "pengirimId" to mekanikId,
                "penerimaId" to customerId,
                "isi" to isi,
                "waktu" to System.currentTimeMillis(),
                "dibaca" to false
            )

        val chatRef =
            db.collection("chats")
                .document(pesananId)

        val chatData =
            hashMapOf(
                "customerId" to customerId,
                "mekanikId" to mekanikId,
                "bengkelId" to bengkelId,
                "pesananId" to pesananId
            )

        chatRef
            .set(
                chatData,
                SetOptions.merge()
            )
            .addOnSuccessListener {

                chatRef
                    .collection("messages")
                    .add(message)
                    .addOnSuccessListener {

                        etPesan.text.clear()
                    }
                    .addOnFailureListener {

                        Toast.makeText(
                            requireContext(),
                            "Pesan gagal dikirim.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
            .addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    "Gagal membuat ruang chat.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}