package com.deepakRtiwari.workresttracker

import android.app.Application
import androidx.room.Room
import com.deepakRtiwari.workresttracker.data.AppDatabase

class WorkRestTrackerApp : Application() {
    lateinit var database: AppDatabase

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "workresttracker-db"
        ).build()
    }
}
