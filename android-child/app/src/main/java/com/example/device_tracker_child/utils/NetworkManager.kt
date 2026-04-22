package com.example.device_tracker_child.utils

import android.content.Context
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class NetworkManager(private val context: Context) {

    private val client = OkHttpClient()
    private val JSON = "application/json; charset=utf-8".toMediaType()
    // For Android Emulator: use "http://10.0.2.2:3000/api"
    // For Physical Device: use "http://YOUR_COMPUTER_IP:3000/api" (e.g., "http://192.168.1.100:3000/api")
    private val BASE_URL = "http://10.0.2.2:3000/api"

    fun uploadTelemetry(
        deviceId: String,
        keystrokes: JSONArray,
        locations: JSONArray,
        usage: JSONArray,
        callback: (Boolean) -> Unit
    ) {
        // ... (previous code)
    }

    fun pairDevice(pairingCode: String, fcmToken: String, alias: String, callback: (String?) -> Unit) {
        val json = JSONObject().apply {
            put("pairingCode", pairingCode)
            put("fcmToken", fcmToken)
            put("alias", alias)
        }

        val request = Request.Builder()
            .url("$BASE_URL/devices/pair")
            .post(json.toString().toRequestBody(JSON))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(null)
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    val jsonResponse = JSONObject(body)
                    callback(jsonResponse.getString("deviceId"))
                } else {
                    callback(null)
                }
            }
        })
    }
}
