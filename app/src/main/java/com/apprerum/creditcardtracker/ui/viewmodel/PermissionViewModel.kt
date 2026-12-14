package com.apprerum.creditcardtracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.debug.DebugSmsFixtureImporter
import com.apprerum.creditcardtracker.data.local.PreferencesManager
import com.apprerum.creditcardtracker.data.local.entity.InitialSyncSmsEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import com.apprerum.creditcardtracker.data.repository.SmsReader
import com.apprerum.creditcardtracker.domain.sms.SmsParser
import com.apprerum.creditcardtracker.domain.sms.SmsParseResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PermissionViewModel @Inject constructor(
    application: Application,
    private val smsParser: SmsParser,
    private val smsReader: SmsReader,
    private val repository: AppRepository,
    private val preferencesManager: PreferencesManager,
    private val debugSmsFixtureImporter: DebugSmsFixtureImporter
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<PermissionUiState>(PermissionUiState.Idle)
    val uiState: StateFlow<PermissionUiState> = _uiState.asStateFlow()

    fun startSmsSync(selection: InitialSmsScanSelection) {
        viewModelScope.launch {
            _uiState.value = PermissionUiState.Loading(0, 0, "Starting SMS analysis...")
            
            try {
                withContext(Dispatchers.IO) {
                    repository.clearInitialSyncSms()
                    val smsList = when (val startTimestamp = selection.startTimestamp()) {
                        null -> smsReader.getAllInboxSms()
                        else -> smsReader.getSmsReceivedAfter(startTimestamp)
                    }.filter { sms ->
                        selection.endTimestamp()?.let { sms.date <= it } ?: true
                    }
                    
                    val total = smsList.size
                    var processed = 0
                    var statementsFound = 0
                    var paymentsFound = 0
                    val stagedRecords = ArrayList<InitialSyncSmsEntity>(smsList.size)

                    smsList.forEach { sms ->
                        val result = smsParser.parseSms(sms.address, sms.body, sms.date)
                        stagedRecords += sms.toInitialSyncRecord(selection, result)
                        if (result != null) {
                            if (result.isStatement) statementsFound++
                            if (result.isPayment) paymentsFound++
                        }
                        processed++
                        
                        if (processed % 50 == 0 || processed == total) {
                            withContext(Dispatchers.Main) {
                                _uiState.value = PermissionUiState.Loading(
                                    processed, 
                                    total, 
                                    "Processed $processed / $total messages"
                                )
                            }
                        }
                    }

                    repository.insertInitialSyncSms(stagedRecords)

                    val relevantCount = statementsFound + paymentsFound
                    if (total >= 20 && relevantCount <= 1 && selection.preset != InitialSmsScanRange.ALL) {
                        preferencesManager.setInitialSmsImportCompleted(false)
                        withContext(Dispatchers.Main) {
                            _uiState.value = PermissionUiState.ReviewNeeded(
                                total = total,
                                statements = statementsFound,
                                payments = paymentsFound,
                                message = selection.reviewMessage(total, statementsFound, paymentsFound)
                            )
                        }
                        return@withContext
                    }
                    
                    withContext(Dispatchers.Main) {
                        _uiState.value = PermissionUiState.Success(statementsFound, paymentsFound)
                    }

                    preferencesManager.updateLastSmsSyncTime(System.currentTimeMillis())
                    preferencesManager.setInitialSmsImportCompleted(true)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = PermissionUiState.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    fun importDebugFixture() {
        viewModelScope.launch {
            _uiState.value = PermissionUiState.Loading(0, 0, "Loading debug SMS fixture...")

            try {
                val summary = withContext(Dispatchers.IO) { debugSmsFixtureImporter.importFixture() }
                _uiState.value = PermissionUiState.Success(summary.statements, summary.payments)
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = PermissionUiState.Error(e.message ?: "Unable to import debug fixture")
            }
        }
    }

    private fun SmsReader.SmsData.toInitialSyncRecord(
        selection: InitialSmsScanSelection,
        result: SmsParseResult?
    ): InitialSyncSmsEntity {
        val statement = result?.statement
        val payment = result?.payment
        val parserCategory = when {
            result == null -> "IGNORED"
            result.isStatement && result.isPayment -> "STATEMENT_AND_PAYMENT"
            result.isStatement -> "STATEMENT"
            result.isPayment -> "PAYMENT"
            else -> "IGNORED"
        }

        return InitialSyncSmsEntity(
            uniqueKey = "${address}_${date}",
            address = address,
            body = body,
            date = date,
            scanRange = selection.storageValue(),
            parserCategory = parserCategory,
            isStatement = result?.isStatement == true,
            isPayment = result?.isPayment == true,
            statementKey = statement?.uniqueKey ?: payment?.statementKey,
            paymentAmount = payment?.amount,
            statementTotalAmount = statement?.totalAmountDue,
            statementMinimumAmount = statement?.minimumAmountDue,
            dueDate = statement?.dueDate
        )
    }
}

enum class InitialSmsScanRange(
    val label: String,
    val description: String,
    val summaryTitle: String,
    val summaryDescription: String
) {
    LAST_THREE_MONTHS(
        label = "3 Months",
        description = "Fastest import with recent statements and payments.",
        summaryTitle = "3 Months",
        summaryDescription = "Fastest import with recent statements and payments."
    ),
    THIS_YEAR(
        label = "Year",
        description = "Scan messages from January 1 of the current year.",
        summaryTitle = "Year",
        summaryDescription = "Balanced scan for this calendar year."
    ),
    THIS_FINANCIAL_YEAR(
        label = "Fiscal",
        description = "Scan from April 1 of the current financial year.",
        summaryTitle = "Fiscal",
        summaryDescription = "Useful if you track spending April through March."
    ),
    ALL(
        label = "All Time",
        description = "Scan your entire SMS inbox. This can take longer.",
        summaryTitle = "All Time",
        summaryDescription = "Most complete import across your full SMS history."
    );

    fun startTimestamp(now: Long = System.currentTimeMillis()): Long? {
        val calendar = Calendar.getInstance().apply { timeInMillis = now }

        return when (this) {
            LAST_THREE_MONTHS -> calendar.apply { add(Calendar.MONTH, -3) }.timeInMillis
            THIS_YEAR -> calendar.apply {
                set(Calendar.MONTH, Calendar.JANUARY)
                set(Calendar.DAY_OF_MONTH, 1)
                resetToStartOfDay()
            }.timeInMillis
            THIS_FINANCIAL_YEAR -> {
                val currentYear = calendar.get(Calendar.YEAR)
                val financialYearStart = if (calendar.get(Calendar.MONTH) >= Calendar.APRIL) {
                    currentYear
                } else {
                    currentYear - 1
                }
                calendar.apply {
                    set(Calendar.YEAR, financialYearStart)
                    set(Calendar.MONTH, Calendar.APRIL)
                    set(Calendar.DAY_OF_MONTH, 1)
                    resetToStartOfDay()
                }.timeInMillis
            }
            ALL -> null
        }
    }

    fun reviewMessage(totalScanned: Int, statements: Int, payments: Int): String {
        return "$label only scanned $totalScanned SMS and found $statements statements plus $payments payments. Choose a broader period to import more history."
    }
}

data class InitialSmsScanSelection(
    val preset: InitialSmsScanRange,
    val customStartMillis: Long? = null,
    val customEndMillis: Long? = null
) {
    fun isCustom(): Boolean = preset == InitialSmsScanRange.ALL && customStartMillis != null && customEndMillis != null

    fun label(): String = if (isCustom()) "Custom Range" else preset.summaryTitle

    fun description(): String = if (isCustom()) {
        "Scan only messages between ${formatDate(customStartMillis!!)} and ${formatDate(customEndMillis!!)}."
    } else {
        preset.summaryDescription
    }

    fun startTimestamp(): Long? = if (isCustom()) startOfDay(customStartMillis!!) else preset.startTimestamp()

    fun endTimestamp(): Long? = if (isCustom()) endOfDay(customEndMillis!!) else null

    fun reviewMessage(totalScanned: Int, statements: Int, payments: Int): String {
        return if (isCustom()) {
            "Custom range scanned $totalScanned SMS and found $statements statements plus $payments payments. Extend the date range to import more history."
        } else {
            preset.reviewMessage(totalScanned, statements, payments)
        }
    }

    fun storageValue(): String = if (isCustom()) {
        "CUSTOM:${startOfDay(customStartMillis!!)}:${endOfDay(customEndMillis!!)}"
    } else {
        preset.name
    }

    companion object {
        fun preset(range: InitialSmsScanRange): InitialSmsScanSelection = InitialSmsScanSelection(preset = range)

        fun custom(startMillis: Long, endMillis: Long): InitialSmsScanSelection {
            val normalizedStart = minOf(startMillis, endMillis)
            val normalizedEnd = maxOf(startMillis, endMillis)
            return InitialSmsScanSelection(
                preset = InitialSmsScanRange.ALL,
                customStartMillis = normalizedStart,
                customEndMillis = normalizedEnd
            )
        }
    }
}

private fun Calendar.resetToStartOfDay() {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}

private fun startOfDay(millis: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = millis
        resetToStartOfDay()
    }.timeInMillis
}

private fun endOfDay(millis: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis
}

private fun formatDate(millis: Long): String {
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
}

sealed class PermissionUiState {
    object Idle : PermissionUiState()
    data class Loading(val current: Int, val total: Int, val message: String) : PermissionUiState()
    data class Success(val statements: Int, val payments: Int) : PermissionUiState()
    data class ReviewNeeded(
        val total: Int,
        val statements: Int,
        val payments: Int,
        val message: String
    ) : PermissionUiState()
    data class Error(val message: String) : PermissionUiState()
}
