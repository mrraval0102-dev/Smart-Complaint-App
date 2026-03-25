package com.example.freelancer.models

import com.google.firebase.firestore.DocumentId

/**
 * User data model for Firestore
 * Represents a user in the Smart Complaint App
 */
data class User(
    @DocumentId
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "user"
) {
    /**
     * Convert User object to HashMap for Firestore
     */
    fun toMap(): HashMap<String, Any> {
        return hashMapOf(
            "name" to name,
            "email" to email,
            "role" to role
        )
    }
}
