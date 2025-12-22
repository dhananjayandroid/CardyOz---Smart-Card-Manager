package com.apprerum.creditcardtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sms")
data class SmsEntity(
    @PrimaryKey
    val uniqueKey: String, // address_dateMillis
    val address: String,
    val body: String,
    val date: Long,
    val statementKey: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val modifiedAt: Long = System.currentTimeMillis()
)
