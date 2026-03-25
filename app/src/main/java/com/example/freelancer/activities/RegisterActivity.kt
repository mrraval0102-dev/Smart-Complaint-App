package com.example.freelancer.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.freelancer.R
import com.example.freelancer.databinding.ActivityRegisterBinding
import com.example.freelancer.models.User
import com.example.freelancer.utils.InputValidator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Setup click listeners
        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Register button click handler
        binding.registerButton.setOnClickListener {
            registerUser()
        }

        // Login link click handler
        binding.loginLink.setOnClickListener {
            navigateToLogin()
        }
    }

    private fun validateInputs(): Boolean {
        val name = binding.nameInput.text.toString()
        val email = binding.emailInput.text.toString()
        val password = binding.passwordInput.text.toString()

        // Clear previous errors
        binding.nameInputLayout.error = null
        binding.emailInputLayout.error = null
        binding.passwordInputLayout.error = null

        var isValid = true

        // Validate name
        val nameError = InputValidator.getRequiredFieldError(name, "Name")
        if (nameError != null) {
            binding.nameInputLayout.error = nameError
            isValid = false
        }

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

    private fun registerUser() {
        // Validate inputs first
        if (!validateInputs()) {
            return
        }

        val name = binding.nameInput.text.toString().trim()
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()

        // Show progress indicator
        showLoading(true)

        // Call Firebase Auth createUserWithEmailAndPassword
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                // Get the created user ID
                val userId = authResult.user?.uid
                
                if (userId != null) {
                    // Create user document in Firestore
                    createUserDocument(userId, name, email)
                } else {
                    // Hide progress indicator
                    showLoading(false)
                    Toast.makeText(this, R.string.error_auth_failed, Toast.LENGTH_LONG).show()
                }
            }
            .addOnFailureListener { exception ->
                // Hide progress indicator
                showLoading(false)
                
                // Handle errors and display appropriate error messages
                handleRegisterError(exception)
            }
    }

    private fun createUserDocument(userId: String, name: String, email: String) {
        // Create user object
        val user = User(
            userId = userId,
            name = name,
            email = email,
            role = "user"
        )

        // Store user document in Firestore users collection
        firestore.collection("users")
            .document(userId)
            .set(user.toMap())
            .addOnSuccessListener {
                // Hide progress indicator
                showLoading(false)
                
                // Show success message
                Toast.makeText(this, R.string.success_register, Toast.LENGTH_SHORT).show()
                
                // Navigate to HomeActivity
                navigateToHome()
            }
            .addOnFailureListener { exception ->
                // Hide progress indicator
                showLoading(false)
                
                // Handle Firestore error
                val errorMessage = exception.message ?: "Failed to create user profile"
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
    }

    private fun handleRegisterError(exception: Exception) {
        val errorMessage = when (exception) {
            is FirebaseAuthUserCollisionException -> {
                getString(R.string.error_email_exists)
            }
            is FirebaseAuthWeakPasswordException -> {
                "Password should be at least 6 characters"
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
            binding.registerButton.isEnabled = false
            binding.registerButton.text = ""
        } else {
            binding.progressBar.visibility = View.GONE
            binding.registerButton.isEnabled = true
            binding.registerButton.text = getString(R.string.register_button)
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun navigateToLogin() {
        finish()
    }
}
