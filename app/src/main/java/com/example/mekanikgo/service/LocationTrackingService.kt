package com.example.mekanikgo.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.mekanikgo.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.firestore.FirebaseFirestore

class LocationTrackingService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null
    private val db = FirebaseFirestore.getInstance()
    private var currentPesananId: String? = null

    companion object {
        private const val TAG = "LocationTrackingService"
        const val CHANNEL_ID = "mekanik_tracking_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START_TRACKING = "ACTION_START_TRACKING"
        const val ACTION_STOP_TRACKING = "ACTION_STOP_TRACKING"
        const val EXTRA_PESANAN_ID = "EXTRA_PESANAN_ID"

        fun hasLocationPermission(context: Context): Boolean {
            val fineGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            return fineGranted || coarseGranted
        }

        fun startTracking(context: Context, idPesanan: String): Boolean {
            if (idPesanan.isBlank() || !hasLocationPermission(context)) {
                return false
            }
            val intent = Intent(context, LocationTrackingService::class.java).apply {
                action = ACTION_START_TRACKING
                putExtra(EXTRA_PESANAN_ID, idPesanan)
            }
            return try {
                ContextCompat.startForegroundService(context, intent)
                true
            } catch (e: SecurityException) {
                Log.e(TAG, "Izin foreground service lokasi ditolak", e)
                false
            } catch (e: IllegalStateException) {
                // Menangani ForegroundServiceStartNotAllowedException di Android 12+
                Log.e(TAG, "Foreground service tidak diizinkan mulai pada state saat ini", e)
                false
            }
        }

        fun stopTracking(context: Context) {
            val intent = Intent(context, LocationTrackingService::class.java).apply {
                action = ACTION_STOP_TRACKING
            }
            context.stopService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TRACKING -> {
                val idPesanan = intent.getStringExtra(EXTRA_PESANAN_ID)
                if (idPesanan.isNullOrBlank() || !startForegroundServiceWithNotification()) {
                    stopTrackingInternal()
                    return START_NOT_STICKY
                }
                currentPesananId = idPesanan
                startLocationUpdates(idPesanan)
            }
            ACTION_STOP_TRACKING -> {
                stopTrackingInternal()
            }
            else -> {
                stopTrackingInternal()
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundServiceWithNotification(): Boolean {
        if (!hasLocationPermission(this)) {
            Log.w(TAG, "Tracking dibatalkan: izin lokasi belum diberikan")
            return false
        }

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("MekanikGo Live Tracking")
            .setContentText("Berbagi lokasi realtime Anda dengan pelanggan...")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            true
        } catch (e: SecurityException) {
            Log.e(TAG, "Gagal startForeground karena izin lokasi/FGS tidak terpenuhi", e)
            false
        } catch (e: IllegalStateException) {
            Log.e(TAG, "Gagal startForeground pada state saat ini", e)
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates(idPesanan: String) {
        if (!hasLocationPermission(this)) {
            Log.w(TAG, "Update lokasi dibatalkan: izin lokasi tidak tersedia")
            stopTrackingInternal()
            return
        }

        stopLocationUpdates()

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000L
        )
            .setMinUpdateIntervalMillis(3000L)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return

                val updateData = hashMapOf<String, Any>(
                    "mekanikLat" to location.latitude,
                    "mekanikLng" to location.longitude,
                    "mekanikLastUpdate" to System.currentTimeMillis()
                )

                db.collection("pesanan")
                    .document(idPesanan)
                    .update(updateData)
            }
        }
        locationCallback = callback

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                callback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "Izin lokasi hilang saat meminta update lokasi", e)
            stopTrackingInternal()
        } catch (e: Exception) {
            Log.e(TAG, "Gagal memulai update lokasi", e)
            stopTrackingInternal()
        }
    }

    private fun stopTrackingInternal() {
        stopLocationUpdates()
        currentPesananId = null
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun stopLocationUpdates() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        locationCallback = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Berbagi Lokasi Mekanik",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifikasi permanen saat berbagi lokasi realtime menuju pelanggan"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopLocationUpdates()
        currentPesananId = null
        super.onDestroy()
    }
}