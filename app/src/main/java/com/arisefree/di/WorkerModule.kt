package com.arisefree.di

import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.work.HiltWorkerFactory
import javax.inject.Inject
import javax.inject.Singleton

@HiltAndroidApp
class AriseFreeApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun getWorkManagerConfiguration() = Configuration.Builder()
        .setWorkerFactory(workerFactory)
        .build()
}