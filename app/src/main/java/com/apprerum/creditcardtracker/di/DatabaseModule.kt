package com.apprerum.creditcardtracker.di

import android.content.Context
import androidx.room.Room
import com.apprerum.creditcardtracker.data.local.AppDatabase
import com.apprerum.creditcardtracker.data.local.dao.BankDao
import com.apprerum.creditcardtracker.data.local.dao.CreditCardDao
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

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "credit_card_tracker_db"
        ).build()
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
}
