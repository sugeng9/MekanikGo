package com.example.mekanikgo.data.model

data class PaymentMethod(
    val id: String,
    val code: String, // e.g. "cash", "bank_transfer"
    val name: String, // e.g. "Tunai (COD)", "Transfer Bank Manual"
    val accountNumber: String? = null,
    val bankName: String? = null,
    val accountHolder: String? = null,
    val description: String? = null,
    val isActive: Boolean = true
)
