package com.zin.gps

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var etLat: EditText
    private lateinit var etLng: EditText
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        etLat = findViewById(R.id.etLat)
        etLng = findViewById(R.id.etLng)
        tvStatus = findViewById(R.id.tvStatus)

        val perms = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= 33) perms.add(Manifest.permission.POST_NOTIFICATIONS)
        ActivityCompat.requestPermissions(this, perms.toTypedArray(), 1)

        findViewById<Button>(R.id.btnStart).setOnClickListener { start() }
        findViewById<Button>(R.id.btnStop).setOnClickListener {
            startService(Intent(this, MockService::class.java).setAction(MockService.ACTION_STOP))
            tvStatus.text = "Status: nonaktif"
        }
    }

    private fun start() {
        val lat = etLat.text.toString().toDoubleOrNull()
        val lng = etLng.text.toString().toDoubleOrNull()
        if (lat == null || lng == null || lat !in -90.0..90.0 || lng !in -180.0..180.0) {
            Toast.makeText(this, "Koordinat tidak valid", Toast.LENGTH_SHORT).show(); return
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Izin lokasi diperlukan", Toast.LENGTH_SHORT).show(); return
        }
        val i = Intent(this, MockService::class.java)
            .putExtra("lat", lat).putExtra("lng", lng)
        ContextCompat.startForegroundService(this, i)
        tvStatus.text = "Status: aktif ($lat, $lng)"
    }
}
