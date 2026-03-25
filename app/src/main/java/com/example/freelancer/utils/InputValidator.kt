package com.example.freelancer.utils

import android.util.Patterns

/**
 * Utility class for input validation
 * Provides validation methods for email, password, and general text inputs
 */
object InputValidator {
    
    /**
     * Validate email format using Android Patterns
     * @param email Email string to validate
     * @return true if email format is valid, false otherwise
     */
    fun isValidEmail(email: String): Boolean {
        val trimmedEmail = email.trim()
        return trimmedEmail.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()
    }
    
    /**
     * Validate password length (minimum 6 characters)
     * @param password Password string to validate
     * @return true if password meets minimum length requirement, false otherwise
     */
    fun isValidPassword(password: String): Boolean {
        val trimmedPassword = password.trim()
        return trimmedPassword.length >= 6
    }
    
    /**
     * Validate that string is not empty after trimming whitespace
     * @param text String to validate
     * @return true if string is not empty after trim, false otherwise
     */
    fun isNotEmpty(text: String): Boolean {
        return text.trim().isNotEmpty()
    }
    
    /**
     * Get validation error message for email
     * @param email Email string to validate
     * @return Error message if invalid, null if valid
     */
    fun getEmailError(email: String): String? {
        val trimmedEmail = email.trim()
        return when {
            trimmedEmail.isEmpty() -> "Email is required"
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Invalid email format"
            else -> null
        }
    }
    
    /**
     * Get validation error message for password
     * @param password Password string to validate
     * @return Error message if invalid, null if valid
     */
    fun getPasswordError(password: String): String? {
        val trimmedPassword = password.trim()
        return when {
            trimmedPassword.isEmpty() -> "Password is required"
            trimmedPassword.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }
    
    /**
     * Get validation error message for required text field
     * @param text String to validate
     * @param fieldName Name of the field for error message
     * @return Error message if invalid, null if valid
     */
    fun getRequiredFieldError(text: String, fieldName: String): String? {
        return if (text.trim().isEmpty()) {
            "$fieldName is required"
        } else {
            null
        }
    }
}
