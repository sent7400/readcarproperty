package com.example.mediademo

import android.util.Log
import androidx.car.app.CarContext
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.CancellationTokenSource

class LocationLogger(private val carContext: CarContext) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(carContext)

    fun logLastKnownLocation() {
        try {
            fusedLocationClient.getCurrentLocation(
                com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    println("vikas Last known location: ${location.latitude}, ${location.longitude}")
                } else {
                    println("vikas No last known location available")
                }
            }.addOnFailureListener { e ->
                println("vikas Error getting last known location: ${e.message}")
            }
        } catch (se: SecurityException) {
            println("vikas SecurityException: ${se.message}")
        }
    }
}
