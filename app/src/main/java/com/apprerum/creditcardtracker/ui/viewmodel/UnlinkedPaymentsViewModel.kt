package com.apprerum.creditcardtracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.data.local.entity.PaymentEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UnlinkedPaymentsViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    // Group by bank name extracted from SMS body or address (simplified for now)
    val unlinkedPayments: StateFlow<Map<String, List<PaymentEntity>>> = repository.getUnlinkedPayments()
        .map { payments ->
            payments.groupBy { payment ->
                // Heuristic to guess bank from SMS body or default to "Unknown"
                // In real app, this would use the SmsParser logic or stored metadata
                val body = payment.smsBody?.uppercase() ?: ""
                when {
                    body.contains("HDFC") -> "HDFC Bank"
                    body.contains("ICICI") -> "ICICI Bank"
                    body.contains("SBI") -> "SBI Card"
                    body.contains("AXIS") -> "Axis Bank"
                    body.contains("AMEX") -> "American Express"
                    else -> "Unknown Bank"
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val allStatements = repository.getAllStatements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun dismissPayment(payment: PaymentEntity) {
        viewModelScope.launch {
            repository.updatePayment(payment.copy(isDismissed = true))
        }
    }

    fun linkPaymentToStatement(payment: PaymentEntity, statementKey: String) {
        viewModelScope.launch {
            repository.updatePayment(payment.copy(statementKey = statementKey))
        }
    }

    fun clearAllUnlinkedPayments() {
        viewModelScope.launch {
            val currentUnlinked = unlinkedPayments.value.values.flatten()
            currentUnlinked.forEach { payment ->
                repository.updatePayment(payment.copy(isDismissed = true))
            }
        }
    }
}
