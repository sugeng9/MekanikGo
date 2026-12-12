package com.example.mekanikgo.model

data class FaqItem(
    val id: Int,
    val kategori: String,
    val pertanyaan: String,
    val jawaban: String,
    var isExpanded: Boolean = false
)
