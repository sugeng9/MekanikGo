package com.example.mekanikgo.model

data class Bengkel(

    var id: String = "",

    var namaBengkel: String = "",

    var alamat: String = "",

    var jamBuka: String = "",

    var jamTutup: String = "",

    var hariOperasional: String = "",

    var jenisBengkel: String = "",

    var layanan: List<String> = listOf(),

    var rating: Double = 0.0,

    var tentang: String = "",

    var fotoBengkel: String = ""

)