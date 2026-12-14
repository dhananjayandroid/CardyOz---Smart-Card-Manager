package com.apprerum.creditcardtracker.data.repository

import android.content.Context
import android.provider.Telephony
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsReader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    data class SmsData(
        val address: String,
        val body: String,
        val date: Long
    )

    fun getAllInboxSms(): List<SmsData> = getInboxSmsFrom(null)

    fun getSmsReceivedAfter(timestamp: Long): List<SmsData> {
        return getInboxSmsFrom(timestamp)
    }

    private fun getInboxSmsFrom(startTimestamp: Long?): List<SmsData> {
        val smsList = mutableListOf<SmsData>()
        val projection = arrayOf(
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )
        val selection = startTimestamp?.let { "${Telephony.Sms.DATE} >= ?" }
        val selectionArgs = startTimestamp?.let { arrayOf(it.toString()) }
        val sortOrder = "${Telephony.Sms.DATE} ASC"

        try {
            val cursor = context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )

            cursor?.use {
                val addressIdx = it.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIdx = it.getColumnIndex(Telephony.Sms.BODY)
                val dateIdx = it.getColumnIndex(Telephony.Sms.DATE)

                while (it.moveToNext()) {
                    val address = it.getString(addressIdx)
                    val body = it.getString(bodyIdx)
                    val date = it.getLong(dateIdx)

                    if (address != null && body != null) {
                        smsList.add(SmsData(address, body, date))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return smsList
    }
}
