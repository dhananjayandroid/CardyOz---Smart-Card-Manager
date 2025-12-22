package com.apprerum.creditcardtracker.domain.sms

import com.apprerum.creditcardtracker.data.local.entity.PaymentEntity
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity

data class SmsParseResult(
    val statement: StatementEntity? = null,
    val payment: PaymentEntity? = null,
    val isStatement: Boolean = false,
    val isPayment: Boolean = false
)
