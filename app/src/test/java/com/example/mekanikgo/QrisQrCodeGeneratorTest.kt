package com.example.mekanikgo

import com.example.mekanikgo.util.QrisQrCodeGenerator
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrisQrCodeGeneratorTest {

    private val sampleQrisString =
        "00020101021226670016COM.NOBUBANK.WWW01189360050300000898240214541234567890120303UMI51440014ID.CO.QRIS.WWW0215ID20240000000010303UMI5204553353033605405500005802ID5910MEKANIKGO6009BENGKALIS6105287116304ABCD"

    @Test
    fun encodeToPixels_ukuranDefault800_menghasilkanBufferDanTerbacaAkurat() {
        val size = QrisQrCodeGenerator.DEFAULT_SIZE
        val pixels = QrisQrCodeGenerator.encodeToPixels(sampleQrisString, size)

        assertEquals(size * size, pixels.size)
        assertTrue(pixels.any { it == QrisQrCodeGenerator.COLOR_BLACK })
        assertTrue(pixels.any { it == QrisQrCodeGenerator.COLOR_WHITE })
        assertTrue(
            pixels.all {
                it == QrisQrCodeGenerator.COLOR_BLACK || it == QrisQrCodeGenerator.COLOR_WHITE
            }
        )

        val decodedText = decodeQrPixels(pixels, size)
        assertEquals(sampleQrisString, decodedText)
    }

    @Test(expected = IllegalArgumentException::class)
    fun encodeToPixels_stringKosong_melemparIllegalArgumentException() {
        QrisQrCodeGenerator.encodeToPixels("   ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun encodeToPixels_ukuranTidakValid_melemparIllegalArgumentException() {
        QrisQrCodeGenerator.encodeToPixels(sampleQrisString, size = 0)
    }

    private fun decodeQrPixels(pixels: IntArray, size: Int): String {
        val source = RGBLuminanceSource(size, size, pixels)
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        return QRCodeReader().decode(bitmap).text
    }
}