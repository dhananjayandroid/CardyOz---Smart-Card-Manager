package com.apprerum.creditcardtracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class StatementManagementViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val _allStatements = repository.getAllStatements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filters
    private val _selectedYear = MutableStateFlow<Int?>(null)
    val selectedYear: StateFlow<Int?> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow<Int?>(null)
    val selectedMonth: StateFlow<Int?> = _selectedMonth.asStateFlow()

    private val _selectedBank = MutableStateFlow<String?>(null)
    val selectedBank: StateFlow<String?> = _selectedBank.asStateFlow()

    // Filter Options
    val years: StateFlow<List<Int>> = _allStatements.map { statements ->
        statements.map { 
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = it.dueDate
            calendar.get(Calendar.YEAR)
        }.distinct().sortedDescending()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val months: StateFlow<List<Int>> = _allStatements.map { statements ->
        statements.map {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = it.dueDate
            calendar.get(Calendar.MONTH)
        }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val banks: StateFlow<List<String>> = repository.getAllCards().map { cards ->
        cards.map { it.bankName }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val cards = repository.getAllCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Statements Grouped by Card
    val statementsByCard: StateFlow<Map<String, List<StatementEntity>>> = combine(
        _allStatements,
        _selectedYear,
        _selectedMonth,
        _selectedBank,
        repository.getAllCards()
    ) { statements, year, month, bank, cards ->
        statements.filter { statement ->
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = statement.dueDate
            val statementYear = calendar.get(Calendar.YEAR)
            val statementMonth = calendar.get(Calendar.MONTH)
            
            // Find the card for this statement to check bank name
            val card = cards.find { it.uniqueKey == statement.cardUniqueKey }
            val statementBank = card?.bankName

            (year == null || statementYear == year) &&
            (month == null || statementMonth == month) &&
            (bank == null || statementBank == bank)
        }.groupBy { it.cardUniqueKey }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun setYearFilter(year: Int?) {
        _selectedYear.value = year
    }

    fun setMonthFilter(month: Int?) {
        _selectedMonth.value = month
    }

    fun setBankFilter(bank: String?) {
        _selectedBank.value = bank
    }

    fun addStatement(statement: StatementEntity) {
        viewModelScope.launch {
            repository.insertStatement(statement)
        }
    }

    fun updateStatement(statement: StatementEntity) {
        viewModelScope.launch {
            repository.updateStatement(statement)
        }
    }

    fun deleteStatement(statement: StatementEntity) {
        viewModelScope.launch {
            repository.deleteStatement(statement)
        }
    }
}
