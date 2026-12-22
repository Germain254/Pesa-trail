package com.example.pesatrail

internal data class LoanRepayment(
    val amount: Double,
    val account: String,
    val date: Long
)

internal data class Loan(
    val id: String,
    val person: String,
    val amount: Double,
    val lentFrom: String,
    val lentAt: Long,
    val dueAt: Long,
    val repayments: List<LoanRepayment> = emptyList()
)

internal fun loanOutstanding(loan: Loan): Double =
    (loan.amount - loan.repayments.sumOf { it.amount }).coerceAtLeast(0.0)

internal fun accountBalancesAfterLending(
    balances: Map<String, Double>,
    source: String,
    amount: Double
): Map<String, Double>? {
    val available = balances[source] ?: 0.0
    if (!amount.isFinite() || amount <= 0.0 || amount > available) return null
    return balances + (source to (available - amount))
}

internal fun loanAfterRepayment(
    loan: Loan,
    amount: Double,
    account: String,
    date: Long
): Loan? {
    if (account.isBlank() || !amount.isFinite() || amount <= 0.0 || amount > loanOutstanding(loan)) return null
    return loan.copy(repayments = loan.repayments + LoanRepayment(amount, account, date))
}
