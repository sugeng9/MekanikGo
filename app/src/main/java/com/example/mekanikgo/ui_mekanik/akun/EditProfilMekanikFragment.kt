package com.example.mekanikgo.ui_mekanik.akun

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.mekanikgo.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class EditProfilMekanikFragment : Fragment(R.layout.fragment_edit_profil_mekanik) {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var imgProfil: ImageView
    private lateinit var btnGantiFoto: ImageButton
    private lateinit var tvRatingMekanik: TextView
    private lateinit var tvPesananSelesai: TextView

    private lateinit var tilNama: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilTelepon: TextInputLayout
    private lateinit var etNama: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etTelepon: TextInputEditText

    private lateinit var rgSpesialisasi: RadioGroup
    private lateinit var rbMotor: RadioButton
    private lateinit var rbMobil: RadioButton
    private lateinit var rbKeduanya: RadioButton

    private lateinit var cbServisRingan: CheckBox
    private lateinit var cbGantiAki: CheckBox
    private lateinit var cbTambalBan: CheckBox
    private lateinit var cbKelistrikan: CheckBox
    private lateinit var cbMesin: CheckBox
    private lateinit var cbRem: CheckBox
    private lateinit var cbLainnya: CheckBox

    private lateinit var tilAreaLayanan: TextInputLayout
    private lateinit var etAreaLayanan: TextInputEditText
    private lateinit var spRadiusJangkauan: Spinner

    private lateinit var tilPengalaman: TextInputLayout
    private lateinit var etPengalaman: TextInputEditText
    private lateinit var tilBio: TextInputLayout
    private lateinit var etBio: TextInputEditText

    private lateinit var tilPassword: TextInputLayout
    private lateinit var etPassword: TextInputEditText

    private lateinit var btnSimpan: MaterialButton
    private lateinit var progressBar: ProgressBar

    private var selectedFotoUri: Uri? = null
    private var isFotoDeleted: Boolean = false

    private val radiusList = listOf(3, 5, 10, 15)

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedFotoUri = uri
            isFotoDeleted = false
            Glide.with(this)
                .load(uri)
                .circleCrop()
                .into(imgProfil)
            Toast.makeText(requireContext(), "Foto profil dipilih", Toast.LENGTH_SHORT).show()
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

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }

        // FOTO PROFIL
        imgProfil = view.findViewById(R.id.imgProfil)
        btnGantiFoto = view.findViewById(R.id.btnGantiFoto)

        // STATISTIK
        tvRatingMekanik = view.findViewById(R.id.tvRatingMekanik)
        tvPesananSelesai = view.findViewById(R.id.tvPesananSelesai)

        // PRIBADI
        tilNama = view.findViewById(R.id.tilNama)
        tilEmail = view.findViewById(R.id.tilEmail)
        tilTelepon = view.findViewById(R.id.tilTelepon)
        etNama = view.findViewById(R.id.etNama)
        etEmail = view.findViewById(R.id.etEmail)
        etTelepon = view.findViewById(R.id.etTelepon)

        // PROFESIONAL - SPESIALISASI
        rgSpesialisasi = view.findViewById(R.id.rgSpesialisasi)
        rbMotor = view.findViewById(R.id.rbMotor)
        rbMobil = view.findViewById(R.id.rbMobil)
        rbKeduanya = view.findViewById(R.id.rbKeduanya)

        // PROFESIONAL - LAYANAN
        cbServisRingan = view.findViewById(R.id.cbServisRingan)
        cbGantiAki = view.findViewById(R.id.cbGantiAki)
        cbTambalBan = view.findViewById(R.id.cbTambalBan)
        cbKelistrikan = view.findViewById(R.id.cbKelistrikan)
        cbMesin = view.findViewById(R.id.cbMesin)
        cbRem = view.findViewById(R.id.cbRem)
        cbLainnya = view.findViewById(R.id.cbLainnya)

        // PROFESIONAL - AREA & RADIUS
        tilAreaLayanan = view.findViewById(R.id.tilAreaLayanan)
        etAreaLayanan = view.findViewById(R.id.etAreaLayanan)
        spRadiusJangkauan = view.findViewById(R.id.spRadiusJangkauan)

        // PROFESIONAL - PENGALAMAN & BIO
        tilPengalaman = view.findViewById(R.id.tilPengalaman)
        etPengalaman = view.findViewById(R.id.etPengalaman)
        tilBio = view.findViewById(R.id.tilBio)
        etBio = view.findViewById(R.id.etBio)

        // KEAMANAN & SIMPAN
        tilPassword = view.findViewById(R.id.tilPassword)
        etPassword = view.findViewById(R.id.etPassword)
        btnSimpan = view.findViewById(R.id.btnSimpan)
        progressBar = view.findViewById(R.id.progressBar)

        // LISTENERS FOTO PROFIL (EDIT & HAPUS)
        imgProfil.setOnClickListener {
            bukaOpsiFotoProfil()
        }
        btnGantiFoto.setOnClickListener {
            bukaOpsiFotoProfil()
        }

        // SETUP SPINNER RADIUS
        val radiusAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            radiusList.map { "$it km" }
        )
        spRadiusJangkauan.adapter = radiusAdapter

        loadData()
        loadStatistikMekanik()

        btnSimpan.setOnClickListener {
            simpanPerubahan()
        }
    }

    private fun bukaOpsiFotoProfil() {
        val opsi = arrayOf("🖼️ Pilih dari Galeri", "🗑️ Hapus Foto Profil")

        AlertDialog.Builder(requireContext())
            .setTitle("Foto Profil Mekanik")
            .setItems(opsi) { dialog, which ->
                when (which) {
                    0 -> bukaGaleri()
                    1 -> hapusFotoProfil()
                }
            }
            .show()
    }

    private fun bukaGaleri() {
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

    private fun hapusFotoProfil() {
        selectedFotoUri = null
        isFotoDeleted = true
        imgProfil.setImageResource(R.drawable.ic_profile)
        Toast.makeText(requireContext(), "Foto profil dihapus", Toast.LENGTH_SHORT).show()
    }

    private fun loadData() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("mekanik")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) return@addOnSuccessListener

                etNama.setText(doc.getString("nama") ?: "")
                etEmail.setText(doc.getString("email") ?: "")
                etTelepon.setText(doc.getString("noTelepon") ?: "")

                val fotoUrl = doc.getString("fotoProfil") ?: ""
                if (fotoUrl.isNotBlank()) {
                    Glide.with(this)
                        .load(fotoUrl)
                        .circleCrop()
                        .into(imgProfil)
                }

                // SPESIALISASI
                val vehicleType = doc.getString("vehicleType") ?: ""
                when {
                    vehicleType.equals("Motor", ignoreCase = true) -> rbMotor.isChecked = true
                    vehicleType.equals("Mobil", ignoreCase = true) -> rbMobil.isChecked = true
                    vehicleType.contains("Mobil", ignoreCase = true) && vehicleType.contains("Motor", ignoreCase = true) -> rbKeduanya.isChecked = true
                    vehicleType.equals("Keduanya", ignoreCase = true) -> rbKeduanya.isChecked = true
                    else -> rbMotor.isChecked = true
                }

                // LAYANAN (ARRAY/LIST)
                val services = doc.get("services") as? List<*>
                if (services != null) {
                    val serviceStrings = services.map { it.toString() }
                    cbServisRingan.isChecked = serviceStrings.contains("Servis Ringan")
                    cbGantiAki.isChecked = serviceStrings.contains("Ganti Aki")
                    cbTambalBan.isChecked = serviceStrings.contains("Tambal Ban")
                    cbKelistrikan.isChecked = serviceStrings.contains("Kelistrikan")
                    cbMesin.isChecked = serviceStrings.contains("Mesin")
                    cbRem.isChecked = serviceStrings.contains("Rem")
                    cbLainnya.isChecked = serviceStrings.contains("Lainnya")
                }

                // AREA LAYANAN
                etAreaLayanan.setText(doc.getString("serviceArea") ?: "")

                // RADIUS
                val radius = doc.getLong("serviceRadiusKm")?.toInt() ?: 5
                val indexRadius = radiusList.indexOf(radius)
                if (indexRadius >= 0) {
                    spRadiusJangkauan.setSelection(indexRadius)
                }

                // PENGALAMAN & BIO
                val expYears = doc.getLong("experienceYears")
                if (expYears != null) {
                    etPengalaman.setText(expYears.toString())
                }
                etBio.setText(doc.getString("bio") ?: "")
            }
    }

    private fun loadStatistikMekanik() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("pesanan")
            .whereEqualTo("mekanikId", uid)
            .get()
            .addOnSuccessListener { result ->
                val totalSelesai = result.documents.count {
                    it.getString("status").equals("selesai", ignoreCase = true)
                }
                tvPesananSelesai.text = "$totalSelesai Pesanan Selesai"

                // Rating disimpan di koleksi "rating" dengan ID = ID pesanan.
                // whereIn Firestore maksimal 30 nilai, jadi dipecah per 30.
                val daftarTugas = result.documents.map { it.id }.chunked(30).map { ids ->
                    db.collection("rating")
                        .whereIn(com.google.firebase.firestore.FieldPath.documentId(), ids)
                        .get()
                }

                com.google.android.gms.tasks.Tasks
                    .whenAllSuccess<com.google.firebase.firestore.QuerySnapshot>(daftarTugas)
                    .addOnSuccessListener { hasil ->
                        val daftarRating = hasil
                            .flatMap { it.documents }
                            .mapNotNull { it.getDouble("rating") }
                            .filter { it > 0 }

                        tvRatingMekanik.text = if (daftarRating.isNotEmpty()) {
                            String.format(
                                "\u2B50 %.1f / 5.0 (%d)",
                                daftarRating.average(),
                                daftarRating.size
                            )
                        } else {
                            "Belum ada rating"
                        }
                    }
                    .addOnFailureListener {
                        tvRatingMekanik.text = "Belum ada rating"
                    }
            }
            .addOnFailureListener {
                tvRatingMekanik.text = "Belum ada rating"
                tvPesananSelesai.text = "0 Pesanan Selesai"
            }
    }

    private fun simpanPerubahan() {
        val viewRoot = view ?: return
        val user = auth.currentUser ?: return
        val uid = user.uid

        tilNama.error = null
        tilEmail.error = null
        tilTelepon.error = null
        tilAreaLayanan.error = null
        tilPengalaman.error = null
        tilBio.error = null
        tilPassword.error = null

        val nama = etNama.text.toString().trim()
        val emailBaru = etEmail.text.toString().trim()
        val telepon = etTelepon.text.toString().trim()

        val vehicleType = when (rgSpesialisasi.checkedRadioButtonId) {
            R.id.rbMotor -> "Motor"
            R.id.rbMobil -> "Mobil"
            R.id.rbKeduanya -> "Motor & Mobil"
            else -> "Motor"
        }

        val selectedServices = ArrayList<String>()
        if (cbServisRingan.isChecked) selectedServices.add("Servis Ringan")
        if (cbGantiAki.isChecked) selectedServices.add("Ganti Aki")
        if (cbTambalBan.isChecked) selectedServices.add("Tambal Ban")
        if (cbKelistrikan.isChecked) selectedServices.add("Kelistrikan")
        if (cbMesin.isChecked) selectedServices.add("Mesin")
        if (cbRem.isChecked) selectedServices.add("Rem")
        if (cbLainnya.isChecked) selectedServices.add("Lainnya")

        val areaLayanan = etAreaLayanan.text.toString().trim()
        val radiusKm = radiusList[spRadiusJangkauan.selectedItemPosition]
        val expText = etPengalaman.text.toString().trim()
        val expYears = expText.toIntOrNull() ?: 0
        val bio = etBio.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // VALIDASI INPUT FORM
        if (nama.isEmpty()) {
            tilNama.error = "Nama lengkap tidak boleh kosong"
            return
        }

        if (emailBaru.isEmpty()) {
            tilEmail.error = "Email tidak boleh kosong"
            return
        }

        if (telepon.isEmpty()) {
            tilTelepon.error = "Nomor telepon tidak boleh kosong"
            return
        }

        if (selectedServices.isEmpty()) {
            Snackbar.make(viewRoot, "Pilih minimal 1 jenis layanan yang dikuasai!", Snackbar.LENGTH_LONG).show()
            return
        }

        if (areaLayanan.isEmpty()) {
            tilAreaLayanan.error = "Area layanan tidak boleh kosong"
            return
        }

        if (expText.isEmpty() || expYears < 0) {
            tilPengalaman.error = "Pengalaman bekerja tidak boleh negatif"
            return
        }

        if (bio.length > 150) {
            tilBio.error = "Bio maksimal 150 karakter"
            return
        }

        if (password.isEmpty()) {
            tilPassword.error = "Masukkan password konfirmasi Anda"
            return
        }

        btnSimpan.isEnabled = false
        progressBar.visibility = View.VISIBLE

        val credential = EmailAuthProvider.getCredential(user.email!!, password)

        user.reauthenticate(credential)
            .addOnSuccessListener {
                if (emailBaru != user.email) {
                    user.updateEmail(emailBaru)
                }

                val updateData = hashMapOf<String, Any>(
                    "nama" to nama,
                    "email" to emailBaru,
                    "noTelepon" to telepon,
                    "vehicleType" to vehicleType,
                    "services" to selectedServices,
                    "serviceArea" to areaLayanan,
                    "serviceRadiusKm" to radiusKm,
                    "experienceYears" to expYears,
                    "bio" to bio,
                    "updatedAt" to System.currentTimeMillis()
                )

                if (selectedFotoUri != null) {
                    updateData["fotoProfil"] = selectedFotoUri.toString()
                } else if (isFotoDeleted) {
                    updateData["fotoProfil"] = ""
                }

                db.collection("mekanik")
                    .document(uid)
                    .update(updateData)
                    .addOnSuccessListener {
                        btnSimpan.isEnabled = true
                        progressBar.visibility = View.GONE

                        val notifData = hashMapOf(
                            "userId" to uid,
                            "judul" to "Profil Profesional Diperbarui",
                            "pesan" to "Informasi pribadi & foto profil profesional Anda telah berhasil diperbarui.",
                            "kategori" to "akun",
                            "waktu" to System.currentTimeMillis(),
                            "dibaca" to false
                        )
                        db.collection("notifikasi").add(notifData)

                        Snackbar.make(viewRoot, "Profil profesional berhasil diperbarui!", Snackbar.LENGTH_LONG).show()
                        findNavController().navigateUp()
                    }
                    .addOnFailureListener { e ->
                        btnSimpan.isEnabled = true
                        progressBar.visibility = View.GONE
                        Snackbar.make(viewRoot, "Gagal memperbarui profil: ${e.localizedMessage}", Snackbar.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener {
                btnSimpan.isEnabled = true
                progressBar.visibility = View.GONE
                tilPassword.error = "Password konfirmasi salah"
                Snackbar.make(viewRoot, "Password konfirmasi tidak sesuai", Snackbar.LENGTH_LONG).show()
            }
    }
}
