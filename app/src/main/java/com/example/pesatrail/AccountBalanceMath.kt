package com.example.pesatrail

internal fun balanceAfterExpense(currentBalance: Double?, amount: Double, fee: Double): Double =
    (currentBalance ?: 0.0) - amount - fee

internal fun balanceFromMpesaReport(reportedBalance: Double, laterExpenseTotals: Iterable<Double>): Double =
    reportedBalance - laterExpenseTotals.sum()

internal fun accountBalancesAfterTransfer(
    balances: Map<String, Double>,
    source: String,
    destination: String,
    amount: Double
): Map<String, Double>? {
    val available = balances[source] ?: 0.0
    if (
        source == destination ||
        !amount.isFinite() ||
        amount <= 0.0 ||
        amount > available
    ) return null

    return balances + mapOf(
        source to (available - amount),
        destination to ((balances[destination] ?: 0.0) + amount)
    )
}
