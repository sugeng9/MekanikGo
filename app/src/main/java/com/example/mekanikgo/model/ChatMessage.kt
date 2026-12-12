package com.example.mekanikgo.model

data class ChatMessage(
    val pengirimId: String = "",
    val penerimaId: String = "",
    val isi: String = "",
    val waktu: Long = 0L,
    val dibaca: Boolean = false
)