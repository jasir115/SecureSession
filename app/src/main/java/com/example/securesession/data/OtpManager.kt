package com.example.securesession.data

import com.example.securesession.analytics.AnalyticsLogger
import java.util.concurrent.TimeUnit
import kotlin.random.Random

data class OtpData(
    val code: String,
    val expiryTime: Long,
    val attempts: Int = 0
)

class OtpManager {
    private val otpStorage = mutableMapOf<String, OtpData>()
    private val OTP_EXPIRY_MILLIS = TimeUnit.SECONDS.toMillis(60)
    private val MAX_ATTEMPTS = 3

    fun generateOtp(email: String): String {
        val code = (100000..999999).random().toString()
        val expiryTime = System.currentTimeMillis() + OTP_EXPIRY_MILLIS
        otpStorage[email] = OtpData(code, expiryTime, 0)
        AnalyticsLogger.logOtpGenerated(email)
        return code
    }

    fun verifyOtp(email: String, enteredCode: String): VerificationResult {
        val data = otpStorage[email] ?: return VerificationResult.Invalid("No OTP generated for this email")

        if (System.currentTimeMillis() > data.expiryTime) {
            AnalyticsLogger.logOtpValidationFailure(email, "expired")
            return VerificationResult.Expired
        }

        if (data.attempts >= MAX_ATTEMPTS) {
            AnalyticsLogger.logOtpValidationFailure(email, "max_attempts_reached")
            return VerificationResult.MaxAttemptsReached
        }

        if (data.code == enteredCode) {
            otpStorage.remove(email)
            AnalyticsLogger.logOtpValidationSuccess(email)
            return VerificationResult.Success
        } else {
            val newData = data.copy(attempts = data.attempts + 1)
            otpStorage[email] = newData
            AnalyticsLogger.logOtpValidationFailure(email, "incorrect_code")
            return VerificationResult.Invalid("Incorrect OTP. Attempts left: ${MAX_ATTEMPTS - newData.attempts}")
        }
    }

    sealed class VerificationResult {
        object Success : VerificationResult()
        object Expired : VerificationResult()
        object MaxAttemptsReached : VerificationResult()
        data class Invalid(val message: String) : VerificationResult()
    }
}