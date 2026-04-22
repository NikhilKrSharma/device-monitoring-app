package com.example.device_tracker_child.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.device_tracker_child.MainActivity

class DialPadReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_NEW_OUTGOING_CALL) {
            val phoneNumber = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER)
            if (phoneNumber == "*#007#") {
                // Cancel the call
                resultData = null
                
                // Launch the hidden UI
                val i = Intent(context, MainActivity::class.java)
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(i)
            }
        }
    }
}
