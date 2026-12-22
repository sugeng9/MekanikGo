package com.example.mekanikgo.util

/**
 * Satu-satunya sumber nama jenis kendaraan mekanik.
 * Dipakai saat menyimpan ke Firestore dan saat memuat kembali di Edit Profil Mekanik,
 * sehingga kedua sisi tidak bisa lagi berbeda tulisan (Issue #4).
 */
object VehicleTypeMapper {

    enum class Pilihan { MOTOR, MOBIL, KEDUANYA }

    private const val TEKS_MOTOR = "Motor"
    private const val TEKS_MOBIL = "Mobil"
    private const val TEKS_KEDUANYA = "Motor & Mobil"
    private const val TEKS_KEDUANYA_LAMA = "Keduanya"

    fun toStored(pilihan: Pilihan): String = when (pilihan) {
        Pilihan.MOTOR -> TEKS_MOTOR
        Pilihan.MOBIL -> TEKS_MOBIL
        Pilihan.KEDUANYA -> TEKS_KEDUANYA
    }

    fun fromStored(value: String?): Pilihan {
        val teks = value.orEmpty()
        return when {
            teks.equals(TEKS_MOTOR, ignoreCase = true) -> Pilihan.MOTOR
            teks.equals(TEKS_MOBIL, ignoreCase = true) -> Pilihan.MOBIL
            teks.contains(TEKS_MOBIL, ignoreCase = true) &&
                    teks.contains(TEKS_MOTOR, ignoreCase = true) -> Pilihan.KEDUANYA
            teks.equals(TEKS_KEDUANYA_LAMA, ignoreCase = true) -> Pilihan.KEDUANYA
            else -> Pilihan.MOTOR
        }
    }
}