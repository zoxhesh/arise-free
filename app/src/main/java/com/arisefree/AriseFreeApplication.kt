package com.arisefree

import android.app.Application
import androidx.work.Configuration
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.work.HiltWorkerFactory
import timber.log.Timber

@HiltAndroidApp
@AndroidEntryPoint
class AriseFreeApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var dataSeeder: com.arisefree.data.seed.DataSeeder

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        // Seed database with initial data
        dataSeeder.seedIfNeeded()
    }

    override fun getWorkManagerConfiguration() = Configuration.Builder()
        .setWorkerFactory(workerFactory)
        .build()
}