package com.example.pesatrail

import org.junit.Assert.assertEquals
import org.junit.Test

class AccountBalanceMathTest {
    @Test
    fun subtractsExpenseAndTransactionFee() {
        assertEquals(1735.0, balanceAfterExpense(2000.0, 250.0, 15.0), 0.001)
    }

    @Test
    fun treatsParsedMpesaBalanceAsSnapshotThenSubtractsLaterLoggedExpenses() {
        assertEquals(846.0, balanceFromMpesaReport(950.0, listOf(100.0, 4.0)), 0.001)
    }

    @Test
    fun startsUninitializedAccountAtZeroUntilCorrected() {
        assertEquals(-20.0, balanceAfterExpense(null, 18.0, 2.0), 0.001)
    }
}
