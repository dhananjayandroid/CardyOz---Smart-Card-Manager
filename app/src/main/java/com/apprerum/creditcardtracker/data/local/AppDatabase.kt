package com.apprerum.creditcardtracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        BankEntity::class,
        CreditCardEntity::class,
        StatementEntity::class,
        PaymentEntity::class,
        SmsEntity::class,
        InitialSyncSmsEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bankDao(): BankDao
    abstract fun creditCardDao(): CreditCardDao
    abstract fun statementDao(): StatementDao
    abstract fun paymentDao(): PaymentDao
    abstract fun smsDao(): SmsDao
    abstract fun initialSyncSmsDao(): InitialSyncSmsDao
}
