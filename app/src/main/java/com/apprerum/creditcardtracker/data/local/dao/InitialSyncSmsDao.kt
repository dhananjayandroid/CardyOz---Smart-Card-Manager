package com.apprerum.creditcardtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.apprerum.creditcardtracker.data.local.entity.InitialSyncSmsEntity

@Dao
interface InitialSyncSmsDao {
    @Query("SELECT * FROM initial_sync_sms ORDER BY date DESC")
    suspend fun getAll(): List<InitialSyncSmsEntity>

    @Query("SELECT COUNT(*) FROM initial_sync_sms")
    suspend fun countAll(): Int

    @Query("SELECT COUNT(*) FROM initial_sync_sms WHERE parserCategory != 'IGNORED'")
    suspend fun countDetected(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<InitialSyncSmsEntity>)

    @Query("DELETE FROM initial_sync_sms")
    suspend fun clearAll()
}
