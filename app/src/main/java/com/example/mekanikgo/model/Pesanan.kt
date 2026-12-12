package com.example.mekanikgo.model

data class Pesanan(

    var documentId: String = "",

    var kodePesanan: String = "",

    var userId: String = "",

    var bengkelId: String = "",

    var namaBengkel: String = "",

    var alamatBengkel: String = "",

    var layanan: String = "",

    var merekKendaraan: String = "",

    var modelKendaraan: String = "",

    var nomorPolisi: String = "",

    var keluhan: String = "",

    var lokasi: String = "",

    var catatan: String = "",

    var tanggal: String = "",

    var jam: String = "",

    var status: String = "",

    var statusPembayaran: String = "",

    var waktuPesanan: Long = 0L,

    var fotoBengkel: String = "",

    var jamBuka: String = "",

    var jamTutup: String = ""
)
