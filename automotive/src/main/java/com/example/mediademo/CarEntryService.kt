package com.example.mediademo

import android.content.Intent
import android.widget.Toast
import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator

class CarEntryService : CarAppService() {

    override fun onCreateSession(): Session {
        println("vikas 1")
        Toast.makeText(this, "vikas", Toast.LENGTH_SHORT).show()
        return MediaSession(this)
    }

    override fun onCreate() {
        super.onCreate()
        println("Service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        println("Service started with startId=$startId")
        return START_STICKY // keeps the service alive
    }

    override fun onDestroy() {
        super.onDestroy()
        println("Service destroyed")
    }

    override fun createHostValidator(): HostValidator {
        // For development use, allow all hosts
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    }
}