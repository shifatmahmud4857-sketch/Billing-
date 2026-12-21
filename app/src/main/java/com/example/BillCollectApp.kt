package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.BillRepository
import com.example.security.SecurityPreferences

class BillCollectApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: BillRepository by lazy { BillRepository(database) }
    val securityPrefs: SecurityPreferences by lazy { SecurityPreferences(this) }
}
