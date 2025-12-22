package com.apprerum.creditcardtracker.domain.sms

import com.apprerum.creditcardtracker.data.local.entity.BankEntity
import com.apprerum.creditcardtracker.data.local.entity.CreditCardEntity
import com.apprerum.creditcardtracker.data.local.entity.PaymentEntity
import com.apprerum.creditcardtracker.data.local.entity.SmsEntity
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import java.util.Calendar
import java.util.Date
import java.util.regex.Pattern
import javax.inject.Inject
import kotlin.math.abs

class SmsParser @Inject constructor(
    private val repository: AppRepository
) {
    companion object {
        val bankKeywords = listOf(
            "HDFC", "ICICI", "SBI", "AXIS", "KOTAK", "CITI", "STANDARD CHARTERED",
            "HSBC", "YES BANK", "INDUSIND", "RBL", "BOB", "PNB", "CANARA",
            "IDBI", "UNION BANK", "BANK OF BARODA", "IDFC", "AU BANK", "AMEX",
            "FEDERAL BANK", "SLICE", "BANDHAN", "IDFC FIRST", "JANA SMALL FINANCE"
        )

        private val senderMappings = mapOf(
            "INDUSIND" to listOf("INDBNK", "INDUS", "INDUSIND", "IND"),
            "AXIS" to listOf("AXSBNK", "AXIS", "AXISBK"),
            "HDFC" to listOf("HDFCBK", "HDFC"),
            "ICICI" to listOf("ICICIB", "ICICI"),
            "SBI" to listOf("SBICARD", "SBI", "SBICRD"),
            "KOTAK" to listOf("KOTAK", "KOTAKB"),
            "FEDERAL BANK" to listOf("FEDBK", "FEDERAL", "FED"),
            "RBL" to listOf("RBLBNK", "RBL"),
            "YES BANK" to listOf("YESBNK", "YES"),
            "AMEX" to listOf("AMEX", "AECARD"),
            "PNB" to listOf("PNB", "PNBSMS"),
            "BOB" to listOf("BOB", "BOBSMS", "BARODA"),
            "BANK OF BARODA" to listOf("BOB", "BOBSMS", "BARODA"),
            "CITI" to listOf("CITI", "CITIBK"),
            "IDFC" to listOf("IDFC", "IDFCBK", "IDFCFB"),
            "IDFC FIRST" to listOf("IDFC", "IDFCBK", "IDFCFB"),
            "SLICE" to listOf("SLICE", "SLICEC"),
            "AU BANK" to listOf("AUBANK", "AU"),
            "IDBI" to listOf("IDBI", "IDBIBK"),
            "UNION BANK" to listOf("UNION", "UBI"),
            "CANARA" to listOf("CANARA", "CANBNK")
        )

        val cardNumberPattern = Pattern.compile(
            "(\\d{4})[\\s\\*]*$|[xX\\*]{2,12}(\\d{4})|ending\\s+(?:with\\s+)?(\\d{4})|card\\s+(?:ending\\s+)?(?:with\\s+)?(\\d{4})|card\\s+(?:\\*\\*|\\*\\*\\*\\*|\\*\\*\\*)\\s*(\\d{4})|card\\s+(\\d{4})|for\\s+(\\d{4})\\s|card\\s+no\\.?\\s*(\\d{4})|[xX\\*]+(\\d{2})(?!\\d)",
            Pattern.CASE_INSENSITIVE
        )
        val amountPattern = Pattern.compile(
            "(?:Rs\\.?\\s*|INR\\s*|₹\\s*|rs\\.?\\s*)(?:Dr\\.\\s*)?(\\d+(?:,\\d+)*(?:\\.\\d{1,2})?)",
            Pattern.CASE_INSENSITIVE
        )
        
        // Priority 1 Keyword Patterns for Due Date
        val keywordDatePatterns = listOf(
            Pattern.compile("payable\\s+by[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("due\\s+on[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("due\\s+date[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("payment\\s+due\\s+on[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE)
        )

        // General Date Pattern
        val datePattern = Pattern.compile(
            "(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|(\\d{1,2})-([A-Z]{3})-(\\d{2,4})|due\\s+date[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|due\\s+on[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|payable\\s+by[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|payment\\s+due\\s+on[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|(\\d{1,2})(?:st|nd|rd|th)?\\s+([A-Z]{3})[\\x27\\s-]*(\\d{2,4})",
            Pattern.CASE_INSENSITIVE
        )
    }

    suspend fun parseSms(address: String, body: String, smsDate: Long): SmsParseResult? {
        val upperBody = body.uppercase()
        val lowerBody = body.lowercase()

        if (!isCreditCardSms(body)) {
            return null
        }

        if (lowerBody.contains("autopay reminder") ||
            lowerBody.contains("will be deducted") ||
            lowerBody.contains("deducted from") ||
            lowerBody.contains("ask eva") ||
            lowerBody.contains("resu.iofz") ||
            lowerBody.contains("pay now!") ||
            lowerBody.contains("bill due reminder") ||
            lowerBody.contains("bajaj pay") ||
            lowerBody.contains("m.bflcomm.in") ||
            lowerBody.contains("pre-approved") ||
            lowerBody.contains("eligible for") ||
            lowerBody.contains("apply now")
        ) {
            return null
        }

        if (isStatementSms(body)) {
            val statement = parseStatementSms(address, body, smsDate)
            if (statement != null) {
                return SmsParseResult(statement = statement, isStatement = true)
            }
        } else if (isPaymentSms(body)) {
            val result = parsePaymentSms(address, body, smsDate)
            if (result != null) {
                return result
            }
        }

        return null
    }

    private fun isCreditCardSms(body: String): Boolean {
        val lowerBody = body.lowercase()
        val upperBody = body.uppercase()

        // Direct credit card terms
        if (lowerBody.contains("credit card") ||
            lowerBody.contains("card bill") ||
            lowerBody.contains("card statement") ||
            lowerBody.contains("statement generated") ||
            lowerBody.contains("mini statement") ||
            lowerBody.contains("e-statement") ||
            lowerBody.contains("stmt alert") ||
            (lowerBody.contains("due date") && lowerBody.contains("card")) ||
            (lowerBody.contains("due by") && lowerBody.contains("card")) ||
            (lowerBody.contains("due on") && lowerBody.contains("card")) ||
            (lowerBody.contains("payable by") && lowerBody.contains("card")) ||
            (lowerBody.contains("minimum due") && lowerBody.contains("card")) ||
            (lowerBody.contains("total due") && lowerBody.contains("card")) ||
            (lowerBody.contains("amount due") && lowerBody.contains("card")) ||
            (lowerBody.contains("outstanding amount") && lowerBody.contains("card")) ||
            (lowerBody.contains("payment due") && lowerBody.contains("card")) ||
            (lowerBody.contains("total amount due") && lowerBody.contains("card"))) {
            return true
        }

        // Bank-specific patterns (require card context)
        if ((lowerBody.contains("hdfc") && lowerBody.contains("card")) ||
            (lowerBody.contains("icici") && lowerBody.contains("card")) ||
            (lowerBody.contains("sbi") && lowerBody.contains("card")) ||
            (lowerBody.contains("axis") && lowerBody.contains("card")) ||
            (lowerBody.contains("kotak") && lowerBody.contains("card")) ||
            (lowerBody.contains("yes bank") && lowerBody.contains("card")) ||
            (lowerBody.contains("indusind") && lowerBody.contains("card")) ||
            (lowerBody.contains("rbl") && lowerBody.contains("card")) ||
            (lowerBody.contains("pnb") && lowerBody.contains("card")) ||
            (lowerBody.contains("bob") && lowerBody.contains("card")) ||
            (lowerBody.contains("federal bank") && lowerBody.contains("card")) ||
            (lowerBody.contains("slice") && lowerBody.contains("card")) ||
            (lowerBody.contains("amex") && lowerBody.contains("card"))) {
            return true
        }

        // Payment confirmation patterns (must have card context)
        if ((lowerBody.contains("payment received") && lowerBody.contains("card")) ||
            (lowerBody.contains("payment processed") && lowerBody.contains("card")) ||
            (lowerBody.contains("transaction successful") && lowerBody.contains("card")) ||
            (lowerBody.contains("amount credited") && lowerBody.contains("card")) ||
            (lowerBody.contains("has been received") && lowerBody.contains("card")) ||
            (lowerBody.contains("repayment received") && lowerBody.contains("card"))) {
            return true
        }

        // Statement-related (must have card context)
        if (lowerBody.contains("statement") && lowerBody.contains("card") &&
            (lowerBody.contains("due") || lowerBody.contains("amount") || upperBody.contains("₹") || lowerBody.contains("rs") || lowerBody.contains("inr"))) {
            return true
        }

        // EMI and loan related (must have card context)
        if ((lowerBody.contains("emi due") && lowerBody.contains("card")) ||
            (lowerBody.contains("loan emi") && lowerBody.contains("card"))) {
            return true
        }

        // Transaction alerts with amounts (must have card context)
        if ((upperBody.contains("₹") || upperBody.contains("RS") || upperBody.contains("INR")) &&
            lowerBody.contains("card") &&
            (lowerBody.contains("credit") || lowerBody.contains("purchase") || lowerBody.contains("payment") || lowerBody.contains("statement"))) {
            return true
        }

        return false
    }

    private fun isStatementSms(body: String): Boolean {
        val lowerBody = body.lowercase()

        if (lowerBody.contains("has been received") ||
            lowerBody.contains("payment received") ||
            lowerBody.contains("amount credited") ||
            lowerBody.contains("credited to your") ||
            (lowerBody.contains("thank you") && lowerBody.contains("received")) ||
            lowerBody.contains("repayment of") ||
            lowerBody.contains("payment towards") ||
            lowerBody.contains("no payment due") ||
            lowerBody.contains("available credit limit")
        ) {
            return false
        }

        val hasStatementKeywords = lowerBody.contains("statement") ||
                lowerBody.contains("bill generated") ||
                lowerBody.contains("stmt alert") ||
                lowerBody.contains("e-statement") ||
                lowerBody.contains("mini statement") ||
                (lowerBody.contains("bill") && !lowerBody.contains("pay now")) ||
                lowerBody.contains("total amount due") ||
                lowerBody.contains("amount due") ||
                lowerBody.contains("is due on")

        val hasDueKeywords = lowerBody.contains("due date") ||
                lowerBody.contains("due by") ||
                lowerBody.contains("due on") ||
                lowerBody.contains("payable by") ||
                lowerBody.contains("payment due") ||
                (lowerBody.contains("due") && lowerBody.contains("card"))

        return hasStatementKeywords && hasDueKeywords
    }

    private fun isPaymentSms(body: String): Boolean {
        val lowerBody = body.lowercase()
        return lowerBody.contains("paid") ||
                lowerBody.contains("payment") ||
                lowerBody.contains("credited") ||
                lowerBody.contains("received")
    }

    private fun _isValidSenderForBank(address: String, bankName: String): Boolean {
        val upperAddress = address.uppercase()
        val upperBankName = bankName.uppercase()

        if (upperAddress.contains(upperBankName)) {
            return true
        }

        val abbreviations = senderMappings[upperBankName]
        if (abbreviations != null) {
            for (abbrev in abbreviations) {
                if (upperAddress.contains(abbrev)) {
                    return true
                }
            }
        }

        return false
    }

    private fun _isSmsFromSingleBank(body: String, identifiedBank: String): Boolean {
        val upperBody = body.uppercase()
        val upperIdentifiedBank = identifiedBank.uppercase()

        for (bank in bankKeywords) {
            val upperBank = bank.uppercase()
            if (upperBank != upperIdentifiedBank && upperBody.contains(upperBank)) {
                return false
            }
        }
        return true
    }

    private suspend fun parseStatementSms(address: String, body: String, smsDate: Long): StatementEntity? {
        val bankName = extractBankName(address, body) ?: return null
        
        // Use stricter validation if not generic address
        if (address.length > 6 && !_isValidSenderForBank(address, bankName)) {
             return null
        }
        
        // Single bank check
        if (!_isSmsFromSingleBank(body, bankName)) {
            return null
        }

        val existingBank = repository.getBank(bankName)
        if (existingBank == null) {
            repository.insertBank(BankEntity(name = bankName))
        }

        val last4 = extractCardNumber(body)
        val effectiveLast4 = last4 ?: "0000"
        val cardKey = "${bankName}_$effectiveLast4"
        
        var card = repository.getCard(cardKey)
        if (card == null) {
            card = CreditCardEntity(
                uniqueKey = cardKey,
                bankName = bankName,
                last4Digits = effectiveLast4
            )
            repository.insertCard(card)
        }

        val amounts = extractAmounts(body)
        val lowerBody = body.lowercase()
        if (amounts.isEmpty() && !lowerBody.contains("total amount due") && !lowerBody.contains("total due")) {
            return null
        }

        var totalDue: Double? = null
        var minDue: Double? = null

        if (amounts.isNotEmpty()) {
            if (amounts.size >= 2) {
                amounts.sortDescending()
                totalDue = amounts[0]
                minDue = amounts[1]
            } else if (amounts.size == 1) {
                totalDue = amounts[0]
                minDue = if (totalDue > 0) totalDue * 0.05 else 0.0
            }
        } else {
             if (body.contains(Regex("total\\s+(?:amount\\s+)?due[:\\s]*[iI][nN][rR]\\s*0+\\.0+|total\\s+(?:amount\\s+)?due[:\\s]*[rR][sS]\\.?\\s*0+\\.0+", RegexOption.IGNORE_CASE))) {
                 totalDue = 0.0
                 minDue = 0.0
             }
        }

        if (totalDue == null) return null

        val dueDate = extractDueDate(body, smsDate) ?: return null
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = dueDate
        val year = calendar.get(Calendar.YEAR)
        if (year < 2020 || year > 2030) return null

        val statementKey = "${cardKey}_$dueDate"
        val existingStatement = repository.getStatement(statementKey)

        if (existingStatement == null) {
            val statement = StatementEntity(
                uniqueKey = statementKey,
                cardUniqueKey = cardKey,
                dueDate = dueDate,
                totalAmountDue = totalDue,
                minimumAmountDue = minDue,
                smsBody = body
            )
            repository.insertStatement(statement)
            
            if (totalDue == 0.0) {
                repository.updateStatement(statement.copy(isPaid = true, paidAmount = totalDue))
            }

            // Check for placeholder statements to merge
            val allStatements = repository.getStatementsForCard(cardKey)
            for (s in allStatements) {
                if (s.uniqueKey != statementKey && (s.smsBody?.contains("Placeholder statement") == true)) {
                    val payments = repository.getPaymentsForStatement(s.uniqueKey)
                    var shouldMerge = false

                    if (payments.isEmpty()) {
                         if (abs(s.dueDate - statement.dueDate) < 15 * 24 * 60 * 60 * 1000L) {
                            shouldMerge = true
                        }
                    } else {
                        // Check if payments fit in range (DueDate - 50 days to DueDate + 20 days)
                        for (p in payments) {
                            if (p.paymentDate > (statement.dueDate - 50L * 24 * 60 * 60 * 1000) &&
                                p.paymentDate < (statement.dueDate + 20L * 24 * 60 * 60 * 1000)) {
                                shouldMerge = true
                                break
                            }
                        }
                    }

                    if (shouldMerge) {
                        for (p in payments) {
                            repository.insertPayment(p.copy(statementKey = statementKey, id = 0)) 
                        }
                        
                        val currentPaid = statement.paidAmount
                        val addedPaid = payments.sumOf { it.amount }
                        val newPaid = currentPaid + addedPaid
                        repository.updateStatement(statement.copy(
                            paidAmount = newPaid,
                            isPaid = newPaid >= statement.totalAmountDue
                        ))

                        val relatedSms = repository.getSmsForStatement(s.uniqueKey)
                        for (sms in relatedSms) {
                            repository.insertSms(sms.copy(statementKey = statementKey))
                        }

                        repository.deleteStatement(s)
                    }
                }
            }

            val sms = SmsEntity(
                uniqueKey = "${address}_$smsDate",
                address = address,
                body = body,
                date = smsDate,
                statementKey = statementKey
            )
            repository.insertSms(sms)
            
            return statement
        } else {
             val sms = SmsEntity(
                uniqueKey = "${address}_$smsDate",
                address = address,
                body = body,
                date = smsDate,
                statementKey = statementKey
            )
            repository.insertSms(sms)
            return existingStatement
        }
    }

    private suspend fun parsePaymentSms(address: String, body: String, smsDate: Long): SmsParseResult? {
        val bankName = extractBankName(address, body) ?: return null
        
        // Enforce strict sender ID validation for repayments
        if (!_isValidSenderForBank(address, bankName)) {
            return null
        }
        
        val last4 = extractCardNumber(body)
        val effectiveLast4 = last4 ?: "0000"

        var card: CreditCardEntity? = null
        val cardKey = if (last4 != null) "${bankName}_$effectiveLast4" else null

        if (cardKey != null) {
            card = repository.getCard(cardKey)
            if (card == null) {
                card = CreditCardEntity(
                    uniqueKey = cardKey,
                    bankName = bankName,
                    last4Digits = effectiveLast4
                )
                repository.insertCard(card)
            }
        } else {
            val bankCards = repository.getCardsByBank(bankName)
            if (bankCards.size == 1) {
                card = bankCards.first()
            } else {
                // UNLINKED logic
                val amounts = extractAmounts(body)
                if (amounts.isEmpty()) return null
                val paymentAmount = amounts[0]

                val payment = PaymentEntity(
                    statementKey = "UNLINKED",
                    amount = paymentAmount,
                    paymentDate = smsDate,
                    smsBody = body
                )
                repository.insertPayment(payment)
                
                val sms = SmsEntity(
                    uniqueKey = "${address}_$smsDate",
                    address = address,
                    body = body,
                    date = smsDate,
                    statementKey = "UNLINKED"
                )
                repository.insertSms(sms)
                
                return SmsParseResult(payment = payment, isPayment = true)
            }
        }

        val amounts = extractAmounts(body)
        if (amounts.isEmpty()) return null
        val paymentAmount = amounts[0]

        val statements = repository.getStatementsForCard(card!!.uniqueKey)
        
        if (statements.isEmpty()) {
            // Create Placeholder Statement
            val dueDate = smsDate + 30L * 24 * 60 * 60 * 1000 // 30 days from now
            val placeholderKey = "${card.uniqueKey}_${dueDate}_PLACEHOLDER" // Unique key for placeholder
            
            val placeholderStatement = StatementEntity(
                uniqueKey = placeholderKey,
                cardUniqueKey = card.uniqueKey,
                dueDate = dueDate,
                totalAmountDue = paymentAmount,
                minimumAmountDue = paymentAmount * 0.05,
                smsBody = "Placeholder statement created for payment SMS",
                paidAmount = paymentAmount,
                isPaid = true
            )
            repository.insertStatement(placeholderStatement)

            val payment = PaymentEntity(
                statementKey = placeholderKey,
                amount = paymentAmount,
                paymentDate = smsDate,
                smsBody = body
            )
            repository.insertPayment(payment)

            val sms = SmsEntity(
                uniqueKey = "${address}_$smsDate",
                address = address,
                body = body,
                date = smsDate,
                statementKey = placeholderKey
            )
            repository.insertSms(sms)

            return SmsParseResult(statement = placeholderStatement, payment = payment, isStatement = true, isPayment = true)
        }

        // Find relevant statement (-25 to +20 days)
        // User Requirement: Payment must be strictly in future of statement date.
        // Approx Statement Date = DueDate - 20 days. Using -25 as safe buffer.
        var targetStatement: StatementEntity? = null
        for (statement in statements) {
            if (smsDate > (statement.dueDate - 25L * 24 * 60 * 60 * 1000) &&
                smsDate < (statement.dueDate + 20L * 24 * 60 * 60 * 1000)) {
                targetStatement = statement
                break
            }
        }

        // Removed unsafe fallback that linked orphan payments to unrelated unpaid statements.
        // If no statement matches the date range, it stays UNLINKED.

        if (targetStatement == null) {
            val payment = PaymentEntity(
                statementKey = "UNLINKED",
                amount = paymentAmount,
                paymentDate = smsDate,
                smsBody = body
            )
            repository.insertPayment(payment)

            val sms = SmsEntity(
                uniqueKey = "${address}_$smsDate",
                address = address,
                body = body,
                date = smsDate,
                statementKey = "UNLINKED"
            )
            repository.insertSms(sms)

            return SmsParseResult(payment = payment, isPayment = true)
        }

        val payment = PaymentEntity(
            statementKey = targetStatement.uniqueKey,
            amount = paymentAmount,
            paymentDate = smsDate,
            smsBody = body
        )
        repository.insertPayment(payment)
        
        // Update statement
        val newPaidAmount = targetStatement.paidAmount + paymentAmount
        val isFullyPaid = newPaidAmount >= targetStatement.totalAmountDue
        repository.updateStatement(targetStatement.copy(
            paidAmount = newPaidAmount,
            isPaid = isFullyPaid
        ))

        val sms = SmsEntity(
            uniqueKey = "${address}_$smsDate",
            address = address,
            body = body,
            date = smsDate,
            statementKey = targetStatement.uniqueKey
        )
        repository.insertSms(sms)

        return SmsParseResult(payment = payment, isPayment = true)
    }

    private fun extractBankName(address: String, body: String): String? {
        val upperBody = body.uppercase()
        val upperAddress = address.uppercase()

        for (bank in bankKeywords) {
            if (upperBody.contains(bank) || upperAddress.contains(bank)) {
                return bank
            }
        }
        if (address.length <= 6) {
            return address.uppercase()
        }
        return null
    }

    private fun extractCardNumber(body: String): String? {
        val matcher = cardNumberPattern.matcher(body)
        if (matcher.find()) {
            if (matcher.group(9) != null) {
                return "XX${matcher.group(9)}"
            }
            
            for (i in 1..matcher.groupCount()) {
                val group = matcher.group(i)
                if (group != null) return group
            }
        }
        return null
    }

    private fun extractAmounts(body: String): MutableList<Double> {
        val amounts = mutableListOf<Double>()
        val matcher = amountPattern.matcher(body)
        while (matcher.find()) {
            val amountStr = matcher.group(1)?.replace(",", "")
            if (amountStr != null) {
                val amount = amountStr.toDoubleOrNull()
                if (amount != null && amount <= 500000) {
                     val contextStart = (matcher.start() - 50).coerceAtLeast(0)
                     val contextEnd = (matcher.end() + 50).coerceAtMost(body.length)
                     val context = body.substring(contextStart, contextEnd).lowercase()
                     
                     if (!context.contains("available credit limit") &&
                         !context.contains("credit limit is") &&
                         !(context.contains("outstanding balance") && context.contains("limit"))) {
                         amounts.add(amount)
                     }
                }
            }
        }
        return amounts
    }

    private fun extractDueDate(body: String, smsDate: Long): Long? {
         if (body.uppercase().contains("PAYMENT DUE DATE: NA") ||
            body.uppercase().contains("DUE DATE: NA")) {
            return null
        }

        // Priority 1: Keyword Patterns
        for (pattern in keywordDatePatterns) {
            val matcher = pattern.matcher(body)
            if (matcher.find()) {
                 try {
                    val day = matcher.group(1)!!.toInt()
                    val month = matcher.group(2)!!.toInt() - 1
                    val yearStr = matcher.group(3)!!
                    val year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
                    
                    val calendar = Calendar.getInstance()
                    calendar.set(year, month, day)
                    return calendar.timeInMillis
                 } catch (e: Exception) {
                     continue
                 }
            }
        }

        // Priority 2: General Patterns
        val matcher = datePattern.matcher(body)
        if (matcher.find()) {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = smsDate
            val currentYear = calendar.get(Calendar.YEAR)

            var day = 0
            var month = 0
            var year = currentYear

            // Group 1-3: DD/MM/YYYY or DD-MM-YYYY
            if (matcher.group(1) != null) {
                day = matcher.group(1)!!.toInt()
                month = matcher.group(2)!!.toInt() - 1
                val yearStr = matcher.group(3)!!
                year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            }
            // Group 4-6: DD-MMM-YYYY
            else if (matcher.group(4) != null) {
                day = matcher.group(4)!!.toInt()
                month = parseMonth(matcher.group(5)!!)
                val yearStr = matcher.group(6)!!
                year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            }
            // Group 7-9: due date: DD/MM/YYYY
            else if (matcher.group(7) != null) {
                day = matcher.group(7)!!.toInt()
                month = matcher.group(8)!!.toInt() - 1
                val yearStr = matcher.group(9)!!
                year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            }
            // Group 10-12: due on: DD/MM/YYYY
            else if (matcher.group(10) != null) {
                day = matcher.group(10)!!.toInt()
                month = matcher.group(11)!!.toInt() - 1
                val yearStr = matcher.group(12)!!
                year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            }
            // Group 13-15: payable by: DD/MM/YYYY
            else if (matcher.group(13) != null) {
                day = matcher.group(13)!!.toInt()
                month = matcher.group(14)!!.toInt() - 1
                val yearStr = matcher.group(15)!!
                year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            }
            // Group 16-18: payment due on: DD/MM/YYYY
            else if (matcher.group(16) != null) {
                day = matcher.group(16)!!.toInt()
                month = matcher.group(17)!!.toInt() - 1
                val yearStr = matcher.group(18)!!
                year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            }
            // Group 19-21: DDth MMM YYYY
            else if (matcher.group(19) != null) {
                day = matcher.group(19)!!.toInt()
                month = parseMonth(matcher.group(20)!!)
                val yearStr = matcher.group(21)!!
                year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            }

            calendar.set(year, month, day)
            return calendar.timeInMillis
        }
        
        // Default relative date (20 days) if nothing found (Optional, based on Flutter's fallback)?
        // Flutter: return smsDate.add(const Duration(days: 20));
        // Native should match strictly?
        // Check Flutter line 929: catch (e) { return smsDate.add(const Duration(days: 20)); }
        // The Flutter lookup (932) returns null if no match found. 
        // Wait, line 832 in Flutter: if (match == null) return smsDate.add(const Duration(days: 20));
        // So Flutter forces a date if regex fails!
        // Native currently returns null.
        // If I want to exactly match Flutter, I should return a default date.
        // But Native `parseStatementSms` checks `if (dueDate == null) return null`.
        // If I return a default date, I might accept garbage SMS as statements.
        // Flutter's logic seems aggressive.
        // I will stick to returning null to avoid false positives unless user explicitly asked for this aggressive behavior.
        // Actually the user said "match the flutter app logic".
        // Fine, I will add the fallback but maybe with caution?
        // Let's implement the Priority 1 & 2 first. 
        // If Logic: If I return a date, a statement is created!
        // Flutter's `_parseStatementSms` line 327: `final dueDate = extractDueDate(body, smsDate);`
        // If `extractDueDate` always returns a date (fallback +20 days), then ANY SMS that passes `isStatementSms` filter WILL create a statement.
        // `isStatementSms` is distinct.
        // So it is safe to return a default date IF the message has already passed `isStatementSms`.
        // I'll add the fallback.
        
        val cal = Calendar.getInstance()
        cal.timeInMillis = smsDate
        cal.add(Calendar.DAY_OF_YEAR, 20)
        return cal.timeInMillis
    }

    private fun parseMonth(monthStr: String): Int {
        return when (monthStr.uppercase()) {
            "JAN" -> 0
            "FEB" -> 1
            "MAR" -> 2
            "APR" -> 3
            "MAY" -> 4
            "JUN" -> 5
            "JUL" -> 6
            "AUG" -> 7
            "SEP" -> 8
            "OCT" -> 9
            "NOV" -> 10
            "DEC" -> 11
            else -> 0
        }
    }
}
