package com.example.mekanikgo.util

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter


object QrisQrCodeGenerator {

    const val DEFAULT_SIZE = 800
    const val COLOR_BLACK = -0x1000000 // 0xFF000000 (Android Color.BLACK)
    const val COLOR_WHITE = -0x1       // 0xFFFFFFFF (Android Color.WHITE)

    /**
     * Menghasilkan buffer piksel row-major (ukuran size * size) dari string QR.
     * Fungsi ini tidak bergantung pada Android Framework sehingga dapat diuji langsung di JVM unit test.
     */
    fun encodeToPixels(
        qrString: String,
        size: Int = DEFAULT_SIZE,
        darkColor: Int = COLOR_BLACK,
        lightColor: Int = COLOR_WHITE
    ): IntArray {
        require(qrString.isNotBlank()) { "String QRIS tidak boleh kosong." }
        require(size > 0) { "Ukuran QR harus lebih dari 0." }

        val bitMatrix = QRCodeWriter().encode(
            qrString,
            BarcodeFormat.QR_CODE,
            size,
            size
        )

        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            val rowOffset = y * size
            for (x in 0 until size) {
                pixels[rowOffset + x] = if (bitMatrix[x, y]) darkColor else lightColor
            }
        }
        return pixels
    }

    /**
     * Membuat Bitmap QR menggunakan satu kali pemanggilan setPixels() (menggantikan loop setPixel()).
     * Harus dipanggil dari background thread (misalnya Dispatchers.Default).
     */
    fun generateBitmap(
        qrString: String,
        size: Int = DEFAULT_SIZE
    ): Bitmap {
        val pixels = encodeToPixels(qrString, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
        return bitmap
    }
}