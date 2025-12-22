package com.apprerum.creditcardtracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.data.local.entity.BankEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BankManagementViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    val banks: StateFlow<List<BankEntity>> = repository.getAllBanks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addBank(name: String) {
        viewModelScope.launch {
            repository.insertBank(BankEntity(name = name))
        }
    }

    fun updateBank(oldBank: BankEntity, newName: String) {
        viewModelScope.launch {
            if (oldBank.name != newName) {
                repository.insertBank(BankEntity(name = newName))
                // Migrate cards
                val cards = repository.getCardsByBank(oldBank.name)
                cards.forEach { card ->
                    val newCard = card.copy(
                        uniqueKey = "${newName}_${card.last4Digits}",
                        bankName = newName
                    )
                    repository.insertCard(newCard)
                    repository.deleteCard(card)
                }
                repository.deleteBank(oldBank)
            }
        }
    }

    fun deleteBank(bank: BankEntity) {
        viewModelScope.launch {
            // Delete associated cards first
            val cards = repository.getCardsByBank(bank.name)
            cards.forEach { card ->
                repository.deleteCard(card)
            }
            repository.deleteBank(bank)
        }
    }
}
