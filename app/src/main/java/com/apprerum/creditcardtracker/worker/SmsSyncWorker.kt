package com.apprerum.creditcardtracker.worker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.apprerum.creditcardtracker.data.repository.SmsReader
import com.apprerum.creditcardtracker.domain.sms.SmsParser
import com.apprerum.creditcardtracker.data.local.PreferencesManager
import com.apprerum.creditcardtracker.util.NotificationHelper
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import com.apprerum.creditcardtracker.data.local.entity.PaymentEntity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Date

@HiltWorker
class SmsSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val smsReader: SmsReader,
    private val smsParser: SmsParser,
    private val preferencesManager: PreferencesManager,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun getForegroundInfo(): androidx.work.ForegroundInfo {
        val notification = notificationHelper.createSyncNotification("Syncing...", "Checking for new SMS")
        return androidx.work.ForegroundInfo(NotificationHelper.SYNC_NOTIFICATION_ID, notification)
    }

    override suspend fun doWork(): Result {
        return try {
            val hasSmsPermission = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.READ_SMS
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasSmsPermission || !preferencesManager.isInitialSmsImportCompleted()) {
                Log.d(TAG, "Skipping SMS sync until permission is granted and first import is completed")
                return Result.success()
            }

            Log.d(TAG, "Starting SMS Sync Worker")
            notificationHelper.showSyncNotification("Syncing...", "Checking for new transactions")
            
            // Get last sync time, default to 30 days ago if never synced
            val lastSyncTime = preferencesManager.lastSmsSyncTime.first() ?: (System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000)
            
            Log.d(TAG, "Last sync time: ${Date(lastSyncTime)}")

            val newSmsList = smsReader.getSmsReceivedAfter(lastSyncTime)
            Log.d(TAG, "Found ${newSmsList.size} new SMS messages")

            var processedCount = 0
            val newStatements = mutableListOf<StatementEntity>()
            val newPayments = mutableListOf<PaymentEntity>()

            for (sms in newSmsList) {
                try {
                    val result = smsParser.parseSms(sms.address, sms.body, sms.date)
                    if (result != null) {
                        processedCount++
                        if (result.isStatement && result.statement != null) {
                            newStatements.add(result.statement)
                        }
                        if (result.isPayment && result.payment != null) {
                            newPayments.add(result.payment)
                        }
                    }
                } catch (e: Exception) {
                   Log.e(TAG, "Error parsing SMS from ${sms.address}", e)
                }
            }

            Log.d(TAG, "Processed $processedCount relevant messages")

            if (newStatements.isNotEmpty()) {
                notificationHelper.showNewStatementsNotification(newStatements) { null }
            }
            if (newPayments.isNotEmpty()) {
                notificationHelper.showNewPaymentsNotification(newPayments)
            }

            notificationHelper.showSyncNotification(
                "Sync Complete", 
                if (processedCount > 0) "Found $processedCount new items" else "No new items found"
            )

            // Update last sync time
            preferencesManager.updateLastSmsSyncTime(System.currentTimeMillis())

            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Error in SMS Sync Worker", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "SmsSyncWorker"
    }
}
