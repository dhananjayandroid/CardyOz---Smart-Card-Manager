package com.apprerum.creditcardtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class CreditCardEntity(
    @PrimaryKey
    val uniqueKey: String, // bankName_last4Digits
    val bankName: String,
    val last4Digits: String,
    val cardName: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val modifiedAt: Long = System.currentTimeMillis()
)
