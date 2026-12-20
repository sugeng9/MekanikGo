package com.example.mekanikgo.ui_pelanggan.akun

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.mekanikgo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.mekanikgo.network.ProfilePhotoUploader
import com.example.mekanikgo.network.ProfilePhotoClient

class EditProfilPelangganFragment : Fragment(R.layout.fragment_edit_profil_pelanggan) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var etNama: EditText
    private lateinit var etEmail: EditText
    private lateinit var etTelepon: EditText
    private lateinit var etAlamat: EditText
    private lateinit var etTanggalLahir: EditText
    private lateinit var spJenisKelamin: Spinner

    private lateinit var imgProfil: ImageView
    private lateinit var btnGantiFoto: ImageButton

    private lateinit var btnSimpan: Button
    private lateinit var btnBack: ImageView

    private var fotoProfilUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            fotoProfilUri = uri
            Glide.with(this)
                .load(uri)
                .circleCrop()
                .into(imgProfil)
            Toast.makeText(requireContext(), "Foto profil terpilih", Toast.LENGTH_SHORT).show()
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            pickImageLauncher.launch("image/*")
        } else {
            pickImageLauncher.launch("image/*")
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        imgProfil = view.findViewById(R.id.imgProfil)
        btnGantiFoto = view.findViewById(R.id.btnGantiFoto)

        etNama = view.findViewById(R.id.etNama)
        etEmail = view.findViewById(R.id.etEmail)
        etTelepon = view.findViewById(R.id.etTelepon)
        etAlamat = view.findViewById(R.id.etAlamat)
        etTanggalLahir = view.findViewById(R.id.etTanggalLahir)
        spJenisKelamin = view.findViewById(R.id.spJenisKelamin)

        btnSimpan = view.findViewById(R.id.btnSimpan)
        btnBack = view.findViewById(R.id.btnBack)

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Laki-laki", "Perempuan")
        )

        spJenisKelamin.adapter = adapter

        loadProfil()
        loadAlamatTerpilih()

        btnGantiFoto.setOnClickListener {
            bukaGaleriDenganIzin()
        }

        imgProfil.setOnClickListener {
            bukaGaleriDenganIzin()
        }

        etTanggalLahir.setOnClickListener {
            pilihTanggal()
        }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnSimpan.setOnClickListener {
            simpanProfil()
        }
    }

    private fun bukaGaleriDenganIzin() {
        val permissionNeeded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(requireContext(), permissionNeeded) == PackageManager.PERMISSION_GRANTED) {
            pickImageLauncher.launch("image/*")
        } else {
            requestPermissionLauncher.launch(permissionNeeded)
        }
    }

    private fun loadProfil() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) return@addOnSuccessListener

                etNama.setText(doc.getString("namaLengkap") ?: "")
                etEmail.setText(doc.getString("email") ?: "")
                etTelepon.setText(doc.getString("noTelepon") ?: "")
                etAlamat.setText(doc.getString("alamat") ?: "")
                etTanggalLahir.setText(doc.getString("tanggalLahir") ?: "")

                val fotoUrl = doc.getString("fotoProfil") ?: ""
                if (fotoUrl.isNotBlank()) {
                    Glide.with(this)
                        .load(fotoUrl)
                        .circleCrop()
                        .into(imgProfil)
                }

                val jk = doc.getString("jenisKelamin") ?: ""
                if (jk == "Perempuan") {
                    spJenisKelamin.setSelection(1)
                } else {
                    spJenisKelamin.setSelection(0)
                }
            }
    }

    private fun loadAlamatTerpilih() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .collection("locations")
            .whereEqualTo("isSelected", true)
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    etAlamat.setText("")
                    return@addOnSuccessListener
                }

                val alamat = result.documents[0].getString("alamat") ?: ""
                etAlamat.setText(alamat)
            }
    }

    private fun pilihTanggal() {
        val calendar = Calendar.getInstance()

        val dialog = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                calendar.set(year, month, day)

                val format = SimpleDateFormat(
                    "dd MMMM yyyy",
                    Locale("id", "ID")
                )

                etTanggalLahir.setText(
                    format.format(calendar.time)
                )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        dialog.show()
    }


    private fun simpanProfil() {
        val user = auth.currentUser ?: return
        val uid = user.uid

        val data: MutableMap<String, Any> = hashMapOf(
            "namaLengkap" to etNama.text.toString().trim(),
            "email" to etEmail.text.toString().trim(),
            "noTelepon" to etTelepon.text.toString().trim(),
            "tanggalLahir" to etTanggalLahir.text.toString().trim(),
            "jenisKelamin" to spJenisKelamin.selectedItem.toString()
        )

        btnSimpan.isEnabled = false

        fun simpanKeFirestore() {
            db.collection("users")
                .document(uid)
                .update(data)
                .addOnSuccessListener {
                    val notifAkun = hashMapOf(
                        "userId" to uid,
                        "judul" to "Profil Berhasil Diperbarui",
                        "pesan" to "Informasi profil akun Anda telah berhasil diperbarui.",
                        "kategori" to "akun",
                        "waktu" to System.currentTimeMillis(),
                        "dibaca" to false
                    )

                    db.collection("notifikasi").add(notifAkun)

                    Toast.makeText(
                        requireContext(),
                        "Profil berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()

                    findNavController().navigateUp()
                }
                .addOnFailureListener {
                    btnSimpan.isEnabled = true

                    Toast.makeText(
                        requireContext(),
                        "Gagal memperbarui profil",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }

        // Jika tidak memilih foto baru, langsung simpan data profil.
        if (fotoProfilUri == null) {
            simpanKeFirestore()
            return
        }

        // Ambil Firebase ID Token untuk autentikasi ke Cloudflare Worker.
        user.getIdToken(false)
            .addOnSuccessListener { tokenResult ->

                val token = tokenResult.token

                if (token.isNullOrBlank()) {
                    btnSimpan.isEnabled = true

                    Toast.makeText(
                        requireContext(),
                        "Token autentikasi tidak tersedia.",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@addOnSuccessListener
                }

                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val fotoPart = ProfilePhotoUploader.createMultipart(
                            requireContext(),
                            fotoProfilUri!!
                        )

                        val response = ProfilePhotoClient.api.uploadFotoProfil(
                            "Bearer $token",
                            fotoPart
                        )

                        if (!response.success || response.fotoProfil.isNullOrBlank()) {
                            throw Exception(
                                response.message ?: "Gagal mengunggah foto profil."
                            )
                        }

                        // Simpan URL foto dari Supabase ke Firestore.
                        data["fotoProfil"] = response.fotoProfil

                        simpanKeFirestore()

                    } catch (e: Exception) {
                        btnSimpan.isEnabled = true

                        Toast.makeText(
                            requireContext(),
                            "Gagal mengunggah foto: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            .addOnFailureListener {
                btnSimpan.isEnabled = true

                Toast.makeText(
                    requireContext(),
                    "Gagal mendapatkan token autentikasi.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

}
