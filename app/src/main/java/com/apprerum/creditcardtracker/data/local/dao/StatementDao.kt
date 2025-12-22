package com.apprerum.creditcardtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StatementDao {
    @Query("SELECT * FROM statements ORDER BY dueDate DESC")
    fun getAllStatements(): Flow<List<StatementEntity>>

    @Query("SELECT * FROM statements WHERE uniqueKey = :uniqueKey")
    suspend fun getStatement(uniqueKey: String): StatementEntity?

    @Query("SELECT * FROM statements WHERE cardUniqueKey = :cardUniqueKey ORDER BY dueDate DESC")
    fun getStatementsByCard(cardUniqueKey: String): Flow<List<StatementEntity>>

    @Query("SELECT * FROM statements WHERE cardUniqueKey = :cardUniqueKey ORDER BY dueDate DESC")
    suspend fun getStatementsForCard(cardUniqueKey: String): List<StatementEntity>

    @Query("SELECT * FROM statements WHERE isPaid = 0 ORDER BY dueDate ASC")
    fun getUnpaidStatements(): Flow<List<StatementEntity>>

    @Query("SELECT * FROM statements WHERE isPaid = 0 AND dueDate BETWEEN :startMillis AND :endMillis")
    suspend fun getUnpaidStatementsDueBetween(startMillis: Long, endMillis: Long): List<StatementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatement(statement: StatementEntity)

    @Update
    suspend fun updateStatement(statement: StatementEntity)

    @Delete
    suspend fun deleteStatement(statement: StatementEntity)
}
