package com.example.mekanikgo.ui.payment.transfer

import com.example.mekanikgo.data.model.Payment
import java.io.File

sealed class DetailTransferUiState {
    object Idle : DetailTransferUiState()
    data class FileSelected(val file: File, val fileName: String, val mimeType: String) : DetailTransferUiState()
    object Uploading : DetailTransferUiState()
    data class Success(val payment: Payment) : DetailTransferUiState()
    data class Error(val message: String) : DetailTransferUiState()
}
