package com.example.mekanikgo.network

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

object ProfilePhotoUploader {

    fun createMultipart(
        context: Context,
        uri: Uri
    ): MultipartBody.Part {

        val mimeType = context.contentResolver.getType(uri)
            ?: "image/jpeg"

        val allowedTypes = listOf(
            "image/jpeg",
            "image/png",
            "image/webp"
        )

        require(mimeType in allowedTypes) {
            "Format foto harus JPG, PNG, atau WebP."
        }

        val bytes = context.contentResolver
            .openInputStream(uri)
            ?.use { it.readBytes() }
            ?: throw IOException("Foto tidak dapat dibaca.")

        require(bytes.size <= 2 * 1024 * 1024) {
            "Ukuran foto maksimal 2 MB."
        }

        val requestBody = bytes.toRequestBody(
            mimeType.toMediaType()
        )

        return MultipartBody.Part.createFormData(
            "file",
            "foto_profil",
            requestBody
        )
    }
}
