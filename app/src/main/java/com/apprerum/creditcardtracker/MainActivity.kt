package com.apprerum.creditcardtracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.apprerum.creditcardtracker.ui.navigation.Screen
import com.apprerum.creditcardtracker.ui.screens.MainScreen
import com.apprerum.creditcardtracker.ui.theme.CreditCardTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.apprerum.creditcardtracker.data.local.PreferencesManager
import com.apprerum.creditcardtracker.data.repository.AppRepository
import com.apprerum.creditcardtracker.domain.sms.SmsParser
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var preferencesManager: PreferencesManager

    @Inject
    lateinit var repository: AppRepository

    @Inject
    lateinit var smsParser: SmsParser

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val hasPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED

        val shouldRequireRescan = runBlocking {
            preferencesManager.isInitialSmsImportCompleted() && repository.shouldRequireInitialRescan()
        }
        if (shouldRequireRescan) {
            preferencesManager.setInitialSmsImportCompleted(false)
        }

        if (hasPermission && preferencesManager.isInitialSmsImportCompleted()) {
            runBlocking { smsParser.reconcileUnlinkedPayments() }
        }

        val startDestination = if (!hasPermission || !preferencesManager.isInitialSmsImportCompleted()) {
            Screen.Permission.route
        } else {
            Screen.Dashboard.route
        }

        setContent {
            val themeMode by preferencesManager.themeMode.collectAsState()
            CreditCardTrackerTheme(themeMode = themeMode) {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(startDestination = startDestination)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkAndTriggerSync()
    }

    private fun checkAndTriggerSync() {
        val hasSmsPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasSmsPermission || !preferencesManager.isInitialSmsImportCompleted()) {
            return
        }

        val shouldRequireRescan = runBlocking { repository.shouldRequireInitialRescan() }
        if (shouldRequireRescan) {
            preferencesManager.setInitialSmsImportCompleted(false)
            return
        }

        val lastSync = runBlocking { preferencesManager.lastSmsSyncTime.first() }
        val currentTime = System.currentTimeMillis()
        
        // If last sync was null (never synced) or > 5 minutes ago
        if (lastSync == null || (currentTime - lastSync) > 5 * 60 * 1000) {
            val syncRequest = androidx.work.OneTimeWorkRequestBuilder<com.apprerum.creditcardtracker.worker.SmsSyncWorker>()
                .setExpedited(androidx.work.OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .build()

            androidx.work.WorkManager.getInstance(this).enqueue(syncRequest)
        }
    }
}
