package com.example.mekanikgo.ui.payment.tagihan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mekanikgo.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TagihanPelangganViewModel(
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<TagihanPelangganUiState>(TagihanPelangganUiState.Idle)
    val uiState: StateFlow<TagihanPelangganUiState> = _uiState

    fun loadTagihan(orderId: String) {
        viewModelScope.launch {
            _uiState.value = TagihanPelangganUiState.Loading
            paymentRepository.getOrderPayments(orderId)
                .onSuccess { payments ->
                    val activePayment = payments.firstOrNull()
                    if (activePayment != null) {
                        _uiState.value = TagihanPelangganUiState.Success(activePayment)
                    } else {
                        _uiState.value = TagihanPelangganUiState.Error("Tagihan tidak ditemukan untuk pesanan ini.")
                    }
                }
                .onFailure { error ->
                    _uiState.value = TagihanPelangganUiState.Error(error.localizedMessage ?: "Gagal memuat tagihan.")
                }
        }
    }
}
