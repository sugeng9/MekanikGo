package com.example.mekanikgo.util

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume

object GeocoderHelper {

    private val defaultLocale: Locale = Locale.forLanguageTag("id-ID")

    fun isValidCoordinate(latitude: Double, longitude: Double): Boolean {
        return latitude in -90.0..90.0 && longitude in -180.0..180.0
    }

    fun isValidLocationName(locationName: String): Boolean {
        return locationName.isNotBlank()
    }

    fun firstNonBlankAddressLine(address: Address?): String? {
        return address?.getAddressLine(0)?.takeIf { it.isNotBlank() }
    }

    /**
     * Reverse geocoding: mengubah koordinat menjadi daftar Address.
     * - Android 13+ (API 33+): memakai GeocodeListener asinkron (non-deprecated).
     * - Di bawah Android 13: fallback metode sinkron di Dispatchers.IO.
     */
    suspend fun getFromLocation(
        context: Context,
        latitude: Double,
        longitude: Double,
        maxResults: Int = 1,
        locale: Locale = defaultLocale
    ): Result<List<Address>> {
        if (!isValidCoordinate(latitude, longitude)) {
            return Result.failure(
                IllegalArgumentException("Koordinat tidak valid: $latitude, $longitude")
            )
        }
        if (maxResults <= 0) {
            return Result.failure(
                IllegalArgumentException("maxResults harus lebih dari 0")
            )
        }
        if (!Geocoder.isPresent()) {
            return Result.failure(
                IllegalStateException("Layanan Geocoder tidak tersedia")
            )
        }

        val geocoder = Geocoder(context.applicationContext, locale)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                try {
                    geocoder.getFromLocation(
                        latitude,
                        longitude,
                        maxResults,
                        object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                if (continuation.isActive) {
                                    continuation.resume(Result.success(addresses))
                                }
                            }

                            override fun onError(errorMessage: String?) {
                                if (continuation.isActive) {
                                    continuation.resume(
                                        Result.failure(
                                            IOException(errorMessage ?: "Geocoder gagal mengambil alamat")
                                        )
                                    )
                                }
                            }
                        }
                    )
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(e))
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    val hasil = geocoder.getFromLocation(latitude, longitude, maxResults).orEmpty()
                    Result.success(hasil)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }

    /**
     * Forward geocoding: mengubah teks alamat menjadi daftar Address.
     * - Android 13+ (API 33+): memakai GeocodeListener asinkron (non-deprecated).
     * - Di bawah Android 13: fallback metode sinkron di Dispatchers.IO.
     */
    suspend fun getFromLocationName(
        context: Context,
        locationName: String,
        maxResults: Int = 1,
        locale: Locale = defaultLocale
    ): Result<List<Address>> {
        if (!isValidLocationName(locationName)) {
            return Result.failure(
                IllegalArgumentException("Alamat tidak boleh kosong")
            )
        }
        if (maxResults <= 0) {
            return Result.failure(
                IllegalArgumentException("maxResults harus lebih dari 0")
            )
        }
        if (!Geocoder.isPresent()) {
            return Result.failure(
                IllegalStateException("Layanan Geocoder tidak tersedia")
            )
        }

        val geocoder = Geocoder(context.applicationContext, locale)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                try {
                    geocoder.getFromLocationName(
                        locationName.trim(),
                        maxResults,
                        object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                if (continuation.isActive) {
                                    continuation.resume(Result.success(addresses))
                                }
                            }

                            override fun onError(errorMessage: String?) {
                                if (continuation.isActive) {
                                    continuation.resume(
                                        Result.failure(
                                            IOException(errorMessage ?: "Geocoder gagal mencari koordinat")
                                        )
                                    )
                                }
                            }
                        }
                    )
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(e))
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    val hasil = geocoder.getFromLocationName(locationName.trim(), maxResults).orEmpty()
                    Result.success(hasil)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
}