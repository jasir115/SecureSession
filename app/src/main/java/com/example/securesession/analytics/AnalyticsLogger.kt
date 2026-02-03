package com.example.securesession.analytics

import timber.log.Timber

object AnalyticsLogger {
    fun logEvent(event: String, properties: Map<String, Any> = emptyMap()) {
        Timber.i("Event: $event, Properties: $properties")
    }

    fun logOtpGenerated(email: String) {
        logEvent("otp_generated", mapOf("email" to email))
    }

    fun logOtpValidationSuccess(email: String) {
        logEvent("otp_validation_success", mapOf("email" to email))
    }

    fun logOtpValidationFailure(email: String, reason: String) {
        logEvent("otp_validation_failure", mapOf("email" to email, "reason" to reason))
    }

    fun logLogout(email: String) {
        logEvent("logout", mapOf("email" to email))
    }
}