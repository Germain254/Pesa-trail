package com.example.pesatrail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoanTest {
    @Test
    fun lendingDebitsTheChosenAccountOnlyWhenFundsAreAvailable() {
        val balances = mapOf("Cash" to 500.0, "Wallet" to 100.0)
        val result = accountBalancesAfterLending(balances, "Cash", 125.0)

        assertEquals(375.0, result?.get("Cash") ?: 0.0, 0.001)
        assertEquals(100.0, result?.get("Wallet") ?: 0.0, 0.001)
        assertNull(accountBalancesAfterLending(balances, "Cash", 501.0))
    }

    @Test
    fun partialRepaymentsReduceOutstandingAndCannotExceedIt() {
        val loan = Loan("loan", "Alex", 300.0, "Cash", 1L, 2L)
        val partlyRepaid = loanAfterRepayment(loan, 100.0, "Wallet", 3L)!!
        val fullyRepaid = loanAfterRepayment(partlyRepaid, 200.0, "Cash", 4L)!!

        assertEquals(200.0, loanOutstanding(partlyRepaid), 0.001)
        assertEquals(0.0, loanOutstanding(fullyRepaid), 0.001)
        assertNull(loanAfterRepayment(partlyRepaid, 201.0, "Cash", 4L))
    }
}
