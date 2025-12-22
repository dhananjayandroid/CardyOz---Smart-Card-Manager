package com.apprerum.creditcardtracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.data.local.entity.CreditCardEntity
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroupedStatements(
    val card: CreditCardEntity?,
    val statements: List<StatementEntity>,
    val totalDue: Double
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: AppRepository,
    private val preferencesManager: com.apprerum.creditcardtracker.data.local.PreferencesManager
) : ViewModel() {

    val lastSmsSyncTime: StateFlow<Long?> = preferencesManager.lastSmsSyncTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _statements = repository.getUnpaidStatements()
    private val _cards = repository.getAllCards()

    val overdueGrouped: StateFlow<List<GroupedStatements>> = combine(_statements, _cards) { statements, cards ->
        val now = System.currentTimeMillis()
        val overdue = statements.filter { it.dueDate < now }
        groupStatements(overdue, cards)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upcomingGrouped: StateFlow<List<GroupedStatements>> = combine(_statements, _cards) { statements, cards ->
        val now = System.currentTimeMillis()
        val upcoming = statements.filter { it.dueDate >= now }
        groupStatements(upcoming, cards)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalOverdue: StateFlow<Double> = overdueGrouped.combine(overdueGrouped) { list, _ ->
        list.sumOf { it.totalDue }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalUpcoming: StateFlow<Double> = upcomingGrouped.combine(upcomingGrouped) { list, _ ->
        list.sumOf { it.totalDue }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalDue: StateFlow<Double> = combine(totalOverdue, totalUpcoming) { overdue, upcoming ->
        overdue + upcoming
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val paidThisMonth: StateFlow<Double> = repository.getAllPayments().map { payments ->
        val calendar = java.util.Calendar.getInstance()
        val currentMonth = calendar.get(java.util.Calendar.MONTH)
        val currentYear = calendar.get(java.util.Calendar.YEAR)
        
        payments.filter { 
            calendar.timeInMillis = it.paymentDate
            calendar.get(java.util.Calendar.MONTH) == currentMonth && calendar.get(java.util.Calendar.YEAR) == currentYear
        }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val paidThisYear: StateFlow<Double> = repository.getAllPayments().map { payments ->
        val calendar = java.util.Calendar.getInstance()
        val currentYear = calendar.get(java.util.Calendar.YEAR)
        
        payments.filter { 
            calendar.timeInMillis = it.paymentDate
            calendar.get(java.util.Calendar.YEAR) == currentYear
        }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private fun groupStatements(
        statements: List<StatementEntity>,
        cards: List<CreditCardEntity>
    ): List<GroupedStatements> {
        return statements.groupBy { it.cardUniqueKey }.map { (cardKey, cardStatements) ->
            val card = cards.find { it.uniqueKey == cardKey }
            val total = cardStatements.sumOf { it.totalAmountDue - it.paidAmount }
            GroupedStatements(card, cardStatements.sortedBy { it.dueDate }, total)
        }.sortedBy { it.statements.firstOrNull()?.dueDate ?: 0L }
    }

    fun markAsPaid(statement: StatementEntity) {
        viewModelScope.launch {
            repository.updateStatement(statement.copy(isPaid = true, paidAmount = statement.totalAmountDue))
        }
    }
    
    fun markAllAsPaid(statements: List<StatementEntity>) {
        viewModelScope.launch {
            statements.forEach { statement ->
                repository.updateStatement(statement.copy(isPaid = true, paidAmount = statement.totalAmountDue))
            }
        }
    }
}
