package com.example.freelancer.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.freelancer.R
import com.example.freelancer.databinding.ActivityLoginBinding
import com.example.freelancer.utils.InputValidator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityLoginBinding.inflate(layoutInflater)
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

        // Setup click listeners
        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Login button click handler
        binding.loginButton.setOnClickListener {
            loginUser()
        }

        // Register link click handler
        binding.registerLink.setOnClickListener {
            navigateToRegister()
        }
    }

    private fun validateInputs(): Boolean {
        val email = binding.emailInput.text.toString()
        val password = binding.passwordInput.text.toString()

        // Clear previous errors
        binding.emailInputLayout.error = null
        binding.passwordInputLayout.error = null

        var isValid = true

        // Validate email
        val emailError = InputValidator.getEmailError(email)
        if (emailError != null) {
            binding.emailInputLayout.error = emailError
            isValid = false
        }

        // Validate password
        val passwordError = InputValidator.getPasswordError(password)
        if (passwordError != null) {
            binding.passwordInputLayout.error = passwordError
            isValid = false
        }

        return isValid
    }

    private fun loginUser() {
        // Validate inputs first
        if (!validateInputs()) {
            return
        }

        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()

        // Show progress indicator
        showLoading(true)

        // Call Firebase Auth signInWithEmailAndPassword
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                // Authentication successful, now check user role
                checkUserRoleAndNavigate()
            }
            .addOnFailureListener { exception ->
                // Hide progress indicator
                showLoading(false)
                
                // Handle errors and display appropriate error messages
                handleLoginError(exception)
            }
    }

    /**
     * Check user role from Firestore and navigate accordingly
     * - If role = "admin", navigate to AdminDashboardActivity
     * - If role = "user", navigate to HomeActivity
     * - Handle errors safely
     */
    private fun checkUserRoleAndNavigate() {
        val userId = auth.currentUser?.uid
        
        if (userId == null) {
            showLoading(false)
            Toast.makeText(this, R.string.error_auth_failed, Toast.LENGTH_SHORT).show()
            return
        }

        // Keep loading indicator visible while checking role
        try {
            firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->
                    // Hide progress indicator
                    showLoading(false)

                    if (document.exists()) {
                        // Get user role
                        val role = document.getString("role") ?: "user"
                        
                        // Show success message
                        Toast.makeText(this, R.string.success_login, Toast.LENGTH_SHORT).show()
                        
                        // Navigate based on role
                        when (role) {
                            "admin" -> navigateToAdminDashboard()
                            else -> navigateToHome() // Default to user home
                        }
                    } else {
                        // Document doesn't exist, default to user home
                        Toast.makeText(this, R.string.success_login, Toast.LENGTH_SHORT).show()
                        navigateToHome()
                    }
                }
                .addOnFailureListener { exception ->
                    // Hide progress indicator
                    showLoading(false)

                    // Handle Firestore error but still allow login
                    Toast.makeText(
                        this,
                        "Warning: Could not verify role. Logging in as user.",
                        Toast.LENGTH_LONG
                    ).show()
                    
                    // Default to user home on error
                    navigateToHome()
                }
        } catch (e: Exception) {
            // Hide progress indicator
            showLoading(false)

            // Handle unexpected errors
            Toast.makeText(
                this,
                "Warning: Could not verify role. Logging in as user.",
                Toast.LENGTH_LONG
            ).show()
            e.printStackTrace()
            
            // Default to user home on error
            navigateToHome()
        }
    }

    private fun handleLoginError(exception: Exception) {
        val errorMessage = when (exception) {
            is FirebaseAuthInvalidUserException,
            is FirebaseAuthInvalidCredentialsException -> {
                getString(R.string.error_invalid_credentials)
            }
            else -> {
                // Check if it's a network error
                if (exception.message?.contains("network", ignoreCase = true) == true) {
                    getString(R.string.error_network)
                } else {
                    // Display Firebase error message or generic error
                    exception.message ?: getString(R.string.error_auth_failed)
                }
            }
        }

        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
            binding.loginButton.isEnabled = false
            binding.loginButton.text = ""
        } else {
            binding.progressBar.visibility = View.GONE
            binding.loginButton.isEnabled = true
            binding.loginButton.text = getString(R.string.login_button)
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

    private fun navigateToRegister() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
}
