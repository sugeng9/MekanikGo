package com.example.mekanikgo.ui.payment.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mekanikgo.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PaymentCheckoutViewModel(
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PaymentCheckoutUiState>(PaymentCheckoutUiState.Idle)
    val uiState: StateFlow<PaymentCheckoutUiState> = _uiState

    private var isSubmitting = false

    fun loadPaymentMethods() {
        viewModelScope.launch {
            _uiState.value = PaymentCheckoutUiState.Loading
            paymentRepository.getPaymentMethods()
                .onSuccess { methods ->
                    _uiState.value = PaymentCheckoutUiState.MethodsLoaded(methods)
                }
                .onFailure { error ->
                    _uiState.value = PaymentCheckoutUiState.Error(error.localizedMessage ?: "Gagal memuat metode pembayaran.")
                }
        }
    }

    fun submitPayment(orderId: String, methodCode: String, amount: Double) {
        if (isSubmitting) return
        isSubmitting = true

        viewModelScope.launch {
            _uiState.value = PaymentCheckoutUiState.Loading
            paymentRepository.createPayment(orderId, methodCode, amount)
                .onSuccess { payment ->
                    isSubmitting = false
                    _uiState.value = PaymentCheckoutUiState.Success(payment)
                }
                .onFailure { error ->
                    isSubmitting = false
                    _uiState.value = PaymentCheckoutUiState.Error(error.localizedMessage ?: "Gagal memproses pembayaran.")
                }
        }
    }
}
