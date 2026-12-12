package com.example.mekanikgo.data.remote.dto

data class CreatePaymentRequest(
    val method_code: String,
    val amount: Double
)
