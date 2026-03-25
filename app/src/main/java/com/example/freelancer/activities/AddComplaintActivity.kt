package com.example.freelancer.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.freelancer.R
import com.example.freelancer.databinding.ActivityAddComplaintBinding
import com.example.freelancer.utils.CloudinaryHelper
import com.example.freelancer.utils.InputValidator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

/**
 * AddComplaintActivity - Screen for submitting new complaints
 * Allows users to create complaints with title, description, and image
 */
class AddComplaintActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddComplaintBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var selectedImageUri: Uri? = null

    // Image picker launcher using ActivityResultContracts.GetContent
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.imagePreview.setImageURI(it)
            binding.imagePreviewCard.visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityAddComplaintBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Firebase
        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Initialize Cloudinary
        CloudinaryHelper.initialize(this)

        // Setup click listeners
        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Select image button click handler
        binding.selectImageButton.setOnClickListener {
            selectImage()
        }

        // Submit button click handler
        binding.submitButton.setOnClickListener {
            submitComplaint()
        }
    }

    private fun selectImage() {
        imagePickerLauncher.launch("image/*")
    }

    private fun validateInputs(): Boolean {
        val title = binding.titleInput.text.toString()
        val description = binding.descriptionInput.text.toString()

        // Clear previous errors
        binding.titleInputLayout.error = null
        binding.descriptionInputLayout.error = null

        var isValid = true

        // Validate title
        val titleError = InputValidator.getRequiredFieldError(title, "Title")
        if (titleError != null) {
            binding.titleInputLayout.error = titleError
            isValid = false
        }

        // Validate description
        val descriptionError = InputValidator.getRequiredFieldError(description, "Description")
        if (descriptionError != null) {
            binding.descriptionInputLayout.error = descriptionError
            isValid = false
        }

        // Validate image selected
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        return isValid
    }

    private fun submitComplaint() {
        // Validate inputs first
        if (!validateInputs()) {
            return
        }

        val imageUri = selectedImageUri ?: return

        // Show progress indicator
        showLoading(true)

        // Upload image to Cloudinary
        lifecycleScope.launch {
            try {
                val imageUrl = CloudinaryHelper.uploadImage(this@AddComplaintActivity, imageUri)

                if (imageUrl != null) {
                    // Image upload successful, create complaint document
                    createComplaintDocument(imageUrl)
                } else {
                    // Image upload failed
                    showLoading(false)
                    Toast.makeText(
                        this@AddComplaintActivity,
                        R.string.error_upload_failed,
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                // Handle upload error
                showLoading(false)
                Toast.makeText(
                    this@AddComplaintActivity,
                    R.string.error_upload_failed,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun createComplaintDocument(imageUrl: String) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            showLoading(false)
            Toast.makeText(this, R.string.error_auth_failed, Toast.LENGTH_SHORT).show()
            return
        }

        val title = binding.titleInput.text.toString().trim()
        val description = binding.descriptionInput.text.toString().trim()

        // Create complaint document with all required Firestore fields
        val complaint = hashMapOf(
            "userId" to userId,
            "title" to title,
            "description" to description,
            "imageUrl" to imageUrl,
            "status" to "Pending",
            "timestamp" to FieldValue.serverTimestamp(),
            "adminRemark" to "",
            "updatedAt" to FieldValue.serverTimestamp()
        )

        // Add to Firestore
        firestore.collection("complaints")
            .add(complaint)
            .addOnSuccessListener {
                showLoading(false)

                Toast.makeText(
                    this,
                    R.string.success_complaint_submitted,
                    Toast.LENGTH_SHORT
                ).show()

                navigateToHome()
            }
            .addOnFailureListener { exception ->
                showLoading(false)
                handleSubmitError(exception)
            }
    }

    private fun handleSubmitError(exception: Exception) {
        val errorMessage = if (exception.message?.contains("network", ignoreCase = true) == true) {
            getString(R.string.error_network)
        } else {
            getString(R.string.error_submit_failed)
        }

        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
            binding.submitButton.isEnabled = false
            binding.selectImageButton.isEnabled = false
            binding.submitButton.text = ""
        } else {
            binding.progressBar.visibility = View.GONE
            binding.submitButton.isEnabled = true
            binding.selectImageButton.isEnabled = true
            binding.submitButton.text = getString(R.string.submit_complaint)
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}
