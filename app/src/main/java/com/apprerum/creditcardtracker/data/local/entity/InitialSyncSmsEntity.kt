package com.apprerum.creditcardtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "initial_sync_sms")
data class InitialSyncSmsEntity(
    @PrimaryKey
    val uniqueKey: String,
    val address: String,
    val body: String,
    val date: Long,
    val scanRange: String,
    val parserCategory: String,
    val isStatement: Boolean,
    val isPayment: Boolean,
    val statementKey: String? = null,
    val paymentAmount: Double? = null,
    val statementTotalAmount: Double? = null,
    val statementMinimumAmount: Double? = null,
    val dueDate: Long? = null,
    val importedAt: Long = System.currentTimeMillis()
)
