package com.zin.gps

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.*
import android.widget.Toast
import androidx.core.app.NotificationCompat

class MockService : Service() {
    companion object { const val ACTION_STOP = "com.zin.gps.STOP" }

    private lateinit var lm: LocationManager
    private val handler = Handler(Looper.getMainLooper())
    private val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
    private var lat = 0.0
    private var lng = 0.0
    private var running = false

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            try {
                providers.forEach { p ->
                    val loc = Location(p).apply {
                        latitude = lat; longitude = lng; altitude = 0.0
                        accuracy = 1f
                        time = System.currentTimeMillis()
                        elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
                    }
                    lm.setTestProviderLocation(p, loc)
                }
                handler.postDelayed(this, 1000)
            } catch (e: SecurityException) {
                Toast.makeText(this@MockService,
                    "Pilih Zin GPS sebagai aplikasi lokasi palsu di Opsi Pengembang",
                    Toast.LENGTH_LONG).show()
                stopSelf()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { stopSelf(); return START_NOT_STICKY }
        lat = intent?.getDoubleExtra("lat", 0.0) ?: 0.0
        lng = intent?.getDoubleExtra("lng", 0.0) ?: 0.0
        lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        goForeground()
        try {
            providers.forEach { p ->
                try { lm.removeTestProvider(p) } catch (_: Exception) {}
                lm.addTestProvider(p, false, false, false, false, true, true, true,
                    Criteria.POWER_LOW, Criteria.ACCURACY_FINE)
                lm.setTestProviderEnabled(p, true)
            }
            running = true
            handler.removeCallbacks(tick)
            handler.post(tick)
        } catch (e: SecurityException) {
            Toast.makeText(this,
                "Pilih Zin GPS sebagai aplikasi lokasi palsu di Opsi Pengembang",
                Toast.LENGTH_LONG).show()
            stopSelf()
        }
        return START_STICKY
    }

    private fun goForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("zin", "Zin GPS", NotificationManager.IMPORTANCE_LOW))
        val n = NotificationCompat.Builder(this, "zin")
            .setContentTitle("Zin GPS aktif")
            .setContentText("Lokasi: $lat, $lng")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 29)
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        else startForeground(1, n)
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(tick)
        if (::lm.isInitialized) providers.forEach {
            try { lm.removeTestProvider(it) } catch (_: Exception) {}
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
