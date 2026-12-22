package com.example.pesatrail

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

internal data class PinCredential(val salt: String, val hash: String)

private const val PIN_HASH_ITERATIONS = 120_000

internal fun createPinCredential(pin: String): PinCredential {
    require(pin.matches(Regex("^\\d{4,8}$")))
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
    return PinCredential(salt.toHex(), derivePinHash(pin, salt).toHex())
}

internal fun verifyPin(pin: String, credential: PinCredential): Boolean {
    if (!pin.matches(Regex("^\\d{4,8}$"))) return false
    val salt = credential.salt.hexToBytes() ?: return false
    val expected = credential.hash.hexToBytes() ?: return false
    if (salt.size != 16 || expected.size != 32) return false
    return MessageDigest.isEqual(expected, derivePinHash(pin, salt))
}

private fun derivePinHash(pin: String, salt: ByteArray): ByteArray {
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(SecretKeySpec(pin.toByteArray(Charsets.UTF_8), "HmacSHA256"))
    var u = mac.doFinal(salt + byteArrayOf(0, 0, 0, 1))
    val result = u.copyOf()
    repeat(PIN_HASH_ITERATIONS - 1) {
        u = mac.doFinal(u)
        for (index in result.indices) result[index] = (result[index].toInt() xor u[index].toInt()).toByte()
    }
    return result
}

private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it.toInt() and 0xff) }

private fun String.hexToBytes(): ByteArray? {
    if (length % 2 != 0 || !matches(Regex("^[0-9a-fA-F]*$"))) return null
    return chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
