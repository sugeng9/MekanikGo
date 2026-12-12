package com.example.mekanikgo.ui_pelanggan.chat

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

class ChatPelangganFragment : Fragment() {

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
                R.layout.fragment_chat_pelanggan,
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

        val uid =
            auth.currentUser?.uid

        if (uid == null) {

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

        loadDaftarChat(uid)

        // MULAI CHAT
        btnMulaiChat.setOnClickListener {

            if (!modePilihChat) {

                tampilkanPilihanPesanan(
                    uid
                )
            }
        }

        // TOMBOL DELETE
        btnHapusChat.setOnClickListener {

            if (!modePilihChat) {

                masukModePilihChat()

            } else {

                hapusChatTerpilih(
                    uid
                )
            }
        }

        // PILIH SEMUA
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

        // BATAL
        tvBatalPilih.setOnClickListener {

            keluarModePilihChat()
        }

        return view
    }

    // =========================================================
    // LOAD DAFTAR CHAT
    // =========================================================

    private fun loadDaftarChat(
        customerId: String
    ) {

        db.collection("chats")
            .whereEqualTo(
                "customerId",
                customerId
            )
            .get()
            .addOnSuccessListener { result ->

                daftarChatSaatIni.clear()

                val chatItems =
                    mutableListOf<ChatItem>()

                if (result.isEmpty) {

                    tampilkanEmptyState()

                    return@addOnSuccessListener
                }

                var jumlahDiproses = 0

                val chatDocuments =
                    result.documents.filter { document ->

                        document.getBoolean(
                            "dihapusCustomer"
                        ) != true
                    }

                if (chatDocuments.isEmpty()) {

                    tampilkanEmptyState()

                    return@addOnSuccessListener
                }

                for (chatDoc in chatDocuments) {

                    val pesananId =
                        chatDoc.id

                    val mekanikId =
                        chatDoc.getString(
                            "mekanikId"
                        ) ?: ""

                    val bengkelId =
                        chatDoc.getString(
                            "bengkelId"
                        ) ?: ""

                    if (
                        mekanikId.isEmpty() ||
                        bengkelId.isEmpty()
                    ) {
                        continue
                    }

                    jumlahDiproses++

                    loadDataSatuChat(
                        customerId,
                        chatDoc,
                        mekanikId,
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
        customerId: String,
        chatDoc: DocumentSnapshot,
        mekanikId: String,
        bengkelId: String,
        selesai: (ChatItem) -> Unit
    ) {

        val pesananId =
            chatDoc.id

        db.collection("mekanik")
            .document(mekanikId)
            .get()
            .addOnSuccessListener { mekanikDoc ->

                val namaMekanik =
                    mekanikDoc.getString(
                        "namaLengkap"
                    )
                        ?: mekanikDoc.getString(
                            "nama"
                        )
                        ?: "Mekanik"

                db.collection("bengkel")
                    .document(bengkelId)
                    .get()
                    .addOnSuccessListener { bengkelDoc ->

                        val namaBengkel =
                            bengkelDoc.getString(
                                "namaBengkel"
                            )
                                ?: "Bengkel"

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
                                                namaMekanik =
                                                    namaMekanik,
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
    // TAMPILKAN CHAT
    // =========================================================

    private fun tampilkanChat(
        chatItems: List<ChatItem>
    ) {

        if (chatItems.isEmpty()) {

            tampilkanEmptyState()

            return
        }

        tvTidakAdaChat.visibility =
            View.GONE

        chatAdapter =
            ChatListAdapter(
                chatItems,
                { chat ->

                    if (modePilihChat) {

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

                    if (modePilihChat) {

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
            R.id.chatDetailPelangganFragment,
            bundle
        )
    }

    // =========================================================
    // MASUK MODE PILIH
    // =========================================================

    private fun masukModePilihChat() {

        if (daftarChatSaatIni.isEmpty()) {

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
    // PILIH / BATAL PILIH CHAT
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
    // UPDATE JUDUL PILIH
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

        if (jumlah > 0) {

            tvJudulChat.text =
                "$jumlah Chat Dipilih"

        } else {

            tvJudulChat.text =
                "Pilih Chat"
        }
    }

    // =========================================================
    // HAPUS CHAT YANG DIPILIH
    // =========================================================

    private fun hapusChatTerpilih(
        customerId: String
    ) {

        if (chatTerpilih.isEmpty()) {

            Toast.makeText(
                requireContext(),
                "Pilih chat yang ingin dihapus terlebih dahulu.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val jumlah =
            chatTerpilih.size

        val pesanKonfirmasi =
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
                "$pesanKonfirmasi\n\nPesan tetap aman dan tidak dihapus dari sisi mekanik."
            )
            .setNegativeButton(
                "Batal",
                null
            )
            .setPositiveButton(
                "Hapus"
            ) { _, _ ->

                prosesHapusChat(
                    customerId
                )
            }
            .show()
    }

    // =========================================================
    // PROSES HAPUS CHAT CUSTOMER
    // =========================================================

    private fun prosesHapusChat(
        customerId: String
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
                    "dihapusCustomer" to true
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

                val customer =
                    auth.currentUser?.uid

                if (
                    customer != null
                ) {
                    loadDaftarChat(
                        customer
                    )
                }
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
    // MULAI CHAT DARI PESANAN
    // =========================================================

    private fun tampilkanPilihanPesanan(
        customerId: String
    ) {

        db.collection("pesanan")
            .whereEqualTo(
                "userId",
                customerId
            )
            .whereEqualTo(
                "status",
                "diproses"
            )
            .get()
            .addOnSuccessListener { result ->

                val daftarPesanan =
                    result.documents.filter { doc ->

                        val mekanikId =
                            doc.getString(
                                "mekanikId"
                            ) ?: ""

                        mekanikId.isNotEmpty()
                    }

                if (
                    daftarPesanan.isEmpty()
                ) {

                    Toast.makeText(
                        requireContext(),
                        "Belum ada pesanan yang sedang diproses.",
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
                    PilihanPesananAdapter(
                        daftarPesanan
                    ) { pesananDoc ->

                        bukaChatDariPesanan(
                            pesananDoc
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
                    "Gagal memuat pesanan.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // =========================================================
    // BUKA CHAT DARI PESANAN
    // =========================================================

    private fun bukaChatDariPesanan(
        pesananDoc: DocumentSnapshot
    ) {

        val pesananId =
            pesananDoc.id

        val customerId =
            auth.currentUser?.uid ?: ""

        val mekanikId =
            pesananDoc.getString(
                "mekanikId"
            ) ?: ""

        val bengkelId =
            pesananDoc.getString(
                "bengkelId"
            ) ?: ""

        if (
            customerId.isEmpty() ||
            mekanikId.isEmpty() ||
            bengkelId.isEmpty()
        ) {

            Toast.makeText(
                requireContext(),
                "Data chat pesanan tidak lengkap.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // Kalau sebelumnya chat ini pernah disembunyikan
        // oleh customer, tampilkan kembali saat chat dimulai lagi.
        db.collection("chats")
            .document(pesananId)
            .set(
                mapOf(
                    "customerId" to customerId,
                    "mekanikId" to mekanikId,
                    "bengkelId" to bengkelId,
                    "pesananId" to pesananId,
                    "dihapusCustomer" to false
                ),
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
                    R.id.chatDetailPelangganFragment,
                    bundle
                )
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
        val namaMekanik: String,
        val namaBengkel: String,
        val namaLayanan: String,
        val kodePesanan: String,
        val pesanTerakhir: String,
        val urutanWaktu: Long
    )

    // =========================================================
    // ADAPTER CHAT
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
                    R.layout.item_chat_pelanggan,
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
                item.namaMekanik

            holder.tvSubjudulChat.text =
                item.namaBengkel

            holder.tvPesananChat.text =
                "${item.namaLayanan} • ${item.kodePesanan}"

            holder.tvPesanTerakhir.text =
                item.pesanTerakhir

            holder.tvAvatarChat.text =
                item.namaMekanik
                    .firstOrNull()
                    ?.uppercase()
                    ?: "M"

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
    // ADAPTER PILIH PESANAN
    // =========================================================

    class PilihanPesananAdapter(
        private val items: List<DocumentSnapshot>,
        private val onClick: (
            DocumentSnapshot
        ) -> Unit
    ) : RecyclerView.Adapter<PilihanPesananAdapter.ViewHolder>() {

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