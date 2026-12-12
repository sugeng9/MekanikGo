package com.example.mekanikgo.data.model

data class Payment(
    val id: String,
    val orderId: String,
    val amount: Double,
    val methodCode: String,
    val methodName: String,
    val status: PaymentStatus,
    val proofUrl: String? = null,
    val note: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)
