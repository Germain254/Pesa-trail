package com.example.pesatrail

internal fun balanceAfterExpense(currentBalance: Double?, amount: Double, fee: Double): Double =
    (currentBalance ?: 0.0) - amount - fee

internal fun balanceFromMpesaReport(reportedBalance: Double, laterExpenseTotals: Iterable<Double>): Double =
    reportedBalance - laterExpenseTotals.sum()
