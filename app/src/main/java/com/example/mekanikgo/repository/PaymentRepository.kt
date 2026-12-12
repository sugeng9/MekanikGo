package com.example.mekanikgo.repository

import com.example.mekanikgo.data.model.Payment
import com.example.mekanikgo.data.model.PaymentMethod
import okhttp3.MultipartBody

interface PaymentRepository {
    suspend fun getPaymentMethods(): Result<List<PaymentMethod>>
    suspend fun completeOrderAndCreateInvoice(orderId: String, totalAmount: Double, note: String? = null): Result<Payment>
    suspend fun getOrderPayments(orderId: String): Result<List<Payment>>
    suspend fun createPayment(orderId: String, methodCode: String, amount: Double): Result<Payment>
    suspend fun uploadPaymentProof(paymentId: String, proofFile: MultipartBody.Part): Result<Payment>
    suspend fun confirmCashPayment(paymentId: String): Result<Payment>
}
