package com.apprerum.creditcardtracker.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.apprerum.creditcardtracker.data.local.AppDatabase
import com.apprerum.creditcardtracker.data.local.dao.BankDao
import com.apprerum.creditcardtracker.data.local.dao.CreditCardDao
import com.apprerum.creditcardtracker.data.local.dao.InitialSyncSmsDao
import com.apprerum.creditcardtracker.data.local.dao.PaymentDao
import com.apprerum.creditcardtracker.data.local.dao.SmsDao
import com.apprerum.creditcardtracker.data.local.dao.StatementDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    internal val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `initial_sync_sms` (
                    `uniqueKey` TEXT NOT NULL,
                    `address` TEXT NOT NULL,
                    `body` TEXT NOT NULL,
                    `date` INTEGER NOT NULL,
                    `scanRange` TEXT NOT NULL,
                    `parserCategory` TEXT NOT NULL,
                    `isStatement` INTEGER NOT NULL,
                    `isPayment` INTEGER NOT NULL,
                    `statementKey` TEXT,
                    `paymentAmount` REAL,
                    `statementTotalAmount` REAL,
                    `statementMinimumAmount` REAL,
                    `dueDate` INTEGER,
                    `importedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`uniqueKey`)
                )
                """.trimIndent()
            )
        }
    }

    internal val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                ALTER TABLE `statements`
                ADD COLUMN `statementDate` INTEGER NOT NULL DEFAULT 0
                """.trimIndent()
            )
            database.execSQL(
                """
                UPDATE `statements`
                SET `statementDate` = CASE
                    WHEN `uniqueKey` LIKE '%PLACEHOLDER' THEN `createdAt`
                    WHEN `dueDate` > 0 THEN `dueDate` - 20 * 24 * 60 * 60 * 1000
                    ELSE `createdAt`
                END
                WHERE `statementDate` = 0
                """.trimIndent()
            )
        }
    }

    internal val ALL_MIGRATIONS = arrayOf(MIGRATION_2_3, MIGRATION_3_4)

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "credit_card_tracker_db"
        ).addMigrations(*ALL_MIGRATIONS).build()
    }

    @Provides
    fun provideBankDao(database: AppDatabase): BankDao = database.bankDao()

    @Provides
    fun provideCreditCardDao(database: AppDatabase): CreditCardDao = database.creditCardDao()

    @Provides
    fun provideStatementDao(database: AppDatabase): StatementDao = database.statementDao()

    @Provides
    fun providePaymentDao(database: AppDatabase): PaymentDao = database.paymentDao()

    @Provides
    fun provideSmsDao(database: AppDatabase): SmsDao = database.smsDao()

    @Provides
    fun provideInitialSyncSmsDao(database: AppDatabase): InitialSyncSmsDao = database.initialSyncSmsDao()
}
