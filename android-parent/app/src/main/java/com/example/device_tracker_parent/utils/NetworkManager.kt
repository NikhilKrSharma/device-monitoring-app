package com.example.device_tracker_parent.utils

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class NetworkManager {

    private val client = OkHttpClient()
    private val JSON = "application/json; charset=utf-8".toMediaType()
    // For Android Emulator: use "http://10.0.2.2:3000/api"
    // For Physical Device: use "http://YOUR_COMPUTER_IP:3000/api" (e.g., "http://192.168.1.100:3000/api")
    private val BASE_URL = "http://10.0.2.2:3000/api"

    fun triggerSync(deviceId: String, callback: (Boolean) -> Unit) {
        val request = Request.Builder()
            .url("$BASE_URL/devices/$deviceId/sync")
            .post("{}".toRequestBody(JSON))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false)
            }

            override fun onResponse(call: Call, response: Response) {
                callback(response.isSuccessful)
            }
        })
    }

    fun getTelemetry(deviceId: String, callback: (String?) -> Unit) {
        val request = Request.Builder()
            .url("$BASE_URL/telemetry/$deviceId")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(null)
            }

            override fun onResponse(call: Call, response: Response) {
                callback(if (response.isSuccessful) response.body?.string() else null)
            }
        })
    }
}
