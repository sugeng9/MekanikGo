package com.example.mekanikgo.ui.payment.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mekanikgo.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PaymentHistoryViewModel(
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PaymentHistoryUiState>(PaymentHistoryUiState.Idle)
    val uiState: StateFlow<PaymentHistoryUiState> = _uiState

    fun loadOrderPayments(orderId: String) {
        viewModelScope.launch {
            _uiState.value = PaymentHistoryUiState.Loading
            paymentRepository.getOrderPayments(orderId)
                .onSuccess { payments ->
                    _uiState.value = PaymentHistoryUiState.Success(payments)
                }
                .onFailure { error ->
                    _uiState.value = PaymentHistoryUiState.Error(error.localizedMessage ?: "Gagal memuat riwayat pembayaran.")
                }
        }
    }
}
