package com.apprerum.creditcardtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "banks")
data class BankEntity(
    @PrimaryKey
    val name: String,
    val logoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val modifiedAt: Long = System.currentTimeMillis()
)
