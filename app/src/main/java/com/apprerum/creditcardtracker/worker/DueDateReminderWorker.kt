package com.apprerum.creditcardtracker.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.apprerum.creditcardtracker.MainActivity
import com.apprerum.creditcardtracker.R
import com.apprerum.creditcardtracker.data.repository.AppRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

@HiltWorker
class DueDateReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: AppRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Can't post notification without permission
            return Result.success()
        }

        val now = Calendar.getInstance()
        
        // Start of Today (00:00:00)
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // End of Tomorrow (23:59:59 tomorrow, or just check range < startOfToday + 48h)
        val endOfTomorrow = Calendar.getInstance().apply {
             timeInMillis = startOfToday.timeInMillis
             add(Calendar.DAY_OF_YEAR, 2) // +2 days (covers today and tomorrow, exclusive of day after)
             add(Calendar.MILLISECOND, -1)
        }

        try {
            val dueStatements = repository.getUnpaidStatementsDueBetween(
                startOfToday.timeInMillis,
                endOfTomorrow.timeInMillis
            )

            if (dueStatements.isNotEmpty()) {
                createNotificationChannel()
                
                // Group by card or just show specific ones.
                // If multiple, show a summary.
                // For simplicity, let's show one summary notification or individual ones if few.
                // A single "2 payments due soon" is often better than spam.
                
                if (dueStatements.size == 1) {
                    val statement = dueStatements.first()
                    // Fetch card info to make it readable? 
                    // StatementEntity has cardUniqueKey but not Bank Name directly (fetched via join or repo helper).
                    // We might need to fetch the card.
                    val card = repository.getCard(statement.cardUniqueKey)
                    val bankName = card?.bankName ?: "Credit Card"
                    val last4 = card?.last4Digits ?: "XXXX"
                    val amount = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(statement.totalAmountDue)
                    
                    showNotification(
                        title = "Payment Due Soon",
                        message = "Your $bankName ($last4) bill of $amount is due.",
                        notificationId = 1001
                    )
                } else {
                     val totalDue = dueStatements.sumOf { it.totalAmountDue }
                     val amount = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(totalDue)
                     showNotification(
                        title = "Payments Due Soon",
                        message = "You have ${dueStatements.size} bills totaling $amount due shortly.",
                        notificationId = 1001
                     )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.retry()
        }

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Bill Reminders"
            val descriptionText = "Notifications for upcoming credit card bills"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("due_reminders", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(title: String, message: String, notificationId: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, "due_reminders")
            .setSmallIcon(R.drawable.ic_stat_notification) // Use app icon or specific one
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                notify(notificationId, builder.build())
            }
        }
    }
}
