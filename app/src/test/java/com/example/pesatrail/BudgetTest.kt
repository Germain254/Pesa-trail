package com.example.pesatrail

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetTest {
    @Test
    fun createsCalendarAlignedBudgetPeriods() {
        val timestamp = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 22, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertRange(BudgetPeriod.Daily, timestamp, 2026, Calendar.DECEMBER, 22, 2026, Calendar.DECEMBER, 23)
        assertRange(BudgetPeriod.Weekly, timestamp, 2026, Calendar.DECEMBER, 21, 2026, Calendar.DECEMBER, 28)
        assertRange(BudgetPeriod.Monthly, timestamp, 2026, Calendar.DECEMBER, 1, 2027, Calendar.JANUARY, 1)
        assertRange(BudgetPeriod.Yearly, timestamp, 2026, Calendar.JANUARY, 1, 2027, Calendar.JANUARY, 1)
    }

    @Test
    fun countsOnlyMatchingCategoryExpensesInsideCurrentPeriodIncludingFees() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 22, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val expenses = listOf(
            expense("Food", now - 60_000, 100.0, 5.0),
            expense("Food", now, 50.0, 0.0),
            expense("Transport", now, 500.0, 0.0)
        )
        val budget = Budget("food-daily", "Food", BudgetPeriod.Daily, 200.0)

        assertEquals(155.0, budgetUsage(budget, expenses, now), 0.001)
    }

    private fun assertRange(
        period: BudgetPeriod,
        timestamp: Long,
        startYear: Int,
        startMonth: Int,
        startDay: Int,
        endYear: Int,
        endMonth: Int,
        endDay: Int
    ) {
        val range = budgetPeriodRange(period, timestamp)
        val start = Calendar.getInstance().apply { timeInMillis = range.start }
        val end = Calendar.getInstance().apply { timeInMillis = range.endExclusive }

        assertEquals(startYear, start.get(Calendar.YEAR))
        assertEquals(startMonth, start.get(Calendar.MONTH))
        assertEquals(startDay, start.get(Calendar.DAY_OF_MONTH))
        assertEquals(endYear, end.get(Calendar.YEAR))
        assertEquals(endMonth, end.get(Calendar.MONTH))
        assertEquals(endDay, end.get(Calendar.DAY_OF_MONTH))
    }

    private fun expense(category: String, date: Long, amount: Double, fee: Double) = Expense(
        id = "$category-$date",
        amount = amount,
        category = category,
        method = "Cash",
        date = date,
        note = "",
        transactionFee = fee
    )
}
