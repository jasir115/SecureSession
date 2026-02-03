# SecureSession: Passwordless Authentication App

This project is an Android application demonstrating a passwordless authentication flow using a one-time password (OTP) sent via email. It features a clean, modern UI built with Jetpack Compose and follows a ViewModel architecture.

## Features

- **Passwordless Login**: Users can log in using only their email address and a 6-digit OTP.
- **OTP Generation & Validation**: OTPs are generated locally and have a 60-second expiry.
- **Session Tracking**: A live session screen shows the start time and duration.
- **Analytics**: Key events are logged using an external SDK.
- **Modern Tech Stack**: Built with Kotlin, Jetpack Compose, ViewModel, and Coroutines.

---

## 1. OTP Logic and Expiry Handling

The core of the authentication process is managed by the `OtpManager` class.

- **Generation**: When a user requests an OTP, a random 6-digit code is generated. This code, along with a 60-second expiry timestamp and an attempt counter, is stored locally.
- **Verification**: The app checks the entered code against the stored one. It first verifies that the OTP has not expired and that the user has not exceeded the maximum of 3 validation attempts.
- **Expiry**: If the user takes longer than 60 seconds to enter the OTP, it becomes invalid, and they are shown an "OTP has expired" message. They can then use the "Resend OTP" button to request a new one, which resets the timer.
- **Invalid Attempts**: If the user enters the wrong OTP, the attempt counter is increased. After 3 incorrect attempts, the OTP is invalidated, and the user must request a new one.

---

## 2. Data Structures Used and Why

The primary data structure in this project is a `MutableMap` located in the `OtpManager`:

```kotlin
private val otpStorage = mutableMapOf<String, OtpData>()
```

- **Why a Map?**: A `Map` was chosen because it provides an efficient way to associate a unique key (the user's email) with its corresponding value (`OtpData`). This allows for quick O(1) average-case lookups, which is perfect for retrieving OTP details when a user tries to verify their code.

- **Why a Data Class?**: The `OtpData` object is a `data class`. This is a concise way to group related pieces of information—the OTP `code`, its `expiryTime`, and the number of `attempts`—into a single, easy-to-manage object. Data classes in Kotlin automatically provide useful functions like `equals()`, `hashCode()`, and `copy()`.

---

## 3. External SDK Choice: Timber

For external SDK integration, I chose **Timber**.

- **Why Timber?**: Timber is a lightweight yet powerful logging library for Android. It was chosen for several reasons:
    1.  **Simplicity**: It has a very simple API. Instead of `Log.d(...)`, you just use `Timber.d(...)`.
    2.  **Clean Production Code**: It automatically handles the removal of log statements from release builds. This means our production app isn't slowed down by unnecessary logging.
    3.  **Extensibility**: Timber is highly extensible, which made it easy to create the `AnalyticsLogger` wrapper to log specific user events like `otp_generated` and `logout`.

---

## 4. AI Assistance vs. Self-Implementation

My approach for this project was to build the core structure and logic based on my own understanding of the requirements and modern Android architecture, while leveraging AI assistance for specific implementation details.

- **What I Understood and Implemented Myself**: I designed and implemented the overall project structure, including the `viewmodel`, `data`, and `ui` packages. I created the `OtpManager` to handle all business logic, the `AuthViewModel` to manage state, and the navigation flow between the screens.

- **What I Used AI Assistance For**: I used AI assistance to help refine the UI implementation in `SessionScreen.kt`. Specifically, I received help in structuring the `LaunchedEffect` to create a reliable, live-updating session timer that correctly survives recompositions and stops when the user logs out. The AI provided the efficient code snippet for the timer loop and formatting the `mm:ss` duration text.
