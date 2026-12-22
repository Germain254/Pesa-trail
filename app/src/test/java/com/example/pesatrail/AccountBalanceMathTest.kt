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

    @Test
    fun transfersMoneyBetweenAccountsWithoutChangingCombinedBalance() {
        val result = accountBalancesAfterTransfer(mapOf("Cash" to 100.0, "Wallet" to 20.0), "Cash", "Wallet", 35.0)

        assertEquals(65.0, result?.get("Cash") ?: 0.0, 0.001)
        assertEquals(55.0, result?.get("Wallet") ?: 0.0, 0.001)
        assertEquals(120.0, result?.values?.sum() ?: 0.0, 0.001)
    }

    @Test
    fun rejectsTransfersThatAreInvalidOrExceedAvailableBalance() {
        val balances = mapOf("Cash" to 10.0, "Wallet" to 20.0)

        assertEquals(null, accountBalancesAfterTransfer(balances, "Cash", "Wallet", 11.0))
        assertEquals(null, accountBalancesAfterTransfer(balances, "Cash", "Cash", 1.0))
        assertEquals(null, accountBalancesAfterTransfer(balances, "Cash", "Wallet", 0.0))
    }
}
