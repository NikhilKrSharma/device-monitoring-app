package com.example.device_tracker_parent

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.device_tracker_parent.databinding.ActivityPairingBinding
import com.example.device_tracker_parent.utils.NetworkManager
import org.json.JSONObject

class PairingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPairingBinding
    private val networkManager = NetworkManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPairingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGenerateCode.setOnClickListener {
            val alias = binding.etDeviceAlias.text.toString()
            if (alias.isNotEmpty()) {
                generateCode(alias)
            } else {
                Toast.makeText(this, "Please enter an alias", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun generateCode(alias: String) {
        // This requires an auth token which we would have after login
        // For now, assuming networkManager handles it or uses a mock
        // ... (implementation for calling /devices/pairing-code)
    }
}
