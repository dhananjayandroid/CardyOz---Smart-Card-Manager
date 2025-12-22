package com.apprerum.creditcardtracker.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.apprerum.creditcardtracker.MainActivity
import com.apprerum.creditcardtracker.R
import com.apprerum.creditcardtracker.data.local.entity.PaymentEntity
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CHANNEL_STATEMENTS = "new_statements_channel"
        const val CHANNEL_PAYMENTS = "new_payments_channel"
        const val CHANNEL_SYNC = "sync_channel" // For sync progress/status
        const val SYNC_NOTIFICATION_ID = 12345
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val statementChannel = NotificationChannel(
                CHANNEL_STATEMENTS,
                "New Statements",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for new credit card statements"
            }

            val paymentChannel = NotificationChannel(
                CHANNEL_PAYMENTS,
                "New Payments",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for new credit card payments"
            }
            
            val syncChannel = NotificationChannel(
                CHANNEL_SYNC,
                "Sync Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications for background synchronization status"
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(statementChannel)
            manager.createNotificationChannel(paymentChannel)
            manager.createNotificationChannel(syncChannel)
        }
    }

    private fun createPendingIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    fun showNewStatementsNotification(statements: List<StatementEntity>, bankNameResolver: (String) -> String?) {
        if (statements.isEmpty()) return

        val title = "${statements.size} new credit card statements found!"
        val bodyBuffer = StringBuilder()
        val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
        val dateFormat = SimpleDateFormat("d MMMM", Locale.getDefault())

        statements.forEach { statement ->
            if (bodyBuffer.isNotEmpty()) bodyBuffer.append("\n")
            
            val parts = statement.cardUniqueKey.split("_")
            val bankName = if (parts.isNotEmpty()) parts[0] else "Unknown Bank"
            val last4 = if (parts.size > 1) parts[1] else "XXXX"
            val amount = currencyFormat.format(statement.totalAmountDue)
            val dueDate = dateFormat.format(Date(statement.dueDate))

            bodyBuffer.append("$bankName card ending $last4: $amount due on $dueDate")
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_STATEMENTS)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setContentTitle(title)
            .setContentText(bodyBuffer.toString())
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyBuffer.toString()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(createPendingIntent())
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), builder.build())
        } catch (e: SecurityException) {
            // Handle permission missing
        }
    }

    fun showNewPaymentsNotification(payments: List<PaymentEntity>) {
        if (payments.isEmpty()) return

        val title = "${payments.size} new payments detected!"
        val bodyBuffer = StringBuilder()
        val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
        val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())

        payments.forEach { payment ->
            if (bodyBuffer.isNotEmpty()) bodyBuffer.append("\n")
            
            var cardInfo = "Credit Card"
            if (payment.statementKey != "UNLINKED") {
                 val parts = payment.statementKey.split("_")
                 if (parts.size >= 2) {
                     cardInfo = "${parts[0]} ending ${parts[1]}"
                 }
            } else {
                cardInfo = "Unlinked Card"
            }

            val amount = currencyFormat.format(payment.amount)
            val date = dateFormat.format(Date(payment.paymentDate))

            bodyBuffer.append("Paid $amount to $cardInfo on $date")
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_PAYMENTS)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setContentTitle(title)
            .setContentText(bodyBuffer.toString())
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyBuffer.toString()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(createPendingIntent())
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt() + 1000, builder.build())
        } catch (e: SecurityException) {
            
        }
    }

    fun createSyncNotification(title: String, body: String): android.app.Notification {
        return NotificationCompat.Builder(context, CHANNEL_SYNC)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(createPendingIntent())
            .setOngoing(true) // Important for foreground service
            .build()
    }

    fun showSyncNotification(title: String, body: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_SYNC)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(createPendingIntent())
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(SYNC_NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
        }
    }
}
