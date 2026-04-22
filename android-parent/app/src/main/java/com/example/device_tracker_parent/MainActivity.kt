package com.example.device_tracker_parent

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.device_tracker_parent.databinding.ActivityMainBinding
import com.example.device_tracker_parent.utils.NetworkManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val networkManager = NetworkManager()
    private val deviceId = "test_device_01" // In a real app, this would be selected from a list

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSyncNow.setOnClickListener {
            networkManager.triggerSync(deviceId) { success ->
                runOnUiThread {
                    if (success) {
                        Toast.makeText(this, "Sync triggered successfully", Toast.LENGTH_SHORT).show()
                        refreshData()
                    } else {
                        Toast.makeText(this, "Failed to trigger sync", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        refreshData()
    }

    private fun refreshData() {
        networkManager.getTelemetry(deviceId) { data ->
            runOnUiThread {
                if (data != null) {
                    // Update UI with telemetry data
                    // e.g., binding.rvKeystrokes.adapter = KeystrokeAdapter(parse(data))
                } else {
                    Toast.makeText(this, "Failed to fetch data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
