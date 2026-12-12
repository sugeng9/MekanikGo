package com.example.mekanikgo.data.remote.qris

import android.os.Handler
import android.os.Looper
import com.google.firebase.auth.FirebaseAuth
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

data class QrisWorkerResponse(
    val success: Boolean,
    val message: String?,
    val pesananId: String?,
    val orderId: String?,
    val totalBiaya: Long?,
    val transactionId: String?,
    val transactionStatus: String?,
    val qrUrl: String?,
    val qrString: String?,
    val statusPembayaran: String?
)

object QrisWorkerApi {

    private const val BASE_URL =
        "https://mekanikgo-qris-api.sulestari162006.workers.dev"

    private val client = OkHttpClient()

    private val mainHandler = Handler(Looper.getMainLooper())

    private val jsonMediaType =
        "application/json; charset=utf-8".toMediaType()

    fun createQris(
        pesananId: String,
        callback: (Result<QrisWorkerResponse>) -> Unit
    ) {
        executeRequest(
            endpoint = "/api/qris/create",
            pesananId = pesananId,
            callback = callback
        )
    }

    fun checkStatus(
        pesananId: String,
        callback: (Result<QrisWorkerResponse>) -> Unit
    ) {
        executeRequest(
            endpoint = "/api/qris/status",
            pesananId = pesananId,
            callback = callback
        )
    }

    fun switchPaymentMethod(
        pesananId: String,
        callback: (Result<QrisWorkerResponse>) -> Unit
    ) {
        executeRequest(
            endpoint = "/api/payment/switch-method",
            pesananId = pesananId,
            callback = callback
        )
    }

    private fun executeRequest(
        endpoint: String,
        pesananId: String,
        callback: (Result<QrisWorkerResponse>) -> Unit
    ) {
        if (pesananId.isBlank()) {
            deliverResult(
                callback,
                Result.failure(
                    IllegalArgumentException("ID pesanan tidak boleh kosong.")
                )
            )
            return
        }

        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser == null) {
            deliverResult(
                callback,
                Result.failure(
                    IllegalStateException("Silakan login terlebih dahulu.")
                )
            )
            return
        }

        currentUser.getIdToken(false)
            .addOnSuccessListener { tokenResult ->

                val idToken = tokenResult.token

                if (idToken.isNullOrBlank()) {
                    deliverResult(
                        callback,
                        Result.failure(
                            IllegalStateException(
                                "Token autentikasi Firebase tidak tersedia."
                            )
                        )
                    )
                    return@addOnSuccessListener
                }

                try {
                    val requestJson = JSONObject().apply {
                        put("pesananId", pesananId)
                    }

                    val requestBody = requestJson.toString()
                        .toRequestBody(jsonMediaType)

                    val request = Request.Builder()
                        .url("$BASE_URL$endpoint")
                        .addHeader(
                            "Authorization",
                            "Bearer $idToken"
                        )
                        .addHeader(
                            "Content-Type",
                            "application/json"
                        )
                        .post(requestBody)
                        .build()

                    client.newCall(request).enqueue(object : Callback {

                        override fun onFailure(
                            call: Call,
                            e: IOException
                        ) {
                            deliverResult(
                                callback,
                                Result.failure(
                                    IOException(
                                        "Tidak dapat menghubungi server QRIS: ${e.message}",
                                        e
                                    )
                                )
                            )
                        }

                        override fun onResponse(
                            call: Call,
                            response: Response
                        ) {
                            response.use {
                                try {
                                    val responseText =
                                        it.body?.string().orEmpty()

                                    if (responseText.isBlank()) {
                                        throw IOException(
                                            "Server QRIS memberikan respons kosong."
                                        )
                                    }

                                    val json = JSONObject(responseText)

                                    val success =
                                        json.optBoolean("success", false)

                                    val message =
                                        json.optString("message")
                                            .takeIf { value ->
                                                value.isNotBlank() &&
                                                        value != "null"
                                            }

                                    if (!it.isSuccessful || !success) {
                                        throw IOException(
                                            message
                                                ?: "Permintaan QRIS gagal. Kode: ${it.code}"
                                        )
                                    }

                                    val result = QrisWorkerResponse(
                                        success = success,
                                        message = message,
                                        pesananId = json.optStringOrNull("pesananId"),
                                        orderId = json.optStringOrNull("orderId"),
                                        totalBiaya = json.optLongOrNull("totalBiaya"),
                                        transactionId = json.optStringOrNull("transactionId"),
                                        transactionStatus = json.optStringOrNull("transactionStatus"),
                                        qrUrl = json.optStringOrNull("qrUrl"),
                                        qrString = json.optStringOrNull("qrString"),
                                        statusPembayaran = json.optStringOrNull("statusPembayaran")
                                    )

                                    deliverResult(
                                        callback,
                                        Result.success(result)
                                    )

                                } catch (e: Exception) {
                                    deliverResult(
                                        callback,
                                        Result.failure(e)
                                    )
                                }
                            }
                        }
                    })

                } catch (e: Exception) {
                    deliverResult(
                        callback,
                        Result.failure(e)
                    )
                }
            }
            .addOnFailureListener { e ->
                deliverResult(
                    callback,
                    Result.failure(
                        IOException(
                            "Gagal mendapatkan token Firebase: ${e.message}",
                            e
                        )
                    )
                )
            }
    }

    private fun deliverResult(
        callback: (Result<QrisWorkerResponse>) -> Unit,
        result: Result<QrisWorkerResponse>
    ) {
        mainHandler.post {
            callback(result)
        }
    }

    private fun JSONObject.optStringOrNull(
        key: String
    ): String? {
        if (!has(key) || isNull(key)) return null

        return optString(key).takeIf {
            it.isNotBlank() && it != "null"
        }
    }

    private fun JSONObject.optLongOrNull(
        key: String
    ): Long? {
        if (!has(key) || isNull(key)) return null

        return optLong(key)
    }
}
