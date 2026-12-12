package com.example.mekanikgo.model

data class HelpReport(
    val id: String = "",
    val mechanicId: String = "",
    val kategori: String = "",
    val judul: String = "",
    val deskripsi: String = "",
    val status: String = "Menunggu",
    val createdAt: Long = System.currentTimeMillis()
)
