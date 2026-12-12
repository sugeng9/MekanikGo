package com.example.mekanikgo.ui.payment.checkout

import com.example.mekanikgo.data.model.Payment
import com.example.mekanikgo.data.model.PaymentMethod

sealed class PaymentCheckoutUiState {
    object Idle : PaymentCheckoutUiState()
    object Loading : PaymentCheckoutUiState()
    data class MethodsLoaded(val methods: List<PaymentMethod>) : PaymentCheckoutUiState()
    data class Success(val payment: Payment) : PaymentCheckoutUiState()
    data class Error(val message: String) : PaymentCheckoutUiState()
}
