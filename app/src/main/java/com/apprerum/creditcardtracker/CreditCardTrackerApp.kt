package com.apprerum.creditcardtracker

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.apprerum.creditcardtracker.worker.SmsSyncWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class CreditCardTrackerApp : Application(), androidx.work.Configuration.Provider {

    @Inject
    lateinit var workerFactory: androidx.hilt.work.HiltWorkerFactory

    override val workManagerConfiguration: androidx.work.Configuration
        get() = androidx.work.Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        setupPeriodicSync()
        setupDueReminder()
    }

    private fun setupPeriodicSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<SmsSyncWorker>(
            6, TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "sms_sync_periodic",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    private fun setupDueReminder() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true) // Doesn't strictly need network
            .build()

        // check every 12 hours so we don't miss a day if phone is off at a specific time, 
        // but since we check "Today/Tomorrow", running twice a day is safe (users won't get double notified if we make logic smarter, 
        // but currently they might get notified twice a day. 24 hours is safer for "Once a day").
        val reminderRequest = PeriodicWorkRequestBuilder<com.apprerum.creditcardtracker.worker.DueDateReminderWorker>(
            24, TimeUnit.HOURS 
        )
            .setInitialDelay(1, TimeUnit.MINUTES) // Small delay to not contend with startup
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "due_reminder_periodic",
            ExistingPeriodicWorkPolicy.KEEP,
            reminderRequest
        )
    }
}
