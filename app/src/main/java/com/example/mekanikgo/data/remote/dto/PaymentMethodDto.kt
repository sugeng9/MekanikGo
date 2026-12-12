package com.example.mekanikgo.data.remote.dto

import com.example.mekanikgo.data.model.PaymentMethod

data class PaymentMethodDto(
    val id: String? = null,
    val code: String? = null,
    val name: String? = null,
    val account_number: String? = null,
    val bank_name: String? = null,
    val account_holder: String? = null,
    val description: String? = null,
    val is_active: Boolean? = true
) {
    fun toDomain(): PaymentMethod {
        return PaymentMethod(
            id = id ?: "",
            code = code ?: "cash",
            name = name ?: "Tunai (COD)",
            accountNumber = account_number,
            bankName = bank_name,
            accountHolder = account_holder,
            description = description,
            isActive = is_active ?: true
        )
    }
}
