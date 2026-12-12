package com.example.mekanikgo.repository

import com.example.mekanikgo.data.TrackingUiState
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class LocationRepository {

    private val db = FirebaseFirestore.getInstance()

    fun observeMechanicLocation(idPesanan: String, pelangganLat: Double?, pelangganLng: Double?): Flow<TrackingUiState> = callbackFlow {
        trySend(TrackingUiState.Loading)

        val docRef = db.collection("pesanan").document(idPesanan)
        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(TrackingUiState.Error(error.localizedMessage ?: "Gagal terhubung ke server lokasi"))
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val mekanikLat = snapshot.getDouble("mekanikLat")
                val mekanikLng = snapshot.getDouble("mekanikLng")

                if (mekanikLat != null && mekanikLng != null && mekanikLat != 0.0 && mekanikLng != 0.0) {
                    val distanceKm = calculateDistanceInKm(
                        mekanikLat, mekanikLng,
                        pelangganLat ?: 0.0, pelangganLng ?: 0.0
                    )
                    val etaMinutes = calculateEtaInMinutes(distanceKm)

                    trySend(
                        TrackingUiState.Success(
                            mekanikLat = mekanikLat,
                            mekanikLng = mekanikLng,
                            distanceKm = distanceKm,
                            etaMinutes = etaMinutes
                        )
                    )
                } else {
                    trySend(TrackingUiState.Error("Mekanik belum mengaktifkan lokasi / lokasi sedang diperbarui"))
                }
            } else {
                trySend(TrackingUiState.Error("Data pesanan tidak ditemukan"))
            }
        }

        awaitClose {
            listener.remove()
        }
    }

    private fun calculateDistanceInKm(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        if (lat2 == 0.0 || lon2 == 0.0) return 0.0

        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return String.format("%.1f", r * c).replace(",", ".").toDoubleOrNull() ?: (r * c)
    }

    private fun calculateEtaInMinutes(distanceKm: Double): Int {
        val averageSpeedKmH = 30.0
        val hours = distanceKm / averageSpeedKmH
        val minutes = (hours * 60).toInt()
        return if (minutes < 1) 1 else minutes
    }
}
