package com.apprerum.creditcardtracker.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.Telephony
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.domain.sms.SmsParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PermissionViewModel @Inject constructor(
    application: Application,
    private val smsParser: SmsParser
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<PermissionUiState>(PermissionUiState.Idle)
    val uiState: StateFlow<PermissionUiState> = _uiState.asStateFlow()

    fun startSmsSync() {
        viewModelScope.launch {
            _uiState.value = PermissionUiState.Loading(0, 0, "Starting SMS analysis...")
            
            try {
                withContext(Dispatchers.IO) {
                    val context = getApplication<Application>().applicationContext
                    val smsList = readAllSms(context)
                    
                    val total = smsList.size
                    var processed = 0
                    var statementsFound = 0
                    var paymentsFound = 0

                    smsList.forEach { sms ->
                        val result = smsParser.parseSms(sms.address, sms.body, sms.date)
                        if (result != null) {
                            if (result.isStatement) statementsFound++
                            if (result.isPayment) paymentsFound++
                        }
                        processed++
                        
                        if (processed % 50 == 0 || processed == total) {
                            withContext(Dispatchers.Main) {
                                _uiState.value = PermissionUiState.Loading(
                                    processed, 
                                    total, 
                                    "Processed $processed / $total messages"
                                )
                            }
                        }
                    }
                    
                    withContext(Dispatchers.Main) {
                        _uiState.value = PermissionUiState.Success(statementsFound, paymentsFound)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = PermissionUiState.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    private fun readAllSms(context: Context): List<SmsData> {
        val smsList = mutableListOf<SmsData>()
        val uri = Uri.parse("content://sms/inbox")
        val projection = arrayOf(Telephony.Sms._ID, Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE)
        
        try {
            val cursor = context.contentResolver.query(
                uri,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC"
            )

            cursor?.use {
                val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
                val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)

                while (it.moveToNext()) {
                    val address = it.getString(addressIndex) ?: ""
                    val body = it.getString(bodyIndex) ?: ""
                    val date = it.getLong(dateIndex)
                    
                    smsList.add(SmsData(address, body, date))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
        
        return smsList
    }
}

data class SmsData(
    val address: String,
    val body: String,
    val date: Long
)

sealed class PermissionUiState {
    object Idle : PermissionUiState()
    data class Loading(val current: Int, val total: Int, val message: String) : PermissionUiState()
    data class Success(val statements: Int, val payments: Int) : PermissionUiState()
    data class Error(val message: String) : PermissionUiState()
}
