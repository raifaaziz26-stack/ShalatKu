package com.example.shalatku.data

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var INSTANCE: SalatKuDatabase? = null

    fun getDatabase(context: Context): SalatKuDatabase = INSTANCE ?: synchronized(this) {
        Room.databaseBuilder(context.applicationContext, SalatKuDatabase::class.java, "salatku-db")
            .fallbackToDestructiveMigration()
            .build().also { INSTANCE = it }
    }
}
