package com.apprerum.creditcardtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.apprerum.creditcardtracker.data.local.entity.PaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY paymentDate DESC")
    fun getAllPayments(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE statementKey = :statementKey ORDER BY paymentDate DESC")
    fun getPaymentsByStatement(statementKey: String): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE statementKey = :statementKey ORDER BY paymentDate DESC")
    suspend fun getPaymentsForStatement(statementKey: String): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE statementKey = 'UNLINKED' AND isDismissed = 0 ORDER BY paymentDate DESC")
    fun getUnlinkedPayments(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE statementKey = 'UNLINKED' AND isDismissed = 0 ORDER BY paymentDate DESC")
    suspend fun getUnlinkedPaymentsNow(): List<PaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity)

    @Update
    suspend fun updatePayment(payment: PaymentEntity)

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)
}
