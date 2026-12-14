package com.apprerum.creditcardtracker.debug

import android.content.Context
import com.apprerum.creditcardtracker.BuildConfig
import com.apprerum.creditcardtracker.data.local.AppDatabase
import com.apprerum.creditcardtracker.data.local.PreferencesManager
import com.apprerum.creditcardtracker.data.local.entity.InitialSyncSmsEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import com.apprerum.creditcardtracker.data.repository.SmsReader
import com.apprerum.creditcardtracker.domain.sms.SmsParseResult
import com.apprerum.creditcardtracker.domain.sms.SmsParser
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DebugSmsFixtureImporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
    private val repository: AppRepository,
    private val preferencesManager: PreferencesManager,
    private val smsParser: SmsParser
) {
    suspend fun importFixture(): DebugSmsImportSummary {
        check(BuildConfig.DEBUG) { "Debug SMS fixture import is only available in debug builds." }

        val smsList = loadFixtureSms().sortedBy { it.date }
        require(smsList.isNotEmpty()) { "Debug SMS fixture is empty." }

        database.clearAllTables()
        preferencesManager.setInitialSmsImportCompleted(false)

        var statementsFound = 0
        var paymentsFound = 0
        val stagedRecords = ArrayList<InitialSyncSmsEntity>(smsList.size)

        smsList.forEach { sms ->
            val result = smsParser.parseSms(sms.address, sms.body, sms.date)
            stagedRecords += sms.toInitialSyncRecord(result)
            if (result != null) {
                if (result.isStatement) statementsFound++
                if (result.isPayment) paymentsFound++
            }
        }

        repository.insertInitialSyncSms(stagedRecords)
        val relinkedPayments = smsParser.reconcileUnlinkedPayments()

        preferencesManager.updateLastSmsSyncTime(System.currentTimeMillis())
        preferencesManager.setInitialSmsImportCompleted(true)

        return DebugSmsImportSummary(
            total = smsList.size,
            statements = statementsFound,
            payments = paymentsFound,
            relinkedPayments = relinkedPayments
        )
    }

    private fun loadFixtureSms(): List<SmsReader.SmsData> {
        val stream = context.assets.open(FIXTURE_ASSET_PATH)
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).useLines { lines ->
            lines
                .drop(1)
                .filter { it.isNotBlank() }
                .map { line ->
                    val parts = line.split('\t', ignoreCase = false, limit = 6)
                    require(parts.size == 6) { "Malformed debug SMS fixture row: $line" }
                    SmsReader.SmsData(
                        address = parts[2],
                        date = parts[3].toLong(),
                        body = parts[5].replace("\\n", "\n")
                    )
                }
                .toList()
        }
    }

    private fun SmsReader.SmsData.toInitialSyncRecord(result: SmsParseResult?): InitialSyncSmsEntity {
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
            scanRange = DEBUG_SCAN_RANGE,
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

    companion object {
        private const val FIXTURE_ASSET_PATH = "fixtures/initial_sync_sms_corpus.tsv"
        private const val DEBUG_SCAN_RANGE = "DEBUG_FIXTURE"
    }
}

data class DebugSmsImportSummary(
    val total: Int,
    val statements: Int,
    val payments: Int,
    val relinkedPayments: Int
)
