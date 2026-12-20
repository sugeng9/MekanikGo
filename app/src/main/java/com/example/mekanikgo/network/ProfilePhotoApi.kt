package com.example.mekanikgo.network

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

data class UploadFotoResponse(
    val success: Boolean,
    val fotoProfil: String?,
    val message: String?
)

interface ProfilePhotoApi {

    @Multipart
    @POST("api/profile/upload-photo")
    suspend fun uploadFotoProfil(
        @Header("Authorization") authorization: String,
        @Part file: MultipartBody.Part
    ): UploadFotoResponse
}