package com.example.mekanikgo.data.remote.api

import com.example.mekanikgo.data.remote.dto.BaseResponse
import com.example.mekanikgo.data.remote.dto.CompleteOrderRequest
import com.example.mekanikgo.data.remote.dto.CreatePaymentRequest
import com.example.mekanikgo.data.remote.dto.PaymentDto
import com.example.mekanikgo.data.remote.dto.PaymentMethodDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface PaymentApi {

    @GET("api/payment-methods")
    suspend fun getPaymentMethods(): Response<BaseResponse<List<PaymentMethodDto>>>

    @POST("api/orders/{id}/complete")
    suspend fun completeOrderAndCreateInvoice(
        @Path("id") orderId: String,
        @Body request: CompleteOrderRequest
    ): Response<BaseResponse<PaymentDto>>

    @GET("api/orders/{id}/payments")
    suspend fun getOrderPayments(
        @Path("id") orderId: String
    ): Response<BaseResponse<List<PaymentDto>>>

    @POST("api/orders/{id}/payments")
    suspend fun createPayment(
        @Path("id") orderId: String,
        @Body request: CreatePaymentRequest
    ): Response<BaseResponse<PaymentDto>>

    @Multipart
    @POST("api/payments/{id}/proof")
    suspend fun uploadPaymentProof(
        @Path("id") paymentId: String,
        @Part proofFile: MultipartBody.Part
    ): Response<BaseResponse<PaymentDto>>

    @POST("api/payments/{id}/confirm-cash")
    suspend fun confirmCashPayment(
        @Path("id") paymentId: String
    ): Response<BaseResponse<PaymentDto>>
}
