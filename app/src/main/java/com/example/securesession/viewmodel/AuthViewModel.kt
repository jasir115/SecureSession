package com.example.securesession.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securesession.data.OtpManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val email: String = "",
    val otp: String = "",
    val isOtpSent: Boolean = false,
    val remainingTime: Int = 0,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false
)

class AuthViewModel(private val otpManager: OtpManager) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState

    private var timerJob: Job? = null

    fun onEmailChange(email: String) {
        _authState.value = _authState.value.copy(email = email)
    }

    fun onOtpChange(otp: String) {
        if (otp.length <= 6) {
            _authState.value = _authState.value.copy(otp = otp)
        }
    }

    fun sendOtp() {
        viewModelScope.launch {
            val email = _authState.value.email
            if (email.isNotBlank()) {
                val generatedOtp = otpManager.generateOtp(email)
                println("Generated OTP for $email: $generatedOtp") // For testing
                _authState.value = _authState.value.copy(
                    isOtpSent = true,
                    remainingTime = 60,
                    errorMessage = null
                )
                startOtpTimer()
            }
        }
    }

    fun resendOtp() {
        timerJob?.cancel()
        sendOtp()
    }

    fun verifyOtp() {
        viewModelScope.launch {
            val state = _authState.value
            val result = otpManager.verifyOtp(state.email, state.otp)
            when (result) {
                is OtpManager.VerificationResult.Success -> {
                    _authState.value = _authState.value.copy(isLoggedIn = true, errorMessage = null)
                    timerJob?.cancel()
                }
                is OtpManager.VerificationResult.Expired -> {
                    _authState.value = _authState.value.copy(errorMessage = "OTP has expired.")
                }
                is OtpManager.VerificationResult.MaxAttemptsReached -> {
                    _authState.value = _authState.value.copy(errorMessage = "Maximum OTP attempts reached.")
                }
                is OtpManager.VerificationResult.Invalid -> {
                    _authState.value = _authState.value.copy(errorMessage = result.message)
                }
            }
        }
    }

    private fun startOtpTimer() {
        timerJob = viewModelScope.launch {
            for (i in 60 downTo 0) {
                _authState.value = _authState.value.copy(remainingTime = i)
                delay(1000)
            }
        }
    }

    fun logout() {
        _authState.value = AuthState()
        timerJob?.cancel()
    }
}