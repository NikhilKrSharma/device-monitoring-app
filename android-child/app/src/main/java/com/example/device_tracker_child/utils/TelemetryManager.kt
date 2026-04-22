package com.example.device_tracker_child.utils

import android.app.usage.UsageStatsManager
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import java.util.*

class TelemetryManager(private val context: Context) {

    private val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    fun getAppUsage(startTime: Long, endTime: Long): List<UsageRecord> {
        val stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
        return stats.filter { it.totalTimeInForeground > 0 }.map {
            UsageRecord(it.packageName, it.totalTimeInForeground, it.lastTimeUsed)
        }
    }

    fun getLastLocation(callback: (Location?) -> Unit) {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                callback(location)
            }
        } catch (e: SecurityException) {
            callback(null)
        }
    }
}

data class UsageRecord(val packageName: String, val totalTimeMs: Long, val timestamp: Long)
