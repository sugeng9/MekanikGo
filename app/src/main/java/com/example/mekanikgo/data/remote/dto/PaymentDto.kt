package com.example.mekanikgo.data.remote.dto

import com.example.mekanikgo.data.model.Payment
import com.example.mekanikgo.data.model.PaymentStatus

data class PaymentDto(
    val id: String? = null,
    val order_id: String? = null,
    val amount: Double? = null,
    val method_code: String? = null,
    val method_name: String? = null,
    val status: String? = null,
    val proof_url: String? = null,
    val note: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null
) {
    fun toDomain(): Payment {
        return Payment(
            id = id ?: "",
            orderId = order_id ?: "",
            amount = amount ?: 0.0,
            methodCode = method_code ?: "cash",
            methodName = method_name ?: "Tunai (COD)",
            status = PaymentStatus.fromApiValue(status),
            proofUrl = proof_url,
            note = note,
            createdAt = created_at,
            updatedAt = updated_at
        )
    }
}
