package com.example.mekanikgo.ui_mekanik.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions

class ChatMekanikFragment : Fragment() {

    private val db =
        FirebaseFirestore.getInstance()

    private val auth =
        FirebaseAuth.getInstance()

    private lateinit var rvChat: RecyclerView
    private lateinit var tvTidakAdaChat: TextView
    private lateinit var btnMulaiChat: View
    private lateinit var btnHapusChat: View
    private lateinit var tvJudulChat: TextView
    private lateinit var layoutModePilih: View
    private lateinit var layoutMulaiChat: View
    private lateinit var tvPilihSemua: TextView
    private lateinit var tvBatalPilih: TextView

    private var modePilihChat = false

    private val chatTerpilih =
        mutableSetOf<String>()

    private var daftarChatSaatIni =
        mutableListOf<ChatItem>()

    private var chatAdapter:
            ChatListAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view =
            inflater.inflate(
                R.layout.fragment_chat_mekanik,
                container,
                false
            )

        rvChat =
            view.findViewById(
                R.id.rvChat
            )

        tvTidakAdaChat =
            view.findViewById(
                R.id.tvTidakAdaChat
            )

        btnMulaiChat =
            view.findViewById(
                R.id.btnMulaiChat
            )

        btnHapusChat =
            view.findViewById(
                R.id.btnHapusChat
            )

        tvJudulChat =
            view.findViewById(
                R.id.tvJudulChat
            )

        layoutModePilih =
            view.findViewById(
                R.id.layoutModePilih
            )

        layoutMulaiChat =
            view.findViewById(
                R.id.layoutMulaiChat
            )

        tvPilihSemua =
            view.findViewById(
                R.id.tvPilihSemua
            )

        tvBatalPilih =
            view.findViewById(
                R.id.tvBatalPilih
            )

        rvChat.layoutManager =
            LinearLayoutManager(
                requireContext()
            )

        val mekanikId =
            auth.currentUser?.uid

        if (mekanikId == null) {

            tvTidakAdaChat.visibility =
                View.VISIBLE

            tvTidakAdaChat.text =
                "Silakan login terlebih dahulu."

            btnMulaiChat.visibility =
                View.GONE

            btnHapusChat.visibility =
                View.GONE

            return view
        }

        loadDaftarChat(
            mekanikId
        )

        // =====================================================
        // TOMBOL +
        // =====================================================

        btnMulaiChat.setOnClickListener {

            if (!modePilihChat) {

                tampilkanPesananAktif(
                    mekanikId
                )
            }
        }

        // =====================================================
        // TOMBOL DELETE
        // =====================================================

        btnHapusChat.setOnClickListener {

            if (!modePilihChat) {

                masukModePilihChat()

            } else {

                hapusChatTerpilih(
                    mekanikId
                )
            }
        }

        // =====================================================
        // PILIH SEMUA
        // =====================================================

        tvPilihSemua.setOnClickListener {

            if (
                daftarChatSaatIni.isEmpty()
            ) {
                return@setOnClickListener
            }

            if (
                chatTerpilih.size ==
                daftarChatSaatIni.size
            ) {

                chatTerpilih.clear()

            } else {

                chatTerpilih.clear()

                daftarChatSaatIni.forEach { chat ->

                    chatTerpilih.add(
                        chat.pesananId
                    )
                }
            }

            chatAdapter?.notifyDataSetChanged()

            updateJudulPilih()
        }

        // =====================================================
        // BATAL
        // =====================================================

        tvBatalPilih.setOnClickListener {

            keluarModePilihChat()
        }

