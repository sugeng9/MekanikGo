package com.example.mekanikgo.ui.payment.transfer

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mekanikgo.repository.PaymentRepository
import com.example.mekanikgo.util.FileUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class DetailTransferViewModel(
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailTransferUiState>(DetailTransferUiState.Idle)
    val uiState: StateFlow<DetailTransferUiState> = _uiState

    private var selectedFile: File? = null
    private var selectedMimeType: String? = null
    private var isUploading = false

    fun onFileSelected(context: Context, uri: Uri) {
        when (val result = FileUtils.validateAndPrepareFile(context, uri)) {
            is FileUtils.FileValidationResult.Valid -> {
                selectedFile = result.file
                selectedMimeType = result.mimeType
                _uiState.value = DetailTransferUiState.FileSelected(
                    file = result.file,
                    fileName = result.file.name,
                    mimeType = result.mimeType
                )
            }
            is FileUtils.FileValidationResult.Invalid -> {
                _uiState.value = DetailTransferUiState.Error(result.reason)
            }
        }
    }

    fun uploadProof(paymentId: String) {
        val file = selectedFile
        val mime = selectedMimeType
        if (file == null || mime.isNullOrEmpty()) {
            _uiState.value = DetailTransferUiState.Error("Silakan pilih file bukti transfer terlebih dahulu.")
            return
        }

        if (isUploading) return
        isUploading = true

        viewModelScope.launch {
            _uiState.value = DetailTransferUiState.Uploading
            val multipartPart = FileUtils.fileToMultipartBody(file, mime)
            paymentRepository.uploadPaymentProof(paymentId, multipartPart)
                .onSuccess { payment ->
                    isUploading = false
                    _uiState.value = DetailTransferUiState.Success(payment)
                }
                .onFailure { error ->
                    isUploading = false
                    _uiState.value = DetailTransferUiState.Error(error.localizedMessage ?: "Gagal mengunggah bukti transfer.")
                }
        }
    }
}
