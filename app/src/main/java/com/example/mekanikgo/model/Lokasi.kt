package com.example.mekanikgo.model

data class Lokasi(

    var id: String = "",

    var namaLokasi: String = "",

    var alamat: String = "",

    var patokan: String = "",

    var telepon: String = "",

    var isSelected: Boolean = false,

    // Koordinat GPS (opsional). Diisi otomatis kalau user memakai
    // tombol "Gunakan Lokasi Saat Ini" saat menambah lokasi.
    // Kalau 0.0, berarti lokasi diisi manual tanpa GPS.
    var latitude: Double = 0.0,

    var longitude: Double = 0.0
)