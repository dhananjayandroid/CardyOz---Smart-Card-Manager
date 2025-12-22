package com.apprerum.creditcardtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val statementKey: String,
    val amount: Double,
    val paymentDate: Long,
    val smsBody: String? = null,
    val isDismissed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
