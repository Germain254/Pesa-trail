package com.example.pesatrail

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal data class MpesaDetails(
    val amount: Double,
    val recipient: String?,
    val date: Long?,
    val transactionFee: Double?,
    val accountBalance: Double?
)

private val mpesaAmountPattern = Regex("""(?i)\bksh\.?\s*([\d,]+(?:\.\d{1,2})?)""")
private val transactionVerbPattern =
    Regex("""(?is)^\s*(?:(?:has been|was)\s+)?(?:sent|paid|withdrawn|transferred|deducted)\b""")
private val mpesaRecipientPattern = Regex(
    """(?i)\b(?:sent to|paid to|transferred to|bought goods from)\s+(.+?)(?=\s+on\s+\d{1,2}[/-]\d{1,2}[/-]\d{2,4}|\s+transaction\s+(?:cost|fee)\b|\r?\n|$)"""
)
private val mpesaDatePattern = Regex(
    """(?i)\b(\d{1,2}[/-]\d{1,2}[/-]\d{2,4})(?:\s+(?:at\s+)?(\d{1,2}:\d{2}(?::\d{2})?\s*(?:AM|PM)?))?"""
)
private val mpesaFeePattern = Regex(
    """(?i)transaction\s+(?:cost|fee)\s*(?:,|:|is)?\s*ksh\.?\s*([\d,]+(?:\.\d{1,2})?)"""
)
private val mpesaBalancePattern = Regex(
    """(?i)(?:your\s+)?(?:new\s+)?m-?pesa\s+balance\s+(?:is\s*)?[:,]?\s*ksh\.?\s*([\d,]+(?:\.\d{1,2})?)"""
)

internal fun parseMpesaMessage(message: String): MpesaDetails? {
    val amountMatch = mpesaAmountPattern.findAll(message).firstOrNull { match ->
        transactionVerbPattern.containsMatchIn(message.substring(match.range.last + 1))
    } ?: return null
    val amount = amountMatch.groupValues[1].replace(",", "").toDoubleOrNull()
        ?.takeIf { it > 0.0 && it.isFinite() } ?: return null

    val recipient = mpesaRecipientPattern.find(message)
        ?.groupValues
        ?.getOrNull(1)
        ?.trim()
        ?.trimEnd('.', ',', ';')
        ?.takeIf(String::isNotBlank)

    val dateMatch = mpesaDatePattern.find(message)
    val date = dateMatch?.let { parseMpesaDate(it.groupValues[1], it.groupValues.getOrNull(2).orEmpty()) }

    val fee = mpesaFeePattern.find(message)
        ?.groupValues
        ?.getOrNull(1)
        ?.replace(",", "")
        ?.toDoubleOrNull()
        ?.takeIf { it >= 0.0 && it.isFinite() }

    val accountBalance = mpesaBalancePattern.find(message)
        ?.groupValues
        ?.getOrNull(1)
        ?.replace(",", "")
        ?.toDoubleOrNull()
        ?.takeIf { it >= 0.0 && it.isFinite() }

    return MpesaDetails(amount, recipient, date, fee, accountBalance)
}

private fun parseMpesaDate(date: String, time: String): Long? {
    val yearLength = date.substringAfterLast('/', date.substringAfterLast('-')).length
    val datePatterns = if (yearLength == 2) {
        listOf("d/M/yy", "d/M/yyyy", "d-M-yy", "d-M-yyyy")
    } else {
        listOf("d/M/yyyy", "d/M/yy", "d-M-yyyy", "d-M-yy")
    }
    val timePatterns = listOf("h:mm:ss a", "h:mm a", "HH:mm:ss", "HH:mm")
    val patterns = if (time.isBlank()) {
        datePatterns
    } else {
        datePatterns.flatMap { datePattern ->
            timePatterns.map { timePattern -> "$datePattern $timePattern" }
        }
    }
    val input = if (time.isBlank()) date else "$date $time".replace(Regex("""(?i)\s*(AM|PM)$"""), " $1")

    for (pattern in patterns) {
        val formatter = SimpleDateFormat(pattern, Locale.ENGLISH).apply { isLenient = false }
        val position = ParsePosition(0)
        val parsed = formatter.parse(input, position)
        if (parsed != null && position.index == input.length) {
            if (time.isBlank()) {
                return Calendar.getInstance().apply {
                    this.time = parsed
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            }
            return parsed.time
        }
    }
    return null
}
