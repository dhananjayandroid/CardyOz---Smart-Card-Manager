package com.apprerum.creditcardtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.apprerum.creditcardtracker.data.local.entity.BankEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BankDao {
    @Query("SELECT * FROM banks")
    fun getAllBanks(): Flow<List<BankEntity>>

    @Query("SELECT * FROM banks WHERE name = :name")
    suspend fun getBank(name: String): BankEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBank(bank: BankEntity)

    @Update
    suspend fun updateBank(bank: BankEntity)

    @Delete
    suspend fun deleteBank(bank: BankEntity)
}
