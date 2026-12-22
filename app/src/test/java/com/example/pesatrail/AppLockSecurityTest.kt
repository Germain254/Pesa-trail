package com.example.pesatrail

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockSecurityTest {
    @Test
    fun storesSaltedPinHashAndVerifiesOnlyMatchingPin() {
        val firstCredential = createPinCredential("0427")
        val secondCredential = createPinCredential("0427")

        assertNotEquals(firstCredential.salt, secondCredential.salt)
        assertNotEquals(firstCredential.hash, secondCredential.hash)
        assertTrue(verifyPin("0427", firstCredential))
        assertFalse(verifyPin("0428", firstCredential))
        assertFalse(verifyPin("427", firstCredential))
    }
}
