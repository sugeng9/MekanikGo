package com.example.mekanikgo.ui.payment.tagihan

import com.example.mekanikgo.data.model.Payment

sealed class TagihanPelangganUiState {
    object Idle : TagihanPelangganUiState()
    object Loading : TagihanPelangganUiState()
    data class Success(val payment: Payment) : TagihanPelangganUiState()
    data class Error(val message: String) : TagihanPelangganUiState()
}
