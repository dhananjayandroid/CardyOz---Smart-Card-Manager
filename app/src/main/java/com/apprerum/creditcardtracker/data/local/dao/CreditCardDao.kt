package com.apprerum.creditcardtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.apprerum.creditcardtracker.data.local.entity.CreditCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CreditCardDao {
    @Query("SELECT * FROM cards")
    fun getAllCards(): Flow<List<CreditCardEntity>>

    @Query("SELECT * FROM cards WHERE uniqueKey = :uniqueKey")
    suspend fun getCard(uniqueKey: String): CreditCardEntity?

    @Query("SELECT * FROM cards WHERE bankName = :bankName")
    suspend fun getCardsByBank(bankName: String): List<CreditCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CreditCardEntity)

    @Update
    suspend fun updateCard(card: CreditCardEntity)

    @Delete
    suspend fun deleteCard(card: CreditCardEntity)
}
