package com.campus2career.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

fun formatDate(isoDate: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        val formatter = SimpleDateFormat("MMM d, yyyy", Locale.US)
        val date = parser.parse(isoDate)
        date?.let { formatter.format(it) } ?: isoDate
    } catch (e: Exception) {
        isoDate
    }
}

fun formatShortDate(isoDate: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val formatter = SimpleDateFormat("MMM d", Locale.US)
        val date = parser.parse(isoDate)
        date?.let { formatter.format(it) } ?: isoDate
    } catch (e: Exception) {
        isoDate
    }
}

fun friendlyAuthError(message: String): String {
    return when {
        "configuration-not-found" in message || "operation-not-allowed" in message ->
            "Email/Password sign-in is not enabled. Please try signing in with Google."
        "user-not-found" in message ->
            "No account found with this email. Please sign up first."
        "wrong-password" in message || "invalid-credential" in message ->
            "Incorrect email or password."
        "invalid-email" in message ->
            "Please enter a valid email address."
        "too-many-requests" in message ->
            "Too many failed attempts. Please try again later."
        "network-request-failed" in message ->
            "Network error. Please check your internet connection."
        "email-already-in-use" in message ->
            "An account with this email already exists."
        "weak-password" in message ->
            "Password must be at least 6 characters."
        else -> message
    }
}

fun stipendRange(min: Int?, max: Int?): String {
    return when {
        min != null && max != null -> "₹${min} - ₹${max}/mo"
        min != null -> "₹${min}/mo"
        max != null -> "Up to ₹${max}/mo"
        else -> "Unpaid"
    }
}
