package com.example.freelancer

import android.app.Application
import com.example.freelancer.utils.ThemeManager
import com.google.firebase.FirebaseApp

/**
 * Application class for Smart Complaint App
 * Initializes Firebase and other app-wide services
 */
class SmartComplaintApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Apply saved theme before any UI is shown
        ThemeManager.applySavedTheme(this)
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
    }
}
