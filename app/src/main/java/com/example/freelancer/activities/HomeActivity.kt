package com.example.freelancer.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.freelancer.R
import com.example.freelancer.adapters.ComplaintsAdapter
import com.example.freelancer.databinding.ActivityHomeBinding
import com.example.freelancer.models.Complaint
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

/**
 * HomeActivity - Main screen displaying list of complaints
 * Features:
 * - RecyclerView with complaints list
 * - SwipeRefreshLayout for pull-to-refresh
 * - BottomNavigationView for navigation
 * - Empty state when no complaints exist
 * - Loading indicator during data fetch
 * - Error handling for Firestore operations
 */
class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var complaintsAdapter: ComplaintsAdapter
    private val complaintsList = mutableListOf<Complaint>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityHomeBinding.inflate(layoutInflater)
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

        // Setup UI components
        setupRecyclerView()
        setupBottomNavigation()
        setupSwipeRefresh()

        // Load complaints
        loadComplaints()
    }

    /**
     * Setup RecyclerView with LinearLayoutManager and ComplaintsAdapter
     */
    private fun setupRecyclerView() {
        complaintsAdapter = ComplaintsAdapter(complaintsList) { complaint ->
            navigateToDetail(complaint)
        }
        
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = complaintsAdapter
        }
    }

    /**
     * Setup BottomNavigationView with item selection handler
     */
    private fun setupBottomNavigation() {
        // Set Home as selected by default
        binding.bottomNav.selectedItemId = R.id.nav_home
        
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on home, do nothing
                    true
                }
                R.id.nav_add -> {
                    navigateToAddComplaint()
                    true
                }
                R.id.nav_notifications -> {
                    startActivity(Intent(this, NotificationActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    navigateToProfile()
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Setup SwipeRefreshLayout for pull-to-refresh
     */
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            loadComplaints()
        }
    }

    /**
     * Load complaints from Firestore ordered by timestamp descending
     */
    private fun loadComplaints() {
        val currentUserId = auth.currentUser?.uid
        if (currentUserId == null) {
            showLoading(false)
            updateEmptyState()
            return
        }

        // Show progress indicator
        showLoading(true)

        try {
            firestore.collection("complaints")
                .whereEqualTo("userId", currentUserId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener { documents ->
                    // Clear existing list
                    complaintsList.clear()

                    // Parse documents to Complaint objects
                    for (document in documents) {
                        try {
                            val complaint = document.toObject(Complaint::class.java)
                            complaintsList.add(complaint)
                        } catch (e: Exception) {
                            // Log error but continue processing other documents
                            e.printStackTrace()
                        }
                    }

                    // Notify adapter of data change
                    complaintsAdapter.notifyDataSetChanged()

                    // Hide progress indicator
                    showLoading(false)

                    // Show/hide empty state
                    updateEmptyState()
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
            binding.swipeRefresh.isRefreshing = false
        } else {
            binding.progressBar.visibility = View.GONE
            binding.swipeRefresh.isRefreshing = false
        }
    }

    /**
     * Display empty state when no complaints exist
     */
    private fun updateEmptyState() {
        if (complaintsList.isEmpty()) {
            binding.emptyStateText.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.emptyStateText.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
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
                exception.message ?: getString(R.string.error_generic)
            }
        }

        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
        
        // Show empty state on error
        updateEmptyState()
    }

    /**
     * Navigate to ComplaintDetailActivity with complaint data
     */
    private fun navigateToDetail(complaint: Complaint) {
        val intent = Intent(this, ComplaintDetailActivity::class.java).apply {
            putExtra("complaint", complaint)
        }
        startActivity(intent)
    }

    /**
     * Navigate to AddComplaintActivity
     */
    private fun navigateToAddComplaint() {
        val intent = Intent(this, AddComplaintActivity::class.java)
        startActivity(intent)
    }

    /**
     * Navigate to ProfileActivity
     */
    private fun navigateToProfile() {
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Reload complaints when returning to this activity
        // This ensures new complaints are displayed after submission
        loadComplaints()
        
        // Reset bottom navigation selection to Home
        binding.bottomNav.selectedItemId = R.id.nav_home
    }
}
