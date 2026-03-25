package com.example.freelancer.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.freelancer.databinding.ActivitySplashBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    companion object {
        private const val SPLASH_DELAY = 2000L // 2 seconds
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Display splash screen for minimum 2 seconds, then check auth status
        Handler(Looper.getMainLooper()).postDelayed({
            checkAuthStatus()
        }, SPLASH_DELAY)
    }

    private fun checkAuthStatus() {
        val currentUser = auth.currentUser
        
        if (currentUser != null) {
            // User is authenticated, check role and navigate accordingly
            checkUserRoleAndNavigate()
        } else {
            // User is not authenticated, navigate to LoginActivity
            navigateToLogin()
        }
    }

    /**
     * Check user role from Firestore and navigate accordingly
     */
    private fun checkUserRoleAndNavigate() {
        val userId = auth.currentUser?.uid
        
        if (userId == null) {
            navigateToLogin()
            return
        }

        try {
            firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val role = document.getString("role") ?: "user"
                        
                        when (role) {
                            "admin" -> navigateToAdminDashboard()
                            else -> navigateToHome()
                        }
                    } else {
                        // Document doesn't exist, default to user home
                        navigateToHome()
                    }
                }
                .addOnFailureListener {
                    // On error, default to user home
                    navigateToHome()
                }
        } catch (e: Exception) {
            // On error, default to user home
            e.printStackTrace()
            navigateToHome()
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun navigateToAdminDashboard() {
        val intent = Intent(this, AdminDashboardActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
