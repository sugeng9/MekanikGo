package com.example.mekanikgo.data.model

enum class PaymentStatus(val apiValue: String, val labelText: String, val colorHex: String) {
    PENDING("pending", "Pending / Belum Dibayar", "#FF9800"),
    MENUNGGU_KONFIRMASI_MEKANIK("menunggu_konfirmasi_mekanik", "Menunggu Konfirmasi Mekanik", "#2196F3"),
    MENUNGGU_VERIFIKASI("menunggu_verifikasi", "Menunggu Verifikasi Admin", "#00BCD4"),
    LUNAS("lunas", "Lunas", "#4CAF50"),
    DITOLAK("ditolak", "Ditolak", "#F44336");

    companion object {
        fun fromApiValue(value: String?): PaymentStatus {
            val normalized = value?.trim()?.lowercase() ?: return PENDING
            return entries.find { it.apiValue == normalized } ?: PENDING
        }
    }
}
