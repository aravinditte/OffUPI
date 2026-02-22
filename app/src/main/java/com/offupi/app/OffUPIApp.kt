package com.offupi.app

import android.app.Application
import com.offupi.app.data.db.OffUPIDatabase

class OffUPIApp : Application() {

    lateinit var database: OffUPIDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        database = OffUPIDatabase.create(this)
    }
}
