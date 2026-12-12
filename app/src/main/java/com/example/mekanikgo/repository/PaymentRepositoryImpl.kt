package com.example.mekanikgo.repository

import com.example.mekanikgo.data.model.Payment
import com.example.mekanikgo.data.model.PaymentMethod
import com.example.mekanikgo.data.remote.api.PaymentApi
import com.example.mekanikgo.data.remote.dto.BaseResponse
import com.example.mekanikgo.data.remote.dto.CompleteOrderRequest
import com.example.mekanikgo.data.remote.dto.CreatePaymentRequest
import com.example.mekanikgo.data.remote.dto.ErrorResponse
import com.google.gson.Gson
import okhttp3.MultipartBody
import retrofit2.Response

class PaymentRepositoryImpl(
    private val paymentApi: PaymentApi
) : PaymentRepository {

    override suspend fun getPaymentMethods(): Result<List<PaymentMethod>> {
        return safeApiCall {
            val response = paymentApi.getPaymentMethods()
            processResponse(response) { listDto ->
                listDto?.map { it.toDomain() } ?: emptyList()
            }
        }
    }

    override suspend fun completeOrderAndCreateInvoice(
        orderId: String,
        totalAmount: Double,
        note: String?
    ): Result<Payment> {
        return safeApiCall {
            val request = CompleteOrderRequest(total_amount = totalAmount, note = note)
            val response = paymentApi.completeOrderAndCreateInvoice(orderId, request)
            processResponse(response) { dto ->
                dto?.toDomain() ?: throw Exception("Data tagihan tidak ditemukan")
            }
        }
    }

    override suspend fun getOrderPayments(orderId: String): Result<List<Payment>> {
        return safeApiCall {
            val response = paymentApi.getOrderPayments(orderId)
            processResponse(response) { listDto ->
                listDto?.map { it.toDomain() } ?: emptyList()
            }
        }
    }

    override suspend fun createPayment(
        orderId: String,
        methodCode: String,
        amount: Double
    ): Result<Payment> {
        return safeApiCall {
            val request = CreatePaymentRequest(method_code = methodCode, amount = amount)
            val response = paymentApi.createPayment(orderId, request)
            processResponse(response) { dto ->
                dto?.toDomain() ?: throw Exception("Gagal membuat pembayaran")
            }
        }
    }

    override suspend fun uploadPaymentProof(
        paymentId: String,
        proofFile: MultipartBody.Part
    ): Result<Payment> {
        return safeApiCall {
            val response = paymentApi.uploadPaymentProof(paymentId, proofFile)
            processResponse(response) { dto ->
                dto?.toDomain() ?: throw Exception("Gagal mengunggah bukti pembayaran")
            }
        }
    }

    override suspend fun confirmCashPayment(paymentId: String): Result<Payment> {
        return safeApiCall {
            val response = paymentApi.confirmCashPayment(paymentId)
            processResponse(response) { dto ->
                dto?.toDomain() ?: throw Exception("Gagal mengonfirmasi pembayaran tunai")
            }
        }
    }

    private inline fun <T, R> processResponse(
        response: Response<BaseResponse<T>>,
        transform: (T?) -> R
    ): R {
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.status) {
                return transform(body.data)
            } else {
                throw Exception(body?.message ?: "Terjadi kesalahan pada server")
            }
        } else {
            val errorMsg = parseErrorMessage(response)
            throw Exception(errorMsg)
        }
    }

    private fun <T> parseErrorMessage(response: Response<T>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrEmpty()) {
                val parsed = Gson().fromJson(errorBody, ErrorResponse::class.java)
                val validationErrors = parsed.errors?.values?.flatten()?.joinToString("\n")
                when {
                    !validationErrors.isNullOrBlank() -> validationErrors
                    !parsed.message.isNullOrBlank() -> parsed.message
                    else -> getHttpDefaultErrorMessage(response.code())
                }
            } else {
                getHttpDefaultErrorMessage(response.code())
            }
        } catch (_: Exception) {
            getHttpDefaultErrorMessage(response.code())
        }
    }

    private fun getHttpDefaultErrorMessage(code: Int): String {
        return when (code) {
            401 -> "Sesi Anda telah berakhir. Silakan login kembali."
            403 -> "Anda tidak memiliki akses untuk melakukan tindakan ini."
            422 -> "Data yang dikirimkan tidak valid."
            500 -> "Terjadi kesalahan internal pada server. Silakan coba lagi nanti."
            else -> "Gagal menghubungkan ke server (Error $code)."
        }
    }

    private inline fun <T> safeApiCall(block: () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: Exception) {
            val userFriendlyMessage = when (e) {
                is java.net.UnknownHostException, is java.net.SocketTimeoutException ->
                    "Koneksi internet terputus. Periksa jaringan Anda dan coba lagi."
                else -> e.localizedMessage ?: "Terjadi kesalahan yang tidak terduga."
            }
            Result.failure(Exception(userFriendlyMessage))
        }
    }
}
