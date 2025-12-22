package com.apprerum.creditcardtracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.data.local.entity.BankEntity
import com.apprerum.creditcardtracker.data.local.entity.CreditCardEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CardManagementViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    val cards: StateFlow<List<CreditCardEntity>> = repository.getAllCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val banks: StateFlow<List<BankEntity>> = repository.getAllBanks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addCard(bankName: String, last4Digits: String, cardName: String?) {
        viewModelScope.launch {
            val uniqueKey = "${bankName}_$last4Digits"
            repository.insertCard(
                CreditCardEntity(
                    uniqueKey = uniqueKey,
                    bankName = bankName,
                    last4Digits = last4Digits,
                    cardName = cardName
                )
            )
        }
    }

    fun updateCard(oldCard: CreditCardEntity, newBankName: String, newCardName: String?) {
        viewModelScope.launch {
            if (oldCard.bankName != newBankName) {
                // Bank changed, need to create new card and delete old
                val newUniqueKey = "${newBankName}_${oldCard.last4Digits}"
                repository.insertCard(
                    CreditCardEntity(
                        uniqueKey = newUniqueKey,
                        bankName = newBankName,
                        last4Digits = oldCard.last4Digits,
                        cardName = newCardName
                    )
                )
                repository.deleteCard(oldCard)
            } else {
                // Just update name
                repository.insertCard(oldCard.copy(cardName = newCardName))
            }
        }
    }

    fun deleteCard(card: CreditCardEntity) {
        viewModelScope.launch {
            repository.deleteCard(card)
        }
    }
}
