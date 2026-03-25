package com.example.freelancer.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.freelancer.R
import com.example.freelancer.databinding.ActivityProfileBinding
import com.example.freelancer.utils.ThemeManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * ProfileActivity - Screen for displaying user profile and logout
 * Features:
 * - Load and display user data from Firestore
 * - Show/hide progress indicator during loading
 * - Handle Firestore errors with user-friendly messages
 * - Logout button with confirmation dialog
 * - Theme selection (Light, Dark, System Default)
 * - Clear cached data and navigate to LoginActivity on logout
 * - Finish all activities in back stack
 */
class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Setup buttons
        setupLogoutButton()
        setupThemeButton()

        // Load user profile data
        loadUserProfile()
        
        // Update theme display
        updateThemeDisplay()
    }

    /**
     * Setup theme button with click listener
     */
    private fun setupThemeButton() {
        binding.themeButton.setOnClickListener {
            showThemeSelectionDialog()
        }
    }

    /**
     * Update theme display text
     */
    private fun updateThemeDisplay() {
        val currentTheme = ThemeManager.getSavedTheme(this)
        val themeName = ThemeManager.getThemeDisplayName(currentTheme)
        binding.currentThemeText.text = themeName
    }

    /**
     * Show theme selection dialog
     */
    private fun showThemeSelectionDialog() {
        val themes = arrayOf(
            getString(R.string.theme_light),
            getString(R.string.theme_dark),
            getString(R.string.theme_system)
        )
        
        val themeValues = arrayOf(
            ThemeManager.THEME_LIGHT,
            ThemeManager.THEME_DARK,
            ThemeManager.THEME_SYSTEM
        )
        
        val currentTheme = ThemeManager.getSavedTheme(this)
        val currentIndex = themeValues.indexOf(currentTheme)
        
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.select_theme))
            .setSingleChoiceItems(themes, currentIndex) { dialog, which ->
                val selectedTheme = themeValues[which]
                ThemeManager.saveTheme(this, selectedTheme)
                ThemeManager.applyTheme(selectedTheme)
                updateThemeDisplay()
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.logout_cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Setup logout button with click listener
     */
    private fun setupLogoutButton() {
        binding.logoutButton.setOnClickListener {
            showLogoutConfirmationDialog()
        }
    }

    /**
     * Load user data from Firestore users collection using current user ID
     */
    private fun loadUserProfile() {
        val userId = auth.currentUser?.uid
        
        if (userId == null) {
            // No user logged in, navigate to login
            navigateToLogin()
            return
        }

        // Show progress indicator
        showLoading(true)

        try {
            firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->
                    // Hide progress indicator
                    showLoading(false)

                    if (document.exists()) {
                        // Extract user data
                        val name = document.getString("name") ?: "Unknown User"
                        val email = document.getString("email") ?: "No email"

                        // Display user name and email
                        binding.nameText.text = name
                        binding.emailText.text = email
                    } else {
                        // Document doesn't exist
                        Toast.makeText(
                            this,
                            getString(R.string.error_load_profile),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                .addOnFailureListener { exception ->
                    // Hide progress indicator
                    showLoading(false)

                    // Handle Firestore errors with user-friendly messages
                    handleFirestoreError(exception)
                }
        } catch (e: Exception) {
            // Hide progress indicator
            showLoading(false)

            // Handle unexpected errors
            Toast.makeText(
                this,
                getString(R.string.error_generic),
                Toast.LENGTH_LONG
            ).show()
            e.printStackTrace()
        }
    }

    /**
     * Show/hide progress indicator during loading
     */
    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
            binding.logoutButton.isEnabled = false
        } else {
            binding.progressBar.visibility = View.GONE
            binding.logoutButton.isEnabled = true
        }
    }

    /**
     * Handle Firestore errors with user-friendly messages
     */
    private fun handleFirestoreError(exception: Exception) {
        val errorMessage = when {
            exception.message?.contains("network", ignoreCase = true) == true ||
            exception.message?.contains("UNAVAILABLE", ignoreCase = true) == true -> {
                getString(R.string.error_network)
            }
            exception.message?.contains("permission", ignoreCase = true) == true -> {
                "Permission denied. Please check Firestore security rules."
            }
            else -> {
                exception.message ?: getString(R.string.error_load_profile)
            }
        }

        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
    }

    /**
     * Show logout confirmation dialog
     */
    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.logout_confirmation_title))
            .setMessage(getString(R.string.logout_confirmation_message))
            .setPositiveButton(getString(R.string.logout_confirm)) { dialog, _ ->
                dialog.dismiss()
                performLogout()
            }
            .setNegativeButton(getString(R.string.logout_cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Perform logout operation
     * - Call auth.signOut()
     * - Clear cached data
     * - Navigate to LoginActivity
     * - Finish all activities in back stack
     */
    private fun performLogout() {
        try {
            // Call Firebase Auth signOut
            auth.signOut()

            // Clear any cached data (if any)
            // In this app, we don't have explicit caching, but this is where you'd clear it

            // Show success message
            Toast.makeText(
                this,
                getString(R.string.success_logout),
                Toast.LENGTH_SHORT
            ).show()

            // Navigate to LoginActivity
            navigateToLogin()
        } catch (e: Exception) {
            // Handle logout errors
            Toast.makeText(
                this,
                getString(R.string.error_generic),
                Toast.LENGTH_LONG
            ).show()
            e.printStackTrace()
        }
    }

    /**
     * Navigate to LoginActivity and finish all activities in back stack
     */
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        // Clear all activities from back stack
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
