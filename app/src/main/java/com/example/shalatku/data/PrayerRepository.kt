package com.example.shalatku.data

import com.example.shalatku.Prayer
import com.example.shalatku.samplePrayers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerRepository {

    suspend fun getPrayers(): List<Prayer> = withContext(Dispatchers.IO) {
        delay(1000L) // simulated delay
        samplePrayers
    }

    suspend fun getPrayersWithFailure(): List<Prayer> = withContext(Dispatchers.IO) {
        delay(1000L)
        throw IOException("No connection")
    }

    // Tahap 1: Real Retrofit Call to jsonplaceholder.typicode.com
    suspend fun getReminder(): String = withContext(Dispatchers.IO) {
        try {
            val reminder = RetrofitClient.api.getReminder(1)
            reminder.title
        } catch (e: IOException) {
            throw e
        }
    }

    // Tahap 4: Real Prayer Schedule from AlAdhan API
    suspend fun getPrayersFromApi(latitude: Double, longitude: Double): List<Prayer> = withContext(Dispatchers.IO) {
        try {
            val today = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
            val response = AladhanClient.api.getTimings(today, latitude, longitude)
            val t = response.data.timings
            listOf(
                Prayer(name = "Subuh", time = t["Fajr"] ?: "--:--"),
                Prayer(name = "Dzuhur", time = t["Dhuhr"] ?: "--:--"),
                Prayer(name = "Ashar", time = t["Asr"] ?: "--:--"),
                Prayer(name = "Maghrib", time = t["Maghrib"] ?: "--:--"),
                Prayer(name = "Isya", time = t["Isha"] ?: "--:--"),
            )
        } catch (e: Exception) {
            samplePrayers
        }
    }

    // Tahap 5: Qibla Direction API
    suspend fun getQiblaDirection(latitude: Double, longitude: Double): Double = withContext(Dispatchers.IO) {
        try {
            AladhanClient.api.getQibla(latitude, longitude).data.direction
        } catch (e: Exception) {
            295.2 // Fallback default direction for Indonesia
        }
    }
}
