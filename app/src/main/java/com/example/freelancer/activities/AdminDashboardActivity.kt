package com.example.freelancer.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.freelancer.R
import com.example.freelancer.adapters.AdminComplaintsAdapter
import com.example.freelancer.databinding.ActivityAdminDashboardBinding
import com.example.freelancer.models.Complaint
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

/**
 * AdminDashboardActivity - Modern professional admin panel for managing complaints
 * Features:
 * - View all complaints from all users
 * - Update complaint status with dropdown selector
 * - Add admin remarks
 * - Save updatedAt timestamp
 * - Modern Material Design 3 UI
 * - Pull-to-refresh functionality
 * - Logout functionality
 */
class AdminDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminDashboardBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adminComplaintsAdapter: AdminComplaintsAdapter
    private val complaintsList = mutableListOf<Complaint>()
    // Source-of-truth list from Firestore; complaintsList is the search-filtered view
    private val fullComplaintsList = mutableListOf<Complaint>()
    private var currentSearchQuery: String = ""
    private var currentFilter: String = "All"
    private val filterStatusMap = mapOf(
        "All" to null,
        "Pending" to "Pending",
        "In Progress" to "In Progress",
        "Resolved" to "Resolved",
        "Rejected" to "Rejected"
    )
    private var currentQueryTimestamp: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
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
        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        setupFilterChips()
        setupSearch()
        setupLogoutButton()

        // Load stats and complaints
        loadStats()
        loadAllComplaints()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Admin Dashboard"
            subtitle = "Manage all complaints"
        }
    }

    private fun setupRecyclerView() {
        adminComplaintsAdapter = AdminComplaintsAdapter(complaintsList) {
            // Callback when complaint is updated successfully
            // Optionally reload complaints to reflect changes
        }
        
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@AdminDashboardActivity)
            adapter = adminComplaintsAdapter
        }
    }

    private fun setupFilterChips() {
        binding.filterChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val selectedChipId = checkedIds[0]
            val selectedChip = findViewById<com.google.android.material.chip.Chip>(selectedChipId)
            currentFilter = selectedChip?.text?.toString() ?: "All"
            loadComplaintsByFilter(currentFilter)
        }
    }

    private fun loadComplaintsByFilter(filter: String) {
        val queryTimestamp = System.currentTimeMillis()
        currentQueryTimestamp = queryTimestamp
        showLoading(true)
        val statusValue = filterStatusMap[filter]
        val query = if (statusValue == null) {
            firestore.collection("complaints")
                .orderBy("timestamp", Query.Direction.DESCENDING)
        } else {
            firestore.collection("complaints")
                .whereEqualTo("status", statusValue)
                .orderBy("timestamp", Query.Direction.DESCENDING)
        }
        executeQuery(query, queryTimestamp)
    }

    private fun executeQuery(query: Query, queryTimestamp: Long) {
        query.get()
            .addOnSuccessListener { documents ->
                if (queryTimestamp != currentQueryTimestamp) return@addOnSuccessListener
                fullComplaintsList.clear()
                for (document in documents) {
                    try {
                        val complaint = document.toObject(Complaint::class.java)
                        fullComplaintsList.add(complaint)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                applySearchFilter()
                showLoading(false)
            }
            .addOnFailureListener { exception ->
                if (queryTimestamp != currentQueryTimestamp) return@addOnFailureListener
                showLoading(false)
                handleFirestoreError(exception)
            }
    }

    private fun updateSubtitleForFilter() {
        val count = complaintsList.size
        supportActionBar?.subtitle = when (currentFilter) {
            "All" -> if (count == 1) "1 complaint to manage" else "$count complaints to manage"
            else -> if (count == 1) "1 $currentFilter complaint" else "$count $currentFilter complaints"
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            loadStats()
            loadComplaintsByFilter(currentFilter)
        }
    }

    private fun setupLogoutButton() {
        binding.logoutButton.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                currentSearchQuery = s?.toString()?.trim() ?: ""
                applySearchFilter()
            }
        })
    }

    private fun applySearchFilter() {
        val query = currentSearchQuery.lowercase()
        complaintsList.clear()
        if (query.isEmpty()) {
            complaintsList.addAll(fullComplaintsList)
        } else {
            fullComplaintsList.filterTo(complaintsList) { complaint ->
                complaint.title.lowercase().contains(query) ||
                complaint.description.lowercase().contains(query)
            }
        }
        adminComplaintsAdapter.notifyDataSetChanged()
        updateEmptyState()
        updateSubtitleForFilter()
    }

    private fun loadStats() {
        firestore.collection("complaints").get()
            .addOnSuccessListener { documents ->
                var total = 0
                var pending = 0
                var inProgress = 0
                var resolved = 0
                var rejected = 0
                var todayCount = 0
                var weekCount = 0
                var activeCount = 0

                val now = System.currentTimeMillis()
                val startOfToday = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val sevenDaysAgo = now - TimeUnit.DAYS.toMillis(7)

                for (doc in documents) {
                    total++
                    val status = doc.getString("status") ?: ""
                    when (status) {
                        "Pending"     -> { pending++;    activeCount++ }
                        "In Progress" -> { inProgress++; activeCount++ }
                        "Resolved"    -> resolved++
                        "Rejected"    -> rejected++
                    }
                    val ts: Long = try {
                        when (val raw = doc.get("timestamp")) {
                            is com.google.firebase.Timestamp -> raw.toDate().time
                            is Date -> raw.time
                            is Long -> raw
                            else -> -1L
                        }
                    } catch (e: Exception) { -1L }
                    if (ts >= startOfToday) todayCount++
                    if (ts >= sevenDaysAgo) weekCount++
                }

                binding.textTotalCount.text      = total.toString()
                binding.textPendingCount.text    = pending.toString()
                binding.textInProgressCount.text = inProgress.toString()
                binding.textResolvedCount.text   = resolved.toString()
                binding.textRejectedCount.text   = rejected.toString()
                binding.textTodayCount.text      = todayCount.toString()
                binding.textWeekCount.text       = weekCount.toString()
                binding.textActiveCount.text     = activeCount.toString()
            }
    }

    private fun loadAllComplaints() {
        loadComplaintsByFilter("All")
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
            binding.swipeRefresh.isRefreshing = false
        } else {
            binding.progressBar.visibility = View.GONE
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun updateEmptyState() {
        if (complaintsList.isEmpty()) {
            binding.emptyStateText.visibility = View.VISIBLE
            binding.emptyStateText.text = when (currentFilter) {
                "All" -> "No complaints to manage"
                else -> "No $currentFilter complaints"
            }
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.emptyStateText.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
        }
    }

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
        // Do NOT clear complaintsList or call updateEmptyState() - preserve previous state
    }

    private fun showLogoutConfirmation() {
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

    private fun performLogout() {
        try {
            auth.signOut()
            Toast.makeText(this, R.string.success_logout, Toast.LENGTH_SHORT).show()
            navigateToLogin()
        } catch (e: Exception) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        loadComplaintsByFilter(currentFilter)
    }
}
