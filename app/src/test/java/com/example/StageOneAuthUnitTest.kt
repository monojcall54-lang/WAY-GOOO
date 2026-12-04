package com.example

import com.example.core.config.AppConfig
import com.example.data.auth.DevTestingOtpAuthProvider
import com.example.data.auth.OtpRequestResult
import com.example.data.auth.OtpVerificationResult
import com.example.domain.auth.IndianMobileValidator
import com.example.domain.auth.MobileValidationResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StageOneAuthUnitTest {

    @Test
    fun `indian mobile validator accepts valid 10-digit prefixes 6 to 9`() {
        listOf("6123456789", "7987654321", "8877665544", "9876543210").forEach { number ->
            val result = IndianMobileValidator.validate(number)
            assertEquals(MobileValidationResult.Valid(number), result)
        }
    }

    @Test
    fun `indian mobile validator rejects empty, short, and non-Indian prefixes`() {
        assertEquals(MobileValidationResult.Empty, IndianMobileValidator.validate(""))
        assertEquals(MobileValidationResult.InvalidLength, IndianMobileValidator.validate("98765"))
        assertEquals(MobileValidationResult.InvalidIndianPrefix, IndianMobileValidator.validate("5123456789"))
        assertEquals(MobileValidationResult.InvalidIndianPrefix, IndianMobileValidator.validate("0987654321"))
    }

    @Test
    fun `indian mobile formatter inserts space after 5 digits`() {
        assertEquals("98765 43210", IndianMobileValidator.formatDisplay("9876543210"))
        assertEquals("9876", IndianMobileValidator.formatDisplay("9876"))
    }

    @Test
    fun `dev otp provider generates 6-digit code and verifies matching code`() = runTest {
        val provider = DevTestingOtpAuthProvider(simulatedNetworkDelayMs = 0L)
        val request = provider.requestOtp("+91", "9876543210")
        assertTrue(request is OtpRequestResult.Success)
        val challenge = (request as OtpRequestResult.Success).challenge

        val generated = challenge.devGeneratedOtpForBanner
        assertNotNull(generated)
        assertEquals(6, generated!!.length)
        assertTrue(generated.all { it.isDigit() })

        val verification = provider.verifyOtp(challenge, generated)
        assertTrue(verification is OtpVerificationResult.Verified)
        val session = (verification as OtpVerificationResult.Verified).session
        assertEquals("+91", session.countryCode)
        assertEquals("9876543210", session.mobileNumber)
    }

    @Test
    fun `dev otp provider decrements attempts on wrong code and exhausts after max attempts`() = runTest {
        val config = AppConfig(maxOtpAttempts = 2)
        val provider = DevTestingOtpAuthProvider(config = config, simulatedNetworkDelayMs = 0L)
        val challenge = (provider.requestOtp("+91", "9876543210") as OtpRequestResult.Success).challenge
        val wrongCode = if (challenge.devGeneratedOtpForBanner == "000000") "999999" else "000000"

        val firstAttempt = provider.verifyOtp(challenge, wrongCode)
        assertEquals(OtpVerificationResult.InvalidCode(remainingAttempts = 1), firstAttempt)

        val secondAttempt = provider.verifyOtp(challenge, wrongCode)
        assertEquals(OtpVerificationResult.AttemptsExhausted, secondAttempt)
    }

    @Test
    fun `dev otp provider expires challenge after TTL`() = runTest {
        var fakeTime = 1_000_000L
        val config = AppConfig(otpExpirySeconds = 60)
        val provider = DevTestingOtpAuthProvider(
            config = config,
            simulatedNetworkDelayMs = 0L,
            clockMillis = { fakeTime },
        )
        val challenge = (provider.requestOtp("+91", "9876543210") as OtpRequestResult.Success).challenge
        fakeTime += 61_000L

        val result = provider.verifyOtp(challenge, challenge.devGeneratedOtpForBanner!!)
        assertEquals(OtpVerificationResult.Expired, result)
    }

    @Test
    fun `dev otp resend invalidates prior challenge`() = runTest {
        val provider = DevTestingOtpAuthProvider(simulatedNetworkDelayMs = 0L)
        val firstChallenge = (provider.requestOtp("+91", "9876543210") as OtpRequestResult.Success).challenge
        val secondChallenge = (provider.resendOtp(firstChallenge) as OtpRequestResult.Success).challenge

        val oldResult = provider.verifyOtp(firstChallenge, firstChallenge.devGeneratedOtpForBanner!!)
        assertEquals(OtpVerificationResult.Expired, oldResult)

        val newResult = provider.verifyOtp(secondChallenge, secondChallenge.devGeneratedOtpForBanner!!)
        assertTrue(newResult is OtpVerificationResult.Verified)
    }
}
