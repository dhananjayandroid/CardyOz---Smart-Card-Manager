package com.apprerum.creditcardtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "statements")
data class StatementEntity(
    @PrimaryKey
    val uniqueKey: String, // cardUniqueKey_dueDateMillis
    val cardUniqueKey: String,
    val statementDate: Long = System.currentTimeMillis(),
    val dueDate: Long,
    val totalAmountDue: Double,
    val minimumAmountDue: Double? = null,
    val paidAmount: Double = 0.0,
    val isPaid: Boolean = false,
    val smsBody: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val modifiedAt: Long = System.currentTimeMillis()
)
