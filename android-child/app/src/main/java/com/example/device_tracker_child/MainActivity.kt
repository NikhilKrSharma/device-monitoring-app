package com.example.device_tracker_child

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.device_tracker_child.databinding.ActivityMainBinding
import com.example.device_tracker_child.utils.NetworkManager
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var networkManager: NetworkManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        networkManager = NetworkManager(this)
        setupUI()
    }

    private fun setupUI() {
        binding.btnHideIcon.setOnClickListener {
            hideAppIcon()
        }

        binding.btnWhitelistBattery.setOnClickListener {
            requestIgnoreBatteryOptimizations()
        }

        binding.btnPairDevice.setOnClickListener {
            val alias = binding.etDeviceAlias.text.toString()
            val code = binding.etPairingCode.text.toString()
            if (alias.isNotEmpty() && code.isNotEmpty()) {
                pairAndSave(code, alias)
            } else {
                Toast.makeText(this, "Alias and Pairing Code are required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun pairAndSave(pairingCode: String, alias: String) {
        // Get FCM Token
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Toast.makeText(this, "FCM Token failed", Toast.LENGTH_SHORT).show()
                return@addOnCompleteListener
            }

            val token = task.result
            networkManager.pairDevice(pairingCode, token, alias) { deviceId ->
                runOnUiThread {
                    if (deviceId != null) {
                        saveDeviceInfo(deviceId, alias)
                        Toast.makeText(this, "Device paired successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Pairing failed. Check your code.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun saveDeviceInfo(deviceId: String, alias: String) {
        val prefs = getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("device_id", deviceId)
            putString("device_alias", alias)
            apply()
        }
    }

    private fun requestIgnoreBatteryOptimizations() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent()
            val packageName = packageName
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                intent.action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            } else {
                Toast.makeText(this, "Already whitelisted", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hideAppIcon() {
        val pkg = packageManager
        pkg.setComponentEnabledSetting(
            ComponentName(this, MainActivity::class.java),
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
        Toast.makeText(this, "Icon hidden. Use *#007# to reopen.", Toast.LENGTH_LONG).show()
        finish()
    }
}
