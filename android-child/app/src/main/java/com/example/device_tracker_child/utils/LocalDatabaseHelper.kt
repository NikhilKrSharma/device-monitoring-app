package com.example.device_tracker_child.utils

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LocalDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "telemetry.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_KEYSTROKES = "keystrokes"
        const val TABLE_LOCATION = "location"
        const val TABLE_USAGE = "usage"

        const val COLUMN_ID = "id"
        const val COLUMN_PACKAGE = "package_name"
        const val COLUMN_CONTENT = "content"
        const val COLUMN_TIMESTAMP = "timestamp"

        const val COLUMN_LAT = "latitude"
        const val COLUMN_LNG = "longitude"

        const val COLUMN_DURATION = "duration_ms"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_KEYSTROKES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_PACKAGE TEXT,
                $COLUMN_CONTENT TEXT,
                $COLUMN_TIMESTAMP INTEGER
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_LOCATION (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_LAT REAL,
                $COLUMN_LNG REAL,
                $COLUMN_TIMESTAMP INTEGER
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_USAGE (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_PACKAGE TEXT,
                $COLUMN_DURATION INTEGER,
                $COLUMN_TIMESTAMP INTEGER
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_KEYSTROKES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LOCATION")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USAGE")
        onCreate(db)
    }

    fun insertKeystroke(packageName: String, content: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PACKAGE, packageName)
            put(COLUMN_CONTENT, content)
            put(COLUMN_TIMESTAMP, System.currentTimeMillis())
        }
        db.insert(TABLE_KEYSTROKES, null, values)
    }

    fun insertLocation(lat: Double, lng: Double) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_LAT, lat)
            put(COLUMN_LNG, lng)
            put(COLUMN_TIMESTAMP, System.currentTimeMillis())
        }
        db.insert(TABLE_LOCATION, null, values)
    }

    fun insertUsage(packageName: String, duration: Long, timestamp: Long) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PACKAGE, packageName)
            put(COLUMN_DURATION, duration)
            put(COLUMN_TIMESTAMP, timestamp)
        }
        db.insert(TABLE_USAGE, null, values)
    }

    fun getAllKeystrokes(): org.json.JSONArray {
        val array = org.json.JSONArray()
        val db = readableDatabase
        val cursor = db.query(TABLE_KEYSTROKES, null, null, null, null, null, null)
        while (cursor.moveToNext()) {
            val obj = org.json.JSONObject()
            obj.put("package", cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PACKAGE)))
            obj.put("content", cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)))
            obj.put("timestamp", cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)))
            array.put(obj)
        }
        cursor.close()
        return array
    }

    fun getAllLocations(): org.json.JSONArray {
        val array = org.json.JSONArray()
        val db = readableDatabase
        val cursor = db.query(TABLE_LOCATION, null, null, null, null, null, null)
        while (cursor.moveToNext()) {
            val obj = org.json.JSONObject()
            obj.put("lat", cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LAT)))
            obj.put("lng", cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LNG)))
            obj.put("timestamp", cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)))
            array.put(obj)
        }
        cursor.close()
        return array
    }

    fun getAllUsage(): org.json.JSONArray {
        val array = org.json.JSONArray()
        val db = readableDatabase
        val cursor = db.query(TABLE_USAGE, null, null, null, null, null, null)
        while (cursor.moveToNext()) {
            val obj = org.json.JSONObject()
            obj.put("package", cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PACKAGE)))
            obj.put("duration", cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DURATION)))
            obj.put("timestamp", cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)))
            array.put(obj)
        }
        cursor.close()
        return array
    }

    fun clearAllData() {
        val db = writableDatabase
        db.delete(TABLE_KEYSTROKES, null, null)
        db.delete(TABLE_LOCATION, null, null)
        db.delete(TABLE_USAGE, null, null)
    }
}
