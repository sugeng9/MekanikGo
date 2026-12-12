package com.example.mekanikgo.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object FileUtils {

    private const val MAX_FILE_SIZE_BYTES = 2 * 1024 * 1024 // 2 MB

    sealed class FileValidationResult {
        data class Valid(val file: File, val mimeType: String) : FileValidationResult()
        data class Invalid(val reason: String) : FileValidationResult()
    }

    /**
     * Memvalidasi file dari Uri (ukuran < 2MB & format JPG, PNG, PDF)
     * dan menyiapkannya menjadi File lokal sementara.
     */
    fun validateAndPrepareFile(context: Context, uri: Uri): FileValidationResult {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri) ?: ""

        val isJpg = mimeType.equals("image/jpeg", ignoreCase = true) || mimeType.equals("image/jpg", ignoreCase = true)
        val isPng = mimeType.equals("image/png", ignoreCase = true)
        val isPdf = mimeType.equals("application/pdf", ignoreCase = true)

        if (!isJpg && !isPng && !isPdf) {
            return FileValidationResult.Invalid("Format file tidak didukung. Harap pilih gambar JPG, PNG, atau dokumen PDF.")
        }

        val fileSize = getFileSize(context, uri)
        if (fileSize > MAX_FILE_SIZE_BYTES) {
            return FileValidationResult.Invalid("Ukuran file melebihi batas maksimal 2 MB.")
        }

        val tempFile = createTempFileFromUri(context, uri)
            ?: return FileValidationResult.Invalid("Gagal membaca file dari penyimpanan.")

        return FileValidationResult.Valid(tempFile, mimeType)
    }

    /**
     * Mengubah File menjadi MultipartBody.Part untuk dikirim ke API Retrofit.
     */
    fun fileToMultipartBody(file: File, mimeType: String, paramName: String = "proof_file"): MultipartBody.Part {
        val requestBody = file.asRequestBody(mimeType.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(paramName, file.name, requestBody)
    }

    private fun getFileSize(context: Context, uri: Uri): Long {
        val cursor = context.contentResolver.query(uri, null, null, null, null) ?: return 0L
        return cursor.use {
            val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex != -1 && it.moveToFirst()) {
                it.getLong(sizeIndex)
            } else {
                0L
            }
        }
    }

    private fun createTempFileFromUri(context: Context, uri: Uri): File? {
        return try {
            val inputStream: InputStream = context.contentResolver.openInputStream(uri) ?: return null
            val tempFile = File.createTempFile("proof_", getFileExtension(context, uri), context.cacheDir)
            val outputStream = FileOutputStream(tempFile)
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            tempFile
        } catch (_: Exception) {
            null
        }
    }

    private fun getFileExtension(context: Context, uri: Uri): String {
        val mimeType = context.contentResolver.getType(uri)
        return when {
            mimeType.equals("image/jpeg", ignoreCase = true) -> ".jpg"
            mimeType.equals("image/png", ignoreCase = true) -> ".png"
            mimeType.equals("application/pdf", ignoreCase = true) -> ".pdf"
            else -> ".tmp"
        }
    }
}
