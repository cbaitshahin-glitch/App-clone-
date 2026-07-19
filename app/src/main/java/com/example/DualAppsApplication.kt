package com.example

import android.app.Application
import com.example.data.database.AppDatabase
import com.example.data.preferences.PreferenceStorage
import com.example.data.repository.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class DualAppsApplication : Application() {

    // Global scopes for long running initialization operations
    val applicationScope = CoroutineScope(SupervisorJob())

    // Database and Repository singletons initialized lazily
    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { AppRepository(database.appDao()) }
    val preferenceStorage by lazy { PreferenceStorage(this) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: DualAppsApplication
            private set
    }
}
