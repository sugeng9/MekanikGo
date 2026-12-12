package com.example.mekanikgo

import android.app.Application
import org.osmdroid.config.Configuration

class MekanikGoApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Inisialisasi konfigurasi osmdroid global
        Configuration.getInstance().load(
            this,
            getSharedPreferences("${packageName}_preferences", MODE_PRIVATE),
        )
        Configuration.getInstance().userAgentValue = "MekanikGoApp/1.0 (Android App; contact: support@mekanikgo.com)"
    }
}
