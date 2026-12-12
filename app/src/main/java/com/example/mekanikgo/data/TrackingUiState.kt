package com.example.mekanikgo.data

sealed class TrackingUiState {
    object Idle : TrackingUiState()
    object Loading : TrackingUiState()
    data class Success(
        val mekanikLat: Double,
        val mekanikLng: Double,
        val distanceKm: Double,
        val etaMinutes: Int,
        val statusText: String = "Mekanik sedang dalam perjalanan menuju lokasi Anda"
    ) : TrackingUiState()
    data class Error(val message: String) : TrackingUiState()
}