        return view
    }

    // =========================================================
    // LOAD DAFTAR CHAT
    // =========================================================

    private fun loadDaftarChat(
        mekanikId: String
    ) {

        db.collection("chats")
            .whereEqualTo(
                "mekanikId",
                mekanikId
            )
            .get()
            .addOnSuccessListener { result ->

                daftarChatSaatIni.clear()

                val chatItems =
                    mutableListOf<ChatItem>()

                val chatDocuments =
                    result.documents.filter { document ->

                        document.getBoolean(
                            "dihapusMekanik"
                        ) != true
                    }

                if (
                    chatDocuments.isEmpty()
                ) {

                    tampilkanEmptyState()

                    return@addOnSuccessListener
                }

                var jumlahDiproses =
                    chatDocuments.size

                for (chatDoc in chatDocuments) {

                    val pesananId =
                        chatDoc.id

                    val customerId =
                        chatDoc.getString(
                            "customerId"
                        ) ?: ""

                    val bengkelId =
                        chatDoc.getString(
                            "bengkelId"
                        ) ?: ""

                    if (
                        customerId.isEmpty() ||
                        bengkelId.isEmpty()
                    ) {

                        jumlahDiproses--

                        continue
                    }

                    loadDataSatuChat(
                        chatDoc,
                        mekanikId,
                        customerId,
                        bengkelId
                    ) { chatItem ->

                        chatItems.add(
                            chatItem
                        )

                        jumlahDiproses--

                        if (
                            jumlahDiproses == 0
                        ) {

                            chatItems.sortByDescending {
                                it.urutanWaktu
                            }

                            daftarChatSaatIni =
                                chatItems.toMutableList()

                            tampilkanChat(
                                daftarChatSaatIni
                            )
                        }
                    }
                }

                if (
                    jumlahDiproses == 0 &&
                    chatItems.isEmpty()
                ) {

                    tampilkanEmptyState()
                }
            }
            .addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    "Gagal memuat daftar chat.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // =========================================================
    // LOAD SATU CHAT
    // =========================================================

    private fun loadDataSatuChat(
        chatDoc: DocumentSnapshot,
        mekanikId: String,
        customerId: String,
        bengkelId: String,
        selesai: (ChatItem) -> Unit
    ) {

        val pesananId =
            chatDoc.id

        db.collection("users")
            .document(customerId)
            .get()
            .addOnSuccessListener { userDoc ->

                val namaPelanggan =
                    userDoc.getString(
                        "namaLengkap"
                    ) ?: "Pelanggan"

                db.collection("bengkel")
                    .document(bengkelId)
                    .get()
                    .addOnSuccessListener { bengkelDoc ->

                        val namaBengkel =
                            bengkelDoc.getString(
                                "namaBengkel"
                            ) ?: "Bengkel"

                        db.collection("pesanan")
                            .document(pesananId)
                            .get()
                            .addOnSuccessListener { pesananDoc ->

                                val namaLayanan =
                                    pesananDoc.getString(
                                        "layanan"
                                    ) ?: "-"

                                val kodePesanan =
                                    pesananDoc.getString(
                                        "kodePesanan"
                                    ) ?: "-"

                                db.collection("chats")
                                    .document(pesananId)
                                    .collection(
                                        "messages"
                                    )
                                    .orderBy(
                                        "waktu",
                                        Query.Direction.DESCENDING
                                    )
                                    .limit(1)
                                    .get()
                                    .addOnSuccessListener { pesanResult ->

                                        val pesanTerakhir =
                                            if (
                                                pesanResult.isEmpty
                                            ) {
                                                "Belum ada pesan."
                                            } else {
                                                pesanResult
                                                    .documents
                                                    .first()
                                                    .getString(
                                                        "isi"
                                                    )
                                                    ?: ""
                                            }

                                        val waktuTerakhir =
                                            if (
                                                pesanResult.isEmpty
                                            ) {
                                                0L
                                            } else {
                                                pesanResult
                                                    .documents
                                                    .first()
                                                    .getLong(
                                                        "waktu"
                                                    ) ?: 0L
                                            }

                                        selesai(
                                            ChatItem(
                                                pesananId =
                                                    pesananId,
                                                customerId =
                                                    customerId,
                                                mekanikId =
                                                    mekanikId,
                                                bengkelId =
                                                    bengkelId,
                                                namaPelanggan =
                                                    namaPelanggan,
                                                namaBengkel =
                                                    namaBengkel,
                                                namaLayanan =
                                                    namaLayanan,
                                                kodePesanan =
                                                    kodePesanan,
                                                pesanTerakhir =
                                                    pesanTerakhir,
                                                urutanWaktu =
                                                    waktuTerakhir
                                            )
                                        )
                                    }
                            }
                    }
            }
    }

    // =========================================================
    // EMPTY STATE
    // =========================================================

    private fun tampilkanEmptyState() {

        tvTidakAdaChat.visibility =
            View.VISIBLE

        tvTidakAdaChat.text =
            "Belum ada percakapan."

        rvChat.adapter =
            null
    }

    // =========================================================
    // TAMPILKAN DAFTAR CHAT
    // =========================================================

    private fun tampilkanChat(
        chatItems: List<ChatItem>
    ) {

        if (
            chatItems.isEmpty()
        ) {

            tampilkanEmptyState()

            return
        }

        tvTidakAdaChat.visibility =
            View.GONE

        chatAdapter =
            ChatListAdapter(
                chatItems,
                { chat ->

                    if (
                        modePilihChat
                    ) {

                        toggleChat(
                            chat.pesananId
                        )

                    } else {

                        bukaChat(
                            chat
                        )
                    }
                },
                { chat ->

                    if (
                        modePilihChat
                    ) {

                        toggleChat(
                            chat.pesananId
                        )
                    }
                },
                {
                    modePilihChat
                },
                chatTerpilih
            )

        rvChat.adapter =
            chatAdapter
    }

    // =========================================================
    // BUKA CHAT
    // =========================================================

    private fun bukaChat(
        chat: ChatItem
    ) {

        val bundle =
            Bundle().apply {

                putString(
                    "pesananId",
                    chat.pesananId
                )

                putString(
                    "userId",
                    chat.customerId
                )

                putString(
                    "mekanikId",
                    chat.mekanikId
                )

                putString(
                    "bengkelId",
                    chat.bengkelId
                )
            }

        findNavController().navigate(
            R.id.chatDetailMekanikFragment,
            bundle
        )
    }

    // =========================================================
    // MULAI CHAT DARI TUGAS AKTIF
    // =========================================================

    private fun tampilkanPesananAktif(
        mekanikId: String
    ) {

        db.collection("pesanan")
            .whereEqualTo(
                "status",
                "diproses"
            )
            .whereEqualTo(
                "mekanikId",
                mekanikId
            )
            .get()
            .addOnSuccessListener { result ->

                if (
                    result.isEmpty
                ) {

                    Toast.makeText(
                        requireContext(),
                        "Belum ada tugas aktif yang bisa digunakan untuk chat.",
                        Toast.LENGTH_LONG
                    ).show()

                    return@addOnSuccessListener
                }

                val dialogView =
                    LayoutInflater.from(
                        requireContext()
                    ).inflate(
                        R.layout.dialog_pilih_pesanan_chat,
                        null
                    )

                val rvPilihan =
                    dialogView.findViewById<RecyclerView>(
                        R.id.rvPilihanPesanan
                    )

                val adapter =
                    PilihanPesananAktifAdapter(
                        result.documents
                    ) { pesananDoc ->

                        mulaiChatDariPesanan(
                            pesananDoc,
                            mekanikId
                        )
                    }

                rvPilihan.layoutManager =
                    LinearLayoutManager(
                        requireContext()
                    )

                rvPilihan.adapter =
                    adapter

                AlertDialog.Builder(
                    requireContext()
                )
                    .setView(dialogView)
                    .setNegativeButton(
                        "Batal",
                        null
                    )
                    .show()
            }
            .addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    "Gagal memuat tugas aktif.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // =========================================================
    // MULAI CHAT DARI PESANAN AKTIF
    // =========================================================

    private fun mulaiChatDariPesanan(
        pesananDoc: DocumentSnapshot,
        mekanikId: String
    ) {

        val pesananId =
            pesananDoc.id

        val customerId =
            pesananDoc.getString(
                "userId"
            ) ?: ""

        val bengkelId =
            pesananDoc.getString(
                "bengkelId"
            ) ?: ""

        if (
            customerId.isEmpty() ||
            bengkelId.isEmpty()
        ) {

            Toast.makeText(
                requireContext(),
                "Data pelanggan tidak lengkap.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val chatRef =
            db.collection("chats")
                .document(pesananId)

        val chatData =
            hashMapOf(
                "customerId" to customerId,
                "mekanikId" to mekanikId,
                "bengkelId" to bengkelId,
                "pesananId" to pesananId,
                "dihapusMekanik" to false
            )

        chatRef
            .set(
                chatData,
                SetOptions.merge()
            )
            .addOnSuccessListener {

                val bundle =
                    Bundle().apply {

                        putString(
                            "pesananId",
                            pesananId
                        )

                        putString(
                            "userId",
                            customerId
                        )

                        putString(
                            "mekanikId",
                            mekanikId
                        )

                        putString(
                            "bengkelId",
                            bengkelId
                        )
                    }

                findNavController().navigate(
                    R.id.chatDetailMekanikFragment,
                    bundle
                )
            }
            .addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    "Gagal membuka chat.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // =========================================================
    // MASUK MODE PILIH
    // =========================================================

    private fun masukModePilihChat() {

        if (
            daftarChatSaatIni.isEmpty()
        ) {

            Toast.makeText(
                requireContext(),
                "Belum ada chat yang bisa dihapus.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        modePilihChat =
            true

        chatTerpilih.clear()

        tvJudulChat.text =
            "Pilih Chat"

        layoutModePilih.visibility =
            View.VISIBLE

        layoutMulaiChat.visibility =
            View.GONE

        chatAdapter?.notifyDataSetChanged()

        updateJudulPilih()
    }

    // =========================================================
    // KELUAR MODE PILIH
    // =========================================================

    private fun keluarModePilihChat() {

        modePilihChat =
            false

        chatTerpilih.clear()

        tvJudulChat.text =
            "Chat"

        layoutModePilih.visibility =
            View.GONE

        layoutMulaiChat.visibility =
            View.VISIBLE

        chatAdapter?.notifyDataSetChanged()
    }

    // =========================================================
    // PILIH CHAT
    // =========================================================

    private fun toggleChat(
        pesananId: String
    ) {

        if (
            chatTerpilih.contains(
                pesananId
            )
        ) {

            chatTerpilih.remove(
                pesananId
            )

        } else {

            chatTerpilih.add(
                pesananId
            )
        }

        chatAdapter?.notifyDataSetChanged()

        updateJudulPilih()
    }

    // =========================================================
    // UPDATE MODE PILIH
    // =========================================================

    private fun updateJudulPilih() {

        val jumlah =
            chatTerpilih.size

        tvPilihSemua.text =
            if (
                jumlah ==
                daftarChatSaatIni.size &&
                jumlah > 0
            ) {
                "Batalkan Semua"
            } else {
                "Pilih Semua"
            }

        tvJudulChat.text =
            if (jumlah > 0) {
                "$jumlah Chat Dipilih"
            } else {
                "Pilih Chat"
            }
    }

    // =========================================================
    // HAPUS CHAT TERPILIH
    // =========================================================

    private fun hapusChatTerpilih(
        mekanikId: String
    ) {

        if (
            chatTerpilih.isEmpty()
        ) {

            Toast.makeText(
                requireContext(),
                "Pilih chat yang ingin dihapus terlebih dahulu.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val jumlah =
            chatTerpilih.size

        val pesan =
            if (jumlah == 1) {
                "Hapus 1 percakapan dari daftar Chat kamu?"
            } else {
                "Hapus $jumlah percakapan dari daftar Chat kamu?"
            }

        AlertDialog.Builder(
            requireContext()
        )
            .setTitle(
                "Hapus percakapan?"
            )
            .setMessage(
                "$pesan\n\nPesan tetap aman dan tidak dihapus dari sisi pelanggan."
            )
            .setNegativeButton(
                "Batal",
                null
            )
            .setPositiveButton(
                "Hapus"
            ) { _, _ ->

                prosesHapusChat(
                    mekanikId
                )
            }
            .show()
    }

    // =========================================================
    // HANYA SEMBUNYIKAN CHAT DARI MEKANIK
    // =========================================================

    private fun prosesHapusChat(
        mekanikId: String
    ) {

        val ids =
            chatTerpilih.toList()

        val batch =
            db.batch()

        ids.forEach { pesananId ->

            val chatRef =
                db.collection("chats")
                    .document(pesananId)

            batch.set(
                chatRef,
                mapOf(
                    "dihapusMekanik" to true
                ),
                SetOptions.merge()
            )
        }

        batch.commit()
            .addOnSuccessListener {

                Toast.makeText(
                    requireContext(),
                    "Chat berhasil dihapus dari daftar kamu.",
                    Toast.LENGTH_SHORT
                ).show()

                chatTerpilih.clear()

                modePilihChat =
                    false

                tvJudulChat.text =
                    "Chat"

                layoutModePilih.visibility =
                    View.GONE

                layoutMulaiChat.visibility =
                    View.VISIBLE

                loadDaftarChat(
                    mekanikId
                )
            }
            .addOnFailureListener {

                Toast.makeText(
                    requireContext(),
                    "Gagal menghapus chat.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // =========================================================
    // MODEL CHAT
    // =========================================================

    data class ChatItem(
        val pesananId: String,
        val customerId: String,
        val mekanikId: String,
        val bengkelId: String,
        val namaPelanggan: String,
        val namaBengkel: String,
        val namaLayanan: String,
        val kodePesanan: String,
        val pesanTerakhir: String,
        val urutanWaktu: Long
    )

    // =========================================================
    // ADAPTER DAFTAR CHAT
    // =========================================================

    class ChatListAdapter(
        private val items: List<ChatItem>,
        private val onClick: (ChatItem) -> Unit,
        private val onCheck: (ChatItem) -> Unit,
        private val isSelectionMode: () -> Boolean,
        private val selectedIds: Set<String>
    ) : RecyclerView.Adapter<ChatListAdapter.ChatViewHolder>() {

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ChatViewHolder {

            val view =
                LayoutInflater.from(
                    parent.context
                ).inflate(
                    R.layout.item_chat_mekanik,
                    parent,
                    false
                )

            return ChatViewHolder(
                view
            )
        }

        override fun onBindViewHolder(
            holder: ChatViewHolder,
            position: Int
        ) {

            val item =
                items[position]

            holder.tvNamaChat.text =
                item.namaPelanggan

            holder.tvSubjudulChat.text =
                item.namaBengkel

            holder.tvPesananChat.text =
                "${item.namaLayanan} • ${item.kodePesanan}"

            holder.tvPesanTerakhir.text =
                item.pesanTerakhir

            holder.tvAvatarChat.text =
                item.namaPelanggan
                    .firstOrNull()
                    ?.uppercase()
                    ?: "P"

            val sedangPilih =
                isSelectionMode()

            holder.cbPilihChat.visibility =
                if (sedangPilih) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            holder.tvPanahChat.visibility =
                if (sedangPilih) {
                    View.GONE
                } else {
                    View.VISIBLE
                }

            holder.cbPilihChat.setOnCheckedChangeListener(
                null
            )

            holder.cbPilihChat.isChecked =
                selectedIds.contains(
                    item.pesananId
                )

            holder.cbPilihChat.setOnCheckedChangeListener { _, _ ->

                if (
                    isSelectionMode()
                ) {
                    onCheck(item)
                }
            }

            holder.chatItem.setOnClickListener {

                onClick(item)
            }
        }

        override fun getItemCount(): Int {
            return items.size
        }

        class ChatViewHolder(
            itemView: View
        ) : RecyclerView.ViewHolder(
            itemView
        ) {

            val chatItem: View =
                itemView.findViewById(
                    R.id.chatItem
                )

            val tvAvatarChat: TextView =
                itemView.findViewById(
                    R.id.tvAvatarChat
                )

            val tvNamaChat: TextView =
                itemView.findViewById(
                    R.id.tvNamaChat
                )

            val tvSubjudulChat: TextView =
                itemView.findViewById(
                    R.id.tvSubjudulChat
                )

            val tvPesananChat: TextView =
                itemView.findViewById(
                    R.id.tvPesananChat
                )

            val tvPesanTerakhir: TextView =
                itemView.findViewById(
                    R.id.tvPesanTerakhir
                )

            val cbPilihChat: CheckBox =
                itemView.findViewById(
                    R.id.cbPilihChat
                )

            val tvPanahChat: TextView =
                itemView.findViewById(
                    R.id.tvPanahChat
                )
        }
    }

    // =========================================================
    // ADAPTER PILIH TUGAS AKTIF
    // =========================================================

    class PilihanPesananAktifAdapter(
        private val items: List<DocumentSnapshot>,
        private val onClick: (
            DocumentSnapshot
        ) -> Unit
    ) : RecyclerView.Adapter<PilihanPesananAktifAdapter.ViewHolder>() {

        class ViewHolder(
            itemView: View
        ) : RecyclerView.ViewHolder(
            itemView
        ) {

            val tvBengkel: TextView =
                itemView.findViewById(
                    R.id.tvBengkel
                )

            val tvLayanan: TextView =
                itemView.findViewById(
                    R.id.tvLayanan
                )

            val tvKode: TextView =
                itemView.findViewById(
                    R.id.tvKode
                )

            val tvStatus: TextView =
                itemView.findViewById(
                    R.id.tvStatus
                )
        }

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ViewHolder {

            val view =
                LayoutInflater.from(
                    parent.context
                ).inflate(
                    R.layout.item_pilih_pesanan_chat,
                    parent,
                    false
                )

            return ViewHolder(
                view
            )
        }

        override fun onBindViewHolder(
            holder: ViewHolder,
            position: Int
        ) {

            val pesanan =
                items[position]

            holder.tvBengkel.text =
                pesanan.getString(
                    "namaBengkel"
                ) ?: "Bengkel"

            holder.tvLayanan.text =
                pesanan.getString(
                    "layanan"
                ) ?: "-"

            holder.tvKode.text =
                pesanan.getString(
                    "kodePesanan"
                ) ?: "-"

            holder.tvStatus.text =
                "Sedang diproses"

            holder.itemView.setOnClickListener {
                onClick(
                    pesanan
                )
            }
        }

        override fun getItemCount(): Int {
            return items.size
        }
    }
}