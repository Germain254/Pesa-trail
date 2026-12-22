package com.example.pesatrail

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MpesaMessageParserTest {
    @Test
    fun parsesAmountRecipientDateAndFee() {
        val parsed = parseMpesaMessage(
            "QWE123 Confirmed. Ksh1,234.50 sent to JANE DOE 0712345678 on 22/12/26 at 2:05 PM. " +
                "New M-PESA balance is Ksh5,000.00. Transaction cost, Ksh15.00."
        )

        assertNotNull(parsed)
        assertEquals(1234.50, parsed!!.amount, 0.001)
        assertEquals("JANE DOE 0712345678", parsed.recipient)
        assertEquals(15.0, parsed.transactionFee!!, 0.001)
        assertEquals(5000.0, parsed.accountBalance!!, 0.001)
        val calendar = Calendar.getInstance().apply { timeInMillis = parsed.date!! }
        assertEquals(2026, calendar.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, calendar.get(Calendar.MONTH))
        assertEquals(22, calendar.get(Calendar.DAY_OF_MONTH))
        assertEquals(14, calendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(5, calendar.get(Calendar.MINUTE))
    }

    @Test
    fun parsesDateWithoutTimeAndAllowsMissingRecipientOrFee() {
        val parsed = parseMpesaMessage("Confirmed. Ksh 350.00 paid for airtime on 01/02/2025.")

        assertNotNull(parsed)
        assertEquals(350.0, parsed!!.amount, 0.001)
        assertNull(parsed.recipient)
        assertNull(parsed.transactionFee)
        assertNull(parsed.accountBalance)
        val calendar = Calendar.getInstance().apply { timeInMillis = parsed.date!! }
        assertEquals(2025, calendar.get(Calendar.YEAR))
        assertEquals(Calendar.FEBRUARY, calendar.get(Calendar.MONTH))
        assertEquals(1, calendar.get(Calendar.DAY_OF_MONTH))
        assertEquals(12, calendar.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun rejectsMessageWithoutTransactionAmount() {
        assertNull(parseMpesaMessage("Your M-PESA balance is Ksh 5,000.00. Transaction cost Ksh 15.00."))
    }
}
