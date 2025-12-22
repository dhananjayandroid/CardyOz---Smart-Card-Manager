package com.apprerum.creditcardtracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    // Simplified analytics: Total spending, Bank-wise, Card-wise
    // In a real app, this would support date filtering (Monthly/Annual)

    private val _selectedTab = MutableStateFlow(0) // 0: Monthly, 1: Annual
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    val allPayments = repository.getAllPayments()

    private val _isFinancialYear = MutableStateFlow(false)
    val isFinancialYear: StateFlow<Boolean> = _isFinancialYear.asStateFlow()

    private val filteredPayments = combine(
        allPayments,
        _selectedTab,
        _selectedYear,
        _selectedMonth,
        _isFinancialYear
    ) { payments, tab, year, month, isFy ->
        payments.filter { payment ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = payment.paymentDate
            val paymentYear = cal.get(Calendar.YEAR)
            val paymentMonth = cal.get(Calendar.MONTH)

            if (tab == 0) { // Monthly
                paymentYear == year && paymentMonth == month
            } else { // Annual
                if (isFy) {
                    // Financial Year: April 1st of 'year' to March 31st of 'year + 1'
                    // Actually, usually "FY 2024" means April 2024 to March 2025.
                    // Or "FY 2023-24" means April 2023 to March 2024.
                    // Let's assume the selected year is the start year.
                    val fyStart = Calendar.getInstance().apply {
                        set(year, Calendar.APRIL, 1, 0, 0, 0)
                    }
                    val fyEnd = Calendar.getInstance().apply {
                        set(year + 1, Calendar.MARCH, 31, 23, 59, 59)
                    }
                    payment.paymentDate >= fyStart.timeInMillis && payment.paymentDate <= fyEnd.timeInMillis
                } else {
                    paymentYear == year
                }
            }
        }
    }

    val totalSpending: StateFlow<Double> = filteredPayments.map { payments ->
        payments.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val bankWiseSpend: StateFlow<Map<String, Double>> = combine(filteredPayments, repository.getAllCards()) { payments, cards ->
        val cardBankMap = cards.associate { it.uniqueKey to it.bankName }
        
        payments.groupBy { payment ->
            if (payment.statementKey == "UNLINKED") {
                "Unlinked"
            } else {
                val cardKey = payment.statementKey.substringBeforeLast("_")
                cardBankMap[cardKey] ?: "Unknown"
            }
        }.mapValues { entry ->
            entry.value.sumOf { it.amount }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val cardWiseSpend: StateFlow<Map<String, Double>> = combine(filteredPayments, repository.getAllCards()) { payments, cards ->
        val cardNameMap = cards.associate { it.uniqueKey to "${it.bankName} - ${it.last4Digits}" }
        
        payments.groupBy { payment ->
            if (payment.statementKey == "UNLINKED") {
                "Unlinked"
            } else {
                val cardKey = payment.statementKey.substringBeforeLast("_")
                cardNameMap[cardKey] ?: "Unknown Card"
            }
        }.mapValues { entry ->
            entry.value.sumOf { it.amount }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun setTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun setYear(year: Int) {
        _selectedYear.value = year
    }

    fun setMonth(month: Int) {
        _selectedMonth.value = month
    }

    fun toggleFinancialYear(isFy: Boolean) {
        _isFinancialYear.value = isFy
    }
}
