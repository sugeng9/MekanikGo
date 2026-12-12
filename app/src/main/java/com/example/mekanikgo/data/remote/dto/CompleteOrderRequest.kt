package com.example.mekanikgo.data.remote.dto

data class CompleteOrderRequest(
    val total_amount: Double,
    val note: String? = null
)
