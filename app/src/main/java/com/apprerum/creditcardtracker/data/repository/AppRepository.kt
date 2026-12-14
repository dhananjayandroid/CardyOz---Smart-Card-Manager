package com.apprerum.creditcardtracker.data.repository

import com.apprerum.creditcardtracker.data.local.dao.BankDao
import com.apprerum.creditcardtracker.data.local.dao.CreditCardDao
import com.apprerum.creditcardtracker.data.local.dao.InitialSyncSmsDao
import com.apprerum.creditcardtracker.data.local.dao.PaymentDao
import com.apprerum.creditcardtracker.data.local.dao.SmsDao
import com.apprerum.creditcardtracker.data.local.dao.StatementDao
import com.apprerum.creditcardtracker.data.local.entity.BankEntity
import com.apprerum.creditcardtracker.data.local.entity.CreditCardEntity
import com.apprerum.creditcardtracker.data.local.entity.InitialSyncSmsEntity
import com.apprerum.creditcardtracker.data.local.entity.PaymentEntity
import com.apprerum.creditcardtracker.data.local.entity.SmsEntity
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    private val bankDao: BankDao,
    private val creditCardDao: CreditCardDao,
    private val statementDao: StatementDao,
    private val paymentDao: PaymentDao,
    private val smsDao: SmsDao,
    private val initialSyncSmsDao: InitialSyncSmsDao
) {
    // Banks
    fun getAllBanks(): Flow<List<BankEntity>> = bankDao.getAllBanks()
    suspend fun getBank(name: String): BankEntity? = bankDao.getBank(name)
    suspend fun insertBank(bank: BankEntity) = bankDao.insertBank(bank)
    suspend fun deleteBank(bank: BankEntity) = bankDao.deleteBank(bank)

    // Cards
    fun getAllCards(): Flow<List<CreditCardEntity>> = creditCardDao.getAllCards()
    suspend fun getCard(uniqueKey: String): CreditCardEntity? = creditCardDao.getCard(uniqueKey)
    suspend fun getCardsByBank(bankName: String): List<CreditCardEntity> = creditCardDao.getCardsByBank(bankName)
    suspend fun insertCard(card: CreditCardEntity) = creditCardDao.insertCard(card)
    suspend fun deleteCard(card: CreditCardEntity) = creditCardDao.deleteCard(card)

    // Statements
    fun getAllStatements(): Flow<List<StatementEntity>> = statementDao.getAllStatements()
    suspend fun getStatement(uniqueKey: String): StatementEntity? = statementDao.getStatement(uniqueKey)
    fun getStatementsByCard(cardUniqueKey: String): Flow<List<StatementEntity>> = statementDao.getStatementsByCard(cardUniqueKey)
    suspend fun getStatementsForCard(cardUniqueKey: String): List<StatementEntity> = statementDao.getStatementsForCard(cardUniqueKey)
    fun getUnpaidStatements(): Flow<List<StatementEntity>> = statementDao.getUnpaidStatements()
    suspend fun getUnpaidStatementsDueBetween(startMillis: Long, endMillis: Long): List<StatementEntity> = statementDao.getUnpaidStatementsDueBetween(startMillis, endMillis)
    suspend fun insertStatement(statement: StatementEntity) = statementDao.insertStatement(statement)
    suspend fun updateStatement(statement: StatementEntity) = statementDao.updateStatement(statement)
    suspend fun deleteStatement(statement: StatementEntity) = statementDao.deleteStatement(statement)

    // Payments
    fun getAllPayments(): Flow<List<PaymentEntity>> = paymentDao.getAllPayments()
    fun getPaymentsByStatement(statementKey: String): Flow<List<PaymentEntity>> = paymentDao.getPaymentsByStatement(statementKey)
    suspend fun getPaymentsForStatement(statementKey: String): List<PaymentEntity> = paymentDao.getPaymentsForStatement(statementKey)
    fun getUnlinkedPayments(): Flow<List<PaymentEntity>> = paymentDao.getUnlinkedPayments()
    suspend fun getUnlinkedPaymentsNow(): List<PaymentEntity> = paymentDao.getUnlinkedPaymentsNow()
    suspend fun insertPayment(payment: PaymentEntity) = paymentDao.insertPayment(payment)
    suspend fun updatePayment(payment: PaymentEntity) = paymentDao.updatePayment(payment)
    suspend fun deletePayment(payment: PaymentEntity) = paymentDao.deletePayment(payment)

    // SMS
    fun getAllSms(): Flow<List<SmsEntity>> = smsDao.getAllSms()
    suspend fun getSms(uniqueKey: String): SmsEntity? = smsDao.getSms(uniqueKey)
    fun getSmsByStatement(statementKey: String): Flow<List<SmsEntity>> = smsDao.getSmsByStatement(statementKey)
    suspend fun getSmsForStatement(statementKey: String): List<SmsEntity> = smsDao.getSmsForStatement(statementKey)
    suspend fun insertSms(sms: SmsEntity) = smsDao.insertSms(sms)
    suspend fun deleteSms(sms: SmsEntity) = smsDao.deleteSms(sms)

    // Initial sync SMS staging
    suspend fun getInitialSyncSms(): List<InitialSyncSmsEntity> = initialSyncSmsDao.getAll()
    suspend fun insertInitialSyncSms(records: List<InitialSyncSmsEntity>) = initialSyncSmsDao.insertAll(records)
    suspend fun clearInitialSyncSms() = initialSyncSmsDao.clearAll()
    suspend fun countInitialSyncSms(): Int = initialSyncSmsDao.countAll()
    suspend fun countDetectedInitialSyncSms(): Int = initialSyncSmsDao.countDetected()

    suspend fun shouldRequireInitialRescan(): Boolean {
        val total = countInitialSyncSms()
        if (total < 20) return false
        return countDetectedInitialSyncSms() <= 1
    }
}
