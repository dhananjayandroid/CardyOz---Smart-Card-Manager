package com.apprerum.creditcardtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.apprerum.creditcardtracker.data.local.entity.SmsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SmsDao {
    @Query("SELECT * FROM sms ORDER BY date DESC")
    fun getAllSms(): Flow<List<SmsEntity>>

    @Query("SELECT * FROM sms WHERE uniqueKey = :uniqueKey")
    suspend fun getSms(uniqueKey: String): SmsEntity?

    @Query("SELECT * FROM sms WHERE statementKey = :statementKey ORDER BY date DESC")
    fun getSmsByStatement(statementKey: String): Flow<List<SmsEntity>>

    @Query("SELECT * FROM sms WHERE statementKey = :statementKey ORDER BY date DESC")
    suspend fun getSmsForStatement(statementKey: String): List<SmsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSms(sms: SmsEntity)

    @Update
    suspend fun updateSms(sms: SmsEntity)

    @Delete
    suspend fun deleteSms(sms: SmsEntity)
}
