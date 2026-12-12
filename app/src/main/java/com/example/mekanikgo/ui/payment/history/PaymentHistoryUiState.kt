package com.example.mekanikgo.ui.payment.history

import com.example.mekanikgo.data.model.Payment

sealed class PaymentHistoryUiState {
    object Idle : PaymentHistoryUiState()
    object Loading : PaymentHistoryUiState()
    data class Success(val payments: List<Payment>) : PaymentHistoryUiState()
    data class Error(val message: String) : PaymentHistoryUiState()
}
