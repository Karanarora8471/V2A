package com.v2ademo

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.jakewharton.threetenabp.AndroidThreeTen

class V2AApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        AndroidThreeTen.init(this)
    }

    companion object {
        private lateinit var instance: V2AApplication

        fun getPreferences(): SharedPreferences {
            return instance.getSharedPreferences("my_app_prefs", Context.MODE_PRIVATE)
        }
    }
}
