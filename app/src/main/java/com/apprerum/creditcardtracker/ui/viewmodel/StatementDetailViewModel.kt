package com.apprerum.creditcardtracker.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.data.local.entity.CreditCardEntity
import com.apprerum.creditcardtracker.data.local.entity.PaymentEntity
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatementDetailViewModel @Inject constructor(
    private val repository: AppRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val statementId: String = checkNotNull(savedStateHandle["statementId"])

    // Use a Flow to observe changes in the statement (e.g., when marked as paid)
    // We need to ensure repository.getStatement returns a Flow or we poll/refresh it.
    // Since getStatement is suspend, we can't observe it directly unless we change the DAO.
    // However, for now, we can manually refresh or use a MutableStateFlow that we update.
    // BETTER APPROACH: Use a Flow from the DB.
    // I will assume for now that I can't easily change the DAO to Flow for getStatement without breaking other things (it returns StatementEntity?).
    // Actually, I can add a Flow version to DAO.
    // Let's check AppRepository again. It has getStatement(uniqueKey) as suspend.
    // I should add getStatementFlow(uniqueKey) to Repository and DAO.
    
    // Wait, I already modified AppRepository and StatementDao in previous steps to add getStatementsForCard.
    // I should also add getStatementFlow to them to make this reactive.
    
    // For this step, I will first modify the ViewModel to use a refresh mechanism or just assume I will add the Flow.
    // Let's add the Flow to Repository first in the next step.
    // But to save steps, I will implement the ViewModel assuming the Flow exists, then go add it.
    // Actually, I can't compile if I do that.
    
    // Alternative: Use a MutableStateFlow and refresh it.
    private val _refreshTrigger = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(replay = 1)
    
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val statement: StateFlow<StatementEntity?> = _refreshTrigger.onStart { emit(Unit) }
        .flatMapLatest {
            flow { emit(repository.getStatement(statementId)) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val card: StateFlow<CreditCardEntity?> = statement
        .flatMapLatest { stmt ->
            if (stmt != null) {
                flow { emit(repository.getCard(stmt.cardUniqueKey)) }
            } else {
                flow { emit(null) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val payments: StateFlow<List<PaymentEntity>> = repository.getPaymentsByStatement(statementId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val smsList: StateFlow<List<StatementDetailSmsItem>> = combine(
        repository.getSmsByStatement(statementId),
        repository.getPaymentsByStatement(statementId)
    ) { statementSms, payments ->
        val paymentSignatures = payments.mapNotNull { payment ->
            payment.smsBody
                ?.takeUnless { it.isBlank() || it == "Manual Payment" }
                ?.let { SmsSignature(payment.paymentDate, it) }
        }.toSet()

        val statementSignatures = statementSms.map { sms -> SmsSignature(sms.date, sms.body) }.toSet()

        val statementItems = statementSms.map { sms ->
            val signature = SmsSignature(sms.date, sms.body)
            StatementDetailSmsItem(
                id = sms.uniqueKey,
                address = sms.address,
                body = sms.body,
                date = sms.date,
                type = if (signature in paymentSignatures) {
                    StatementDetailSmsType.PAYMENT
                } else {
                    StatementDetailSmsType.STATEMENT
                }
            )
        }

        val paymentItems = payments.mapNotNull { payment ->
            val smsBody = payment.smsBody
                ?.takeUnless { it.isBlank() || it == "Manual Payment" }
                ?: return@mapNotNull null
            val signature = SmsSignature(payment.paymentDate, smsBody)
            if (signature in statementSignatures) {
                return@mapNotNull null
            }

            StatementDetailSmsItem(
                id = "payment-${payment.id}-${payment.paymentDate}",
                address = "Payment alert",
                body = smsBody,
                date = payment.paymentDate,
                type = StatementDetailSmsType.PAYMENT
            )
        }

        (statementItems + paymentItems).sortedByDescending { it.date }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun markAsPaid() {
        viewModelScope.launch {
            val currentStatement = statement.value ?: return@launch
            repository.updateStatement(currentStatement.copy(isPaid = true, paidAmount = currentStatement.totalAmountDue))
            _refreshTrigger.emit(Unit) // Refresh the statement flow
        }
    }
    
    fun addPayment(amount: Double, date: Long) {
        viewModelScope.launch {
            val currentStatement = statement.value ?: return@launch
            val payment = PaymentEntity(
                statementKey = currentStatement.uniqueKey,
                amount = amount,
                paymentDate = date,
                smsBody = "Manual Payment"
            )
            repository.insertPayment(payment)
            
            // Update statement paid amount
            val newPaidAmount = currentStatement.paidAmount + amount
            // Consider paid if gap is less than or equal to 1.0
            val isFullyPaid = newPaidAmount >= (currentStatement.totalAmountDue - 1.0)
            
            repository.updateStatement(currentStatement.copy(
                paidAmount = newPaidAmount,
                isPaid = isFullyPaid
            ))
            _refreshTrigger.emit(Unit)
        }
    }
}

data class StatementDetailSmsItem(
    val id: String,
    val address: String,
    val body: String,
    val date: Long,
    val type: StatementDetailSmsType
)

enum class StatementDetailSmsType {
    STATEMENT,
    PAYMENT
}

private data class SmsSignature(
    val date: Long,
    val body: String
)
