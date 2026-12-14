package com.apprerum.creditcardtracker.domain.sms

import com.apprerum.creditcardtracker.data.local.entity.BankEntity
import com.apprerum.creditcardtracker.data.local.entity.CreditCardEntity
import com.apprerum.creditcardtracker.data.local.entity.PaymentEntity
import com.apprerum.creditcardtracker.data.local.entity.SmsEntity
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import com.apprerum.creditcardtracker.data.repository.AppRepository
import java.util.Calendar
import java.util.regex.Pattern
import javax.inject.Inject
import kotlin.math.abs

class SmsParser @Inject constructor(
    private val repository: AppRepository
) {
    private val paidTolerance = 1.0

    companion object {
        val bankKeywords = listOf(
            "HDFC", "ICICI", "SBI", "AXIS", "KOTAK", "CITI", "STANDARD CHARTERED",
            "HSBC", "YES BANK", "INDUSIND", "RBL", "BOB", "PNB", "CANARA",
            "IDBI", "UNION BANK", "BANK OF BARODA", "IDFC", "AU BANK", "AMEX",
            "FEDERAL BANK", "SLICE", "BANDHAN", "IDFC FIRST", "JANA SMALL FINANCE",
            "CSB", "JUPITER", "ROARBANK", "UNITY SFB", "UNITY"
        )

        private val senderMappings = mapOf(
            "INDUSIND" to listOf("INDBNK", "INDUSB", "INDUS", "INDUSIND", "IND"),
            "AXIS" to listOf("AXSBNK", "AXIS", "AXISBK"),
            "HDFC" to listOf("HDFCBK", "HDFC"),
            "ICICI" to listOf("ICICIB", "ICICIT", "ICICI"),
            "SBI" to listOf("SBICARD", "MYSBIC", "SBI", "SBICRD"),
            "KOTAK" to listOf("KOTAK", "KOTAKB"),
            "FEDERAL BANK" to listOf("FEDBK", "FEDBNK", "FEDERAL", "FED"),
            "RBL" to listOf("RBLBNK", "RBLCRD", "RBL"),
            "YES BANK" to listOf("YESBNK", "YES"),
            "AMEX" to listOf("AMEX", "MYAMEX", "AECARD"),
            "PNB" to listOf("PNB", "PNBCCD", "PNBSMS"),
            "BOB" to listOf("BOB", "BOBCRD", "BOBSMS", "BARODA"),
            "BANK OF BARODA" to listOf("BOB", "BOBCRD", "BOBSMS", "BARODA"),
            "CITI" to listOf("CITI", "CITIBK"),
            "IDFC" to listOf("IDFC", "IDFCBK", "IDFCFB"),
            "IDFC FIRST" to listOf("IDFC", "IDFCBK", "IDFCFB"),
            "SLICE" to listOf("SLICE", "SLICEIT", "SLICEC", "SLCEIT"),
            "AU BANK" to listOf("AUBANK", "AU"),
            "IDBI" to listOf("IDBI", "IDBIBK"),
            "UNION BANK" to listOf("UNION", "UBI"),
            "CANARA" to listOf("CANARA", "CANBNK"),
            "CSB" to listOf("JTEDGE", "CSB"),
            "JUPITER" to listOf("JTEDGE"),
            "ROARBANK" to listOf("UNTYCC"),
            "UNITY SFB" to listOf("UNTYCC"),
            "UNITY" to listOf("UNTYCC")
        )

        val cardNumberPattern = Pattern.compile(
            "(\\d{4})[\\s\\*]*$|[xX\\*]{2,12}(\\d{4})|ending\\s+(?:with\\s+)?(\\d{4})|card\\s+(?:ending\\s+)?(?:with\\s+)?(\\d{4})|card\\s+(?:\\*\\*|\\*\\*\\*\\*|\\*\\*\\*)\\s*(\\d{4})|card\\s+(\\d{4})|for\\s+(\\d{4})\\s|card\\s+no\\.?\\s*(\\d{4})|[xX\\*]+(\\d{2})(?!\\d)",
            Pattern.CASE_INSENSITIVE
        )

        val amountPattern = Pattern.compile(
            "(?:Rs\\.?\\s*|INR\\s*|₹\\s*|rs\\.?\\s*)(?:Dr\\.\\s*)?(\\d+(?:,\\d+)*(?:\\.\\d{1,2})?)",
            Pattern.CASE_INSENSITIVE
        )

        private val marketingOrReminderPhrases = listOf(
            "autopay reminder", "bill due reminder", "payment due reminder", "will be deducted",
            "deducted from", "ask eva", "resu.iofz", "bajaj pay", "m.bflcomm.in",
            "pre-approved", "eligible for", "apply now", "spend alert", "transaction alert",
            "card approved", "card dispatched", "reversal of", "cashback of",
            "we could not process your payment", "ignore if paid"
        )

        private val paymentIntentPatterns = listOf(
            Pattern.compile("\\bpayment\\s+of\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bonline\\s+payment\\s+of\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\brepayment\\s+of\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bpayment\\b.*\\breceived\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bpayment\\b.*\\bcredited\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\breceived\\s+as\\s+payment\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bcredited\\s+towards\\s+your\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bcredited\\s+to\\s+your\\s+card\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\breceived\\s+towards\\s+your\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bpayment\\b.*\\bsuccessful\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bpayment\\b.*\\bprocessed\\b", Pattern.CASE_INSENSITIVE)
        )

        private val statementIntentPatterns = listOf(
            Pattern.compile("\\be-statement\\b|\\bestatement\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bmini\\s+statement\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bstmt\\s+alert\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bstatement\\b.*\\b(has\\s+been\\s+generated|is\\s+sent|has\\s+been\\s+sent|has\\s+been\\s+mailed|has\\s+been\\s+emailed)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bbill\\b.*\\bhas\\s+been\\s+generated\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bstatement\\s+for\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bbill\\s+for\\b.*\\bcredit\\s+card\\b", Pattern.CASE_INSENSITIVE)
        )

        private val dueDateKeywordPatterns = listOf(
            Pattern.compile("payable\\s+by[:\\s]*", Pattern.CASE_INSENSITIVE),
            Pattern.compile("due\\s+on[:\\s]*", Pattern.CASE_INSENSITIVE),
            Pattern.compile("due\\s+date[:\\s]*", Pattern.CASE_INSENSITIVE),
            Pattern.compile("payment\\s+due\\s+on[:\\s]*", Pattern.CASE_INSENSITIVE),
            Pattern.compile("pay\\s+by[:\\s]*", Pattern.CASE_INSENSITIVE),
            Pattern.compile("due\\s+by[:\\s]*", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bby\\s+\\d{1,2}(?:st|nd|rd|th)?\\s+[A-Z]{3}", Pattern.CASE_INSENSITIVE)
        )

        val keywordDatePatterns = listOf(
            Pattern.compile("payable\\s+by[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("due\\s+on[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("due\\s+date[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("payment\\s+due\\s+on[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("pay\\s+by[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("due\\s+by[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("payable\\s+by[:\\s]*(\\d{1,2})(?:st|nd|rd|th)?\\s+([A-Z]{3})[\\x27\\s-]*(\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("due\\s+by[:\\s]*(\\d{1,2})(?:st|nd|rd|th)?\\s+([A-Z]{3})[\\x27\\s-]*(\\d{2,4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("pay\\s+by[:\\s]*(\\d{1,2})(?:st|nd|rd|th)?\\s+([A-Z]{3})[\\x27\\s-]*(\\d{2,4})", Pattern.CASE_INSENSITIVE)
        )

        val datePattern = Pattern.compile(
            "(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|(\\d{1,2})-([A-Z]{3})-(\\d{2,4})|due\\s+date[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|due\\s+on[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|payable\\s+by[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|payment\\s+due\\s+on[:\\s]*(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})|(\\d{1,2})(?:st|nd|rd|th)?\\s+([A-Z]{3})[\\x27\\s-]*(\\d{2,4})",
            Pattern.CASE_INSENSITIVE
        )
    }

    suspend fun parseSms(address: String, body: String, smsDate: Long): SmsParseResult? {
        val lowerBody = body.lowercase()
        if (!isCreditCardSms(body)) return null
        if (marketingOrReminderPhrases.any(lowerBody::contains)) return null

        if (isStatementSms(body)) {
            parseStatementSms(address, body, smsDate)?.let {
                return SmsParseResult(statement = it, isStatement = true)
            }
        }

        if (isPaymentSms(body)) {
            parsePaymentSms(address, body, smsDate)?.let { return it }
        }

        return null
    }

    suspend fun reconcileUnlinkedPayments(): Int {
        var linkedCount = 0
        val unlinkedPayments = repository.getUnlinkedPaymentsNow()

        for (payment in unlinkedPayments) {
            val paymentBody = payment.smsBody ?: continue
            val paymentAmount = extractPaymentAmount(paymentBody) ?: payment.amount
            val targetStatement = findMatchingStatementForPayment(
                address = "",
                body = paymentBody,
                paymentDate = payment.paymentDate,
                paymentAmount = paymentAmount
            )
            if (targetStatement == null || targetStatement.uniqueKey == "UNLINKED") continue

            repository.updatePayment(payment.copy(statementKey = targetStatement.uniqueKey))
            val payments = repository.getPaymentsForStatement(targetStatement.uniqueKey)
            val newPaidAmount = payments.sumOf { it.amount } + payment.amount
            repository.updateStatement(
                targetStatement.copy(
                    paidAmount = newPaidAmount,
                    isPaid = isStatementPaid(targetStatement.totalAmountDue, newPaidAmount)
                )
            )
            linkedCount++
        }

        return linkedCount
    }

    private fun isCreditCardSms(body: String): Boolean {
        val lowerBody = body.lowercase()
        val upperBody = body.uppercase()
        val hasCardContext = lowerBody.contains("credit card") ||
            lowerBody.contains("cardmember") ||
            lowerBody.contains("cardholder") ||
            lowerBody.contains("rupay credit card") ||
            lowerBody.contains("card account") ||
            lowerBody.contains("bobcard") ||
            lowerBody.contains("amex card") ||
            lowerBody.contains("card ending") ||
            lowerBody.contains("card no") ||
            lowerBody.contains("card number") ||
            Regex("\\bcard\\b.*(?:ending|xx\\d{2,4}|x{2,}|\\*{2,}|\\d{4})", RegexOption.IGNORE_CASE).containsMatchIn(body)

        if (!hasCardContext) return false

        return bankKeywords.any { upperBody.contains(it) } ||
            paymentIntentPatterns.any { it.matcher(body).find() } ||
            statementIntentPatterns.any { it.matcher(body).find() } ||
            hasDueDateKeywords(body) ||
            lowerBody.contains("total due") ||
            lowerBody.contains("minimum due") ||
            lowerBody.contains("amount due") ||
            lowerBody.contains("repayment")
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
            lowerBody.contains("available credit limit")
        ) return false

        val hasStatementIntent = statementIntentPatterns.any { it.matcher(body).find() }
        val hasBillGeneratedAmount = lowerBody.contains("bill") && lowerBody.contains("generated") &&
            findAmountNearKeyword(body, listOf("bill for", "bill amount", "bill of")) != null
        val hasTotalDue = extractStatementTotalAmount(body) != null
        val hasMinDue = extractStatementMinimumAmount(body) != null
        val hasDueDate = hasDueDateKeywords(body)

        return (hasStatementIntent && (hasTotalDue || hasMinDue || hasDueDate)) ||
            (hasTotalDue && hasDueDate) ||
            (hasTotalDue && hasMinDue) ||
            hasBillGeneratedAmount
    }

    private fun isPaymentSms(body: String): Boolean {
        val lowerBody = body.lowercase()
        if (statementIntentPatterns.any { it.matcher(body).find() }) return false
        if (lowerBody.contains("statement generated") ||
            lowerBody.contains("statement is sent") ||
            lowerBody.contains("statement has been sent") ||
            lowerBody.contains("statement has been mailed") ||
            lowerBody.contains("stmt alert") ||
            lowerBody.contains("e-statement") ||
            lowerBody.contains("mini statement")
        ) return false

        return paymentIntentPatterns.any { it.matcher(body).find() } && extractPaymentAmount(body) != null
    }

    private fun isValidSenderForBank(address: String, bankName: String): Boolean {
        val upperAddress = address.uppercase()
        val upperBankName = bankName.uppercase()
        if (upperAddress.contains(upperBankName)) return true
        return senderMappings[upperBankName]?.any { upperAddress.contains(it) } == true
    }

    private fun isSmsFromSingleBank(body: String, identifiedBank: String): Boolean {
        val upperBody = body.uppercase()
        val upperIdentifiedBank = identifiedBank.uppercase()
        for (bank in bankKeywords) {
            val upperBank = bank.uppercase()
            if (upperBank != upperIdentifiedBank && upperBody.contains(upperBank)) {
                if ((upperIdentifiedBank == "CSB" && upperBank == "JUPITER") ||
                    (upperIdentifiedBank == "JUPITER" && upperBank == "CSB")) continue
                return false
            }
        }
        return true
    }

    private suspend fun parseStatementSms(address: String, body: String, smsDate: Long): StatementEntity? {
        val bankName = extractBankName(address, body) ?: return null
        if (address.length > 6 && !isValidSenderForBank(address, bankName)) return null
        if (!isSmsFromSingleBank(body, bankName)) return null

        if (repository.getBank(bankName) == null) {
            repository.insertBank(BankEntity(name = bankName))
        }

        val last4 = extractCardNumber(body)
        val effectiveLast4 = last4 ?: "0000"
        val cardKey = "${bankName}_${effectiveLast4}"
        var card = repository.getCard(cardKey)
        if (card == null) {
            card = CreditCardEntity(uniqueKey = cardKey, bankName = bankName, last4Digits = effectiveLast4)
            repository.insertCard(card)
        }

        val totalDue = extractStatementTotalAmount(body) ?: return null
        val minDue = extractStatementMinimumAmount(body) ?: if (totalDue == 0.0) 0.0 else null
        val dueDate = extractDueDate(body, smsDate)
            ?: if (canFallbackDueDate(body)) Calendar.getInstance().apply {
                timeInMillis = smsDate
                add(Calendar.DAY_OF_YEAR, 20)
            }.timeInMillis else null
            ?: return null

        val year = Calendar.getInstance().apply { timeInMillis = dueDate }.get(Calendar.YEAR)
        if (year < 2020 || year > 2035) return null

        val statementKey = "${cardKey}_${dueDate}"
        val existingStatement = repository.getStatement(statementKey)
        if (existingStatement != null) {
            repository.insertSms(SmsEntity("${address}_${smsDate}", address, body, smsDate, statementKey))
            return existingStatement
        }

        val statement = StatementEntity(
            uniqueKey = statementKey,
            cardUniqueKey = cardKey,
            statementDate = smsDate,
            dueDate = dueDate,
            totalAmountDue = totalDue,
            minimumAmountDue = minDue,
            smsBody = body
        )
        repository.insertStatement(statement)
        if (totalDue == 0.0) {
            repository.updateStatement(statement.copy(isPaid = true, paidAmount = totalDue))
        }

        val allStatements = repository.getStatementsForCard(cardKey)
        for (existing in allStatements) {
            if (existing.uniqueKey != statementKey && existing.smsBody?.contains("Placeholder statement") == true) {
                val payments = repository.getPaymentsForStatement(existing.uniqueKey)
                var shouldMerge = payments.isEmpty() && abs(existing.dueDate - statement.dueDate) < 15L * 24 * 60 * 60 * 1000
                if (!shouldMerge) {
                    shouldMerge = payments.any {
                        it.paymentDate > (statement.dueDate - 50L * 24 * 60 * 60 * 1000) &&
                            it.paymentDate < (statement.dueDate + 20L * 24 * 60 * 60 * 1000)
                    }
                }
                if (shouldMerge) {
                    payments.forEach { repository.insertPayment(it.copy(statementKey = statementKey, id = 0)) }
                    val newPaid = statement.paidAmount + payments.sumOf { it.amount }
                    repository.updateStatement(
                        statement.copy(
                            paidAmount = newPaid,
                            isPaid = isStatementPaid(statement.totalAmountDue, newPaid)
                        )
                    )
                    repository.getSmsForStatement(existing.uniqueKey).forEach { repository.insertSms(it.copy(statementKey = statementKey)) }
                    repository.deleteStatement(existing)
                }
            }
        }

        repository.insertSms(SmsEntity("${address}_${smsDate}", address, body, smsDate, statementKey))
        return statement
    }

    private suspend fun parsePaymentSms(address: String, body: String, smsDate: Long): SmsParseResult? {
        val senderBankName = extractBankName(address, body) ?: return null
        if (!isValidSenderForBank(address, senderBankName)) return null
        val bankName = extractTargetBankNameForPayment(address, body) ?: senderBankName

        val paymentAmount = extractPaymentAmount(body) ?: return null
        val last4 = extractCardNumber(body)
        val effectiveLast4 = last4 ?: "0000"
        val cardKey = if (last4 != null) "${bankName}_${effectiveLast4}" else null
        val targetStatement = findMatchingStatementForPayment(address, body, smsDate, paymentAmount)

        val card = if (cardKey != null) {
            repository.getCard(cardKey) ?: CreditCardEntity(
                uniqueKey = cardKey,
                bankName = bankName,
                last4Digits = effectiveLast4
            ).also { repository.insertCard(it) }
        } else {
            resolveCardForPaymentBody(body)
        }

        if (targetStatement == null && card == null) {
            val payment = PaymentEntity(
                statementKey = "UNLINKED",
                amount = paymentAmount,
                paymentDate = smsDate,
                smsBody = body
            )
            repository.insertPayment(payment)
            repository.insertSms(SmsEntity("${address}_${smsDate}", address, body, smsDate, "UNLINKED"))
            return SmsParseResult(payment = payment, isPayment = true)
        }

        val statements = card?.let { repository.getStatementsForCard(it.uniqueKey) }.orEmpty()
        if (targetStatement == null && statements.isEmpty() && card != null) {
            val dueDate = smsDate + 30L * 24 * 60 * 60 * 1000
            val placeholderKey = "${card.uniqueKey}_${dueDate}_PLACEHOLDER"
            val placeholderStatement = StatementEntity(
                uniqueKey = placeholderKey,
                cardUniqueKey = card.uniqueKey,
                statementDate = smsDate,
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
            repository.insertSms(SmsEntity("${address}_${smsDate}", address, body, smsDate, placeholderKey))
            return SmsParseResult(statement = placeholderStatement, payment = payment, isPayment = true)
        }

        if (targetStatement == null) {
            val payment = PaymentEntity(
                statementKey = "UNLINKED",
                amount = paymentAmount,
                paymentDate = smsDate,
                smsBody = body
            )
            repository.insertPayment(payment)
            repository.insertSms(SmsEntity("${address}_${smsDate}", address, body, smsDate, "UNLINKED"))
            return SmsParseResult(payment = payment, isPayment = true)
        }

        val payment = PaymentEntity(
            statementKey = targetStatement.uniqueKey,
            amount = paymentAmount,
            paymentDate = smsDate,
            smsBody = body
        )
        repository.insertPayment(payment)
        val newPaidAmount = targetStatement.paidAmount + paymentAmount
        repository.updateStatement(
            targetStatement.copy(
                paidAmount = newPaidAmount,
                isPaid = isStatementPaid(targetStatement.totalAmountDue, newPaidAmount)
            )
        )
        repository.insertSms(SmsEntity("${address}_${smsDate}", address, body, smsDate, targetStatement.uniqueKey))
        return SmsParseResult(payment = payment, isPayment = true)
    }

    private suspend fun resolveCardForPaymentBody(body: String): CreditCardEntity? {
        val bankName = extractTargetBankNameForPayment("", body) ?: return null
        val last4 = extractCardNumber(body)
        val effectiveLast4 = last4 ?: "0000"
        val cardKey = if (last4 != null) "${bankName}_${effectiveLast4}" else null

        return if (cardKey != null) {
            repository.getCard(cardKey)
        } else {
            repository.getCardsByBank(bankName).singleOrNull()
        }
    }

    private suspend fun findMatchingStatement(
        cardKey: String,
        paymentDate: Long,
        paymentAmount: Double
    ): StatementEntity? {
        return findBestStatementCandidate(
            repository.getStatementsForCard(cardKey),
            paymentDate,
            paymentAmount
        )
    }

    private suspend fun findMatchingStatementForPayment(
        address: String,
        body: String,
        paymentDate: Long,
        paymentAmount: Double
    ): StatementEntity? {
        val bankName = extractTargetBankNameForPayment(address, body) ?: return null
        val last4 = extractCardNumber(body)
        if (last4 != null) {
            return findMatchingStatement("${bankName}_${last4}", paymentDate, paymentAmount)
        }

        val bankCards = repository.getCardsByBank(bankName)
        if (bankCards.size == 1) {
            return findBestStatementCandidate(
                repository.getStatementsForCard(bankCards.first().uniqueKey),
                paymentDate,
                paymentAmount
            )
        }

        val candidates = bankCards.flatMap { repository.getStatementsForCard(it.uniqueKey) }
        return findBestStatementCandidate(candidates, paymentDate, paymentAmount)
    }

    private fun findBestStatementCandidate(
        statements: List<StatementEntity>,
        paymentDate: Long,
        paymentAmount: Double
    ): StatementEntity? {
        return statements
            .filter { statement ->
                statement.statementDate <= paymentDate &&
                    paymentDate > (statement.dueDate - 45L * 24 * 60 * 60 * 1000) &&
                    paymentDate < (statement.dueDate + 20L * 24 * 60 * 60 * 1000)
            }
            .sortedWith(
                compareBy<StatementEntity>(
                    { amountMismatchScore(it, paymentAmount) },
                    { abs(it.dueDate - paymentDate) }
                )
            )
            .firstOrNull()
    }

    private fun amountMismatchScore(statement: StatementEntity, paymentAmount: Double): Double {
        val outstanding = (statement.totalAmountDue - statement.paidAmount).coerceAtLeast(0.0)
        val minDue = statement.minimumAmountDue ?: statement.totalAmountDue
        return minOf(
            abs(outstanding - paymentAmount),
            abs(statement.totalAmountDue - paymentAmount),
            abs(minDue - paymentAmount)
        )
    }

    private fun isStatementPaid(totalAmountDue: Double, paidAmount: Double): Boolean {
        return (totalAmountDue - paidAmount) <= paidTolerance
    }

    private fun extractTargetBankNameForPayment(address: String, body: String): String? {
        extractBankNameNearCreditCard(body)?.let { return it }
        return extractBankName(address, body)
    }

    private fun extractBankNameNearCreditCard(body: String): String? {
        val upperBody = body.uppercase()
        val creditCardIndex = upperBody.indexOf("CREDIT CARD")
        if (creditCardIndex < 0) return null

        val windowStart = (creditCardIndex - 40).coerceAtLeast(0)
        val context = upperBody.substring(windowStart, creditCardIndex)
        return bankKeywords
            .sortedByDescending { it.length }
            .firstOrNull { context.contains(it.uppercase()) }
    }

    private fun extractBankName(address: String, body: String): String? {
        val upperBody = body.uppercase()
        val upperAddress = address.uppercase()
        for ((bank, senders) in senderMappings) {
            if (senders.any { upperAddress.contains(it) }) return bank
        }
        for (bank in bankKeywords) {
            if (upperBody.contains(bank) || upperAddress.contains(bank)) return bank
        }
        return if (address.length <= 6) address.uppercase() else null
    }

    private fun extractCardNumber(body: String): String? {
        val matcher = cardNumberPattern.matcher(body)
        if (matcher.find()) {
            if (matcher.group(9) != null) return "XX${matcher.group(9)}"
            for (i in 1..matcher.groupCount()) {
                matcher.group(i)?.let { return it }
            }
        }
        return null
    }

    private fun extractAmounts(body: String): MutableList<Double> {
        val amounts = mutableListOf<Double>()
        val matcher = amountPattern.matcher(body)
        while (matcher.find()) {
            val amount = matcher.group(1)?.replace(",", "")?.toDoubleOrNull()
            if (amount != null && amount <= 500000) {
                val contextStart = (matcher.start() - 50).coerceAtLeast(0)
                val contextEnd = (matcher.end() + 50).coerceAtMost(body.length)
                val context = body.substring(contextStart, contextEnd).lowercase()
                if (!context.contains("available credit limit") &&
                    !context.contains("credit limit is") &&
                    !context.contains("avl balance") &&
                    !(context.contains("outstanding balance") && context.contains("limit"))
                ) {
                    amounts.add(amount)
                }
            }
        }
        return amounts
    }

    private fun extractStatementTotalAmount(body: String): Double? {
        if (body.contains(Regex("total\\s+due[:\\s]*rs\\.?\\s*-\\d+(?:\\.\\d+)?", RegexOption.IGNORE_CASE)) ||
            body.contains(Regex("total\\s+amount\\s+due[:\\s]*rs\\.?\\s*-\\d+(?:\\.\\d+)?", RegexOption.IGNORE_CASE))) {
            return 0.0
        }
        if (body.contains(Regex("total\\s+(?:amount\\s+)?due[:\\s]*[iI][nN][rR]\\s*0+(?:\\.0+)?|total\\s+(?:amount\\s+)?due[:\\s]*[rR][sS]\\.?\\s*0+(?:\\.0+)?", RegexOption.IGNORE_CASE))) return 0.0
        findAmountUsingRegex(
            body,
            "(?:total\\s+amount\\s+due|total\\s+amt\\s+due|total\\s+amt|total\\s+due|total\\s+payment|pay\\s+total|total\\s+of|bill\\s+for)[^\\r\\n]{0,80}?(?:Rs\\.?|INR|₹)\\s*(?:Dr\\.\\s*)?(-?\\d[\\d,]*(?:\\.\\d{1,2})?)"
        )?.let { return it }
        return findAmountNearKeyword(
            body,
            listOf("total amount due", "total amt due", "total amt", "total due", "total payment", "pay total", "total of", "bill for", "is due on your", "is due on")
        ) ?: findAmountBeforeKeyword(body, listOf("is due on your", "is due on"))
    }

    private fun extractStatementMinimumAmount(body: String): Double? {
        findAmountUsingRegex(
            body,
            "(?:minimum\\s+amount\\s+due|minimum\\s+due|min\\s+amt\\s+due|min\\s+due|min\\.due)[^\\r\\n]{0,60}?(?:Rs\\.?|INR|₹)\\s*(?:Dr\\.\\s*)?(-?\\d[\\d,]*(?:\\.\\d{1,2})?)"
        )?.let { return it }
        return findAmountNearKeyword(
            body,
            listOf("minimum amount due", "minimum due", "minimum of", "min amt due", "min due", "min.due")
        )
    }

    private fun extractPaymentAmount(body: String): Double? {
        return findAmountNearKeyword(body, listOf("payment of", "online payment of", "repayment of", "received as payment", "received towards", "payment towards", "a payment of"))
            ?: findAmountBeforeKeyword(
                body,
                listOf(
                    "credited to your card",
                    "credited towards your",
                    "was credited to your card",
                    "has been received on your",
                    "has been received towards your",
                    "has been received as payment"
                )
            )
    }

    private fun findAmountNearKeyword(body: String, keywords: List<String>, maxLookahead: Int = 90): Double? {
        val lowerBody = body.lowercase()
        for (keyword in keywords) {
            var startIndex = lowerBody.indexOf(keyword)
            while (startIndex >= 0) {
                val context = body.substring(startIndex, (startIndex + keyword.length + maxLookahead).coerceAtMost(body.length))
                extractAmounts(context).firstOrNull()?.let { return it }
                startIndex = lowerBody.indexOf(keyword, startIndex + keyword.length)
            }
        }
        return null
    }

    private fun findAmountBeforeKeyword(body: String, keywords: List<String>, maxLookbehind: Int = 40): Double? {
        val lowerBody = body.lowercase()
        for (keyword in keywords) {
            var index = lowerBody.indexOf(keyword)
            while (index >= 0) {
                val context = body.substring((index - maxLookbehind).coerceAtLeast(0), index + keyword.length)
                val amounts = extractAmounts(context)
                if (amounts.isNotEmpty()) return amounts.first()
                index = lowerBody.indexOf(keyword, index + keyword.length)
            }
        }
        return null
    }

    private fun findAmountUsingRegex(body: String, expression: String): Double? {
        val matcher = Pattern.compile(expression, Pattern.CASE_INSENSITIVE).matcher(body)
        if (!matcher.find()) return null
        return matcher.group(1)?.replace(",", "")?.toDoubleOrNull()?.let {
            if (it < 0) 0.0 else it
        }
    }

    private fun hasDueDateKeywords(body: String): Boolean = dueDateKeywordPatterns.any { it.matcher(body).find() }

    private fun canFallbackDueDate(body: String): Boolean {
        val lowerBody = body.lowercase()
        return (lowerBody.contains("bill") && lowerBody.contains("generated")) ||
            (lowerBody.contains("statement") && lowerBody.contains("generated")) ||
            (lowerBody.contains("statement") && lowerBody.contains("has been sent")) ||
            (lowerBody.contains("statement") && lowerBody.contains("has been mailed")) ||
            lowerBody.contains("statement is sent")
    }

    private fun extractDueDate(body: String, smsDate: Long): Long? {
        if (body.uppercase().contains("PAYMENT DUE DATE: NA") || body.uppercase().contains("DUE DATE: NA")) return smsDate
        if (body.contains(Regex("pay\\s+by\\s+nil", RegexOption.IGNORE_CASE))) return smsDate

        for (pattern in keywordDatePatterns) {
            val matcher = pattern.matcher(body)
            if (matcher.find()) {
                try {
                    val day = matcher.group(1)!!.toInt()
                    val monthValue = matcher.group(2)!!
                    val month = if (monthValue.all(Char::isDigit)) monthValue.toInt() - 1 else parseMonth(monthValue)
                    val yearStr = matcher.group(3)!!
                    val year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
                    return Calendar.getInstance().apply {
                        set(year, month, day, 0, 0, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                } catch (_: Exception) {
                }
            }
        }

        val matcher = datePattern.matcher(body)
        if (matcher.find()) {
            val calendar = Calendar.getInstance().apply { timeInMillis = smsDate }
            var day = 0
            var month = 0
            var year = calendar.get(Calendar.YEAR)
            if (matcher.group(1) != null) {
                day = matcher.group(1)!!.toInt(); month = matcher.group(2)!!.toInt() - 1
                val yearStr = matcher.group(3)!!; year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            } else if (matcher.group(4) != null) {
                day = matcher.group(4)!!.toInt(); month = parseMonth(matcher.group(5)!!)
                val yearStr = matcher.group(6)!!; year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            } else if (matcher.group(7) != null) {
                day = matcher.group(7)!!.toInt(); month = matcher.group(8)!!.toInt() - 1
                val yearStr = matcher.group(9)!!; year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            } else if (matcher.group(10) != null) {
                day = matcher.group(10)!!.toInt(); month = matcher.group(11)!!.toInt() - 1
                val yearStr = matcher.group(12)!!; year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            } else if (matcher.group(13) != null) {
                day = matcher.group(13)!!.toInt(); month = matcher.group(14)!!.toInt() - 1
                val yearStr = matcher.group(15)!!; year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            } else if (matcher.group(16) != null) {
                day = matcher.group(16)!!.toInt(); month = matcher.group(17)!!.toInt() - 1
                val yearStr = matcher.group(18)!!; year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            } else if (matcher.group(19) != null) {
                day = matcher.group(19)!!.toInt(); month = parseMonth(matcher.group(20)!!)
                val yearStr = matcher.group(21)!!; year = if (yearStr.length == 2) "20$yearStr".toInt() else yearStr.toInt()
            }
            calendar.set(year, month, day, 0, 0, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            return calendar.timeInMillis
        }
        return null
    }

    private fun parseMonth(monthStr: String): Int = when (monthStr.uppercase()) {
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
