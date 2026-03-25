package com.example.freelancer.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Helper object for Firebase services
 * Provides centralized access to Firebase Auth and Firestore instances
 */
object FirebaseHelper {
    
    /**
     * Get Firebase Authentication instance
     */
    fun getAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }
    
    /**
     * Get Firebase Firestore instance
     */
    fun getFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }
    
    /**
     * Check if user is currently authenticated
     */
    fun isUserAuthenticated(): Boolean {
        return getAuth().currentUser != null
    }
    
    /**
     * Get current user ID
     */
    fun getCurrentUserId(): String? {
        return getAuth().currentUser?.uid
    }
    
    /**
     * Get current user email
     */
    fun getCurrentUserEmail(): String? {
        return getAuth().currentUser?.email
    }
}
