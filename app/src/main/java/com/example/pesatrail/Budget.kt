package com.example.pesatrail

import java.util.Calendar

internal enum class BudgetPeriod(val label: String) {
    Daily("Daily"),
    Weekly("Weekly"),
    Monthly("Monthly"),
    Yearly("Yearly")
}

internal data class Budget(
    val id: String,
    val category: String,
    val period: BudgetPeriod,
    val limit: Double
)

internal data class BudgetPeriodRange(val start: Long, val endExclusive: Long)

internal fun budgetPeriodRange(period: BudgetPeriod, timestamp: Long): BudgetPeriodRange {
    val startCalendar = Calendar.getInstance().apply {
        timeInMillis = timestamp
        when (period) {
            BudgetPeriod.Daily -> Unit
            BudgetPeriod.Weekly -> {
                firstDayOfWeek = Calendar.MONDAY
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            }
            BudgetPeriod.Monthly -> set(Calendar.DAY_OF_MONTH, 1)
            BudgetPeriod.Yearly -> {
                set(Calendar.MONTH, Calendar.JANUARY)
                set(Calendar.DAY_OF_MONTH, 1)
            }
        }
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val endCalendar = startCalendar.clone() as Calendar
    when (period) {
        BudgetPeriod.Daily -> endCalendar.add(Calendar.DAY_OF_YEAR, 1)
        BudgetPeriod.Weekly -> endCalendar.add(Calendar.WEEK_OF_YEAR, 1)
        BudgetPeriod.Monthly -> endCalendar.add(Calendar.MONTH, 1)
        BudgetPeriod.Yearly -> endCalendar.add(Calendar.YEAR, 1)
    }
    return BudgetPeriodRange(startCalendar.timeInMillis, endCalendar.timeInMillis)
}

internal fun budgetUsage(budget: Budget, expenses: List<Expense>, timestamp: Long): Double {
    val range = budgetPeriodRange(budget.period, timestamp)
    return expenses.asSequence()
        .filter { it.category == budget.category && it.date >= range.start && it.date < range.endExclusive }
        .sumOf { it.amount + it.transactionFee }
}
