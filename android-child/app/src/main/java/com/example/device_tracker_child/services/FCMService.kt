package com.example.device_tracker_child.services

import android.content.Intent
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FCMService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // Check if message contains a "type" data payload
        remoteMessage.data["type"]?.let { type ->
            if (type == "SYNC_NOW") {
                triggerImmediateSync()
            }
        }
    }

    private fun triggerImmediateSync() {
        val intent = Intent(this, MainForegroundService::class.java).apply {
            action = "SYNC_NOW"
        }
        startService(intent)
    }

    override fun onNewToken(token: String) {
        // Upload token to backend for this device
        // This will be handled during registration/pairing
    }
}
