package com.example.shalatku.data

import android.content.Context
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine

class LocationProvider(private val context: Context) {
    suspend fun getLastLocation(): Pair<Double, Double>? = suspendCancellableCoroutine { cont ->
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation
                .addOnSuccessListener { loc ->
                    cont.resume(loc?.let { it.latitude to it.longitude }) {}
                }
                .addOnFailureListener {
                    cont.resume(null) {}
                }
        } catch (e: SecurityException) {
            cont.resume(null) {}
        }
    }
}
