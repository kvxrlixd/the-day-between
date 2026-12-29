package io.github.kvxrlixd.thedaybetween

import io.github.kvxrlixd.thedaybetween.security.PinCrypto
import io.github.kvxrlixd.thedaybetween.util.DayClock
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinCryptoTest {
    @Test
    fun pinHashVerifiesCorrectly() {
        val hashed = PinCrypto.hash("4829")
        assertTrue(PinCrypto.verify("4829", hashed.saltBase64, hashed.hashBase64))
        assertFalse(PinCrypto.verify("4828", hashed.saltBase64, hashed.hashBase64))
    }

    @Test
    fun lockoutEscalatesLikeInvisVault() {
        assertEquals(0L, PinCrypto.lockoutDurationMs(0))
        assertEquals(0L, PinCrypto.lockoutDurationMs(2))
        assertEquals(30_000L, PinCrypto.lockoutDurationMs(3))
        assertEquals(300_000L, PinCrypto.lockoutDurationMs(5))
        assertEquals(3_600_000L, PinCrypto.lockoutDurationMs(10))
    }

    @Test
    fun customDayCutoffChangesDayBoundary() {
        val previous = DayClock.dayStartsAtHour
        try {
            DayClock.dayStartsAtHour = 2L
            val atOneFifty = LocalDateTime.of(2026, 12, 29, 1, 50)
            val atTwoTen = LocalDateTime.of(2026, 12, 29, 2, 10)
            assertEquals(LocalDate.of(2026, 12, 28), DayClock.today(atOneFifty))
            assertEquals(LocalDate.of(2026, 12, 29), DayClock.today(atTwoTen))
        } finally {
            DayClock.dayStartsAtHour = previous
        }
    }
}
