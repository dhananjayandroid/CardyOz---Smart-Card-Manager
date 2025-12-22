package com.apprerum.creditcardtracker.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.apprerum.creditcardtracker.domain.sms.SmsParser
import com.apprerum.creditcardtracker.util.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SmsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val smsParser: SmsParser,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val address = inputData.getString("address")
        val body = inputData.getString("body")
        val timestamp = inputData.getLong("timestamp", System.currentTimeMillis())

        if (address != null && body != null) {
            try {
                val result = smsParser.parseSms(address, body, timestamp)
                if (result != null) {
                    if (result.isStatement && result.statement != null) {
                        notificationHelper.showNewStatementsNotification(listOf(result.statement)) { null }
                    }
                    if (result.isPayment && result.payment != null) {
                        notificationHelper.showNewPaymentsNotification(listOf(result.payment))
                    }
                }
                return Result.success()
            } catch (e: Exception) {
                e.printStackTrace()
                return Result.failure()
            }
        }
        return Result.failure()
    }
}
