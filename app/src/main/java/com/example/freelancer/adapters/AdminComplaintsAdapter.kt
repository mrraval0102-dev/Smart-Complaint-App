package com.example.freelancer.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.freelancer.R
import com.example.freelancer.databinding.AdminComplaintItemBinding
import com.example.freelancer.models.Complaint
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * RecyclerView adapter for admin complaint management
 * Displays complaints with admin controls for status updates and remarks
 */
class AdminComplaintsAdapter(
    private val complaints: List<Complaint>,
    private val onUpdateSuccess: () -> Unit
) : RecyclerView.Adapter<AdminComplaintsAdapter.ViewHolder>() {

    private val firestore = FirebaseFirestore.getInstance()
    private val statusOptions = listOf("Pending", "In Progress", "Resolved", "Rejected")

    class ViewHolder(val binding: AdminComplaintItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AdminComplaintItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val complaint = complaints[position]
        
        holder.binding.apply {
            // Display title
            titleText.text = complaint.title
            
            // Display description
            descriptionText.text = complaint.description
            
            // Display user email/ID
            fetchUserEmail(complaint.userId) { email ->
                userEmailText.text = email ?: complaint.userId
            }
            
            // Display current status with chip styling
            currentStatusChip.text = complaint.status
            currentStatusChip.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                getStatusColor(complaint.status)
            )
            
            // Load complaint image using Glide
            Glide.with(root.context)
                .load(complaint.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .centerCrop()
                .into(complaintImage)

            // Tap card title → complaint detail (admin view)
            titleText.setOnClickListener {
                root.context.startActivity(
                    android.content.Intent(
                        root.context,
                        com.example.freelancer.activities.ComplaintDetailActivity::class.java
                    ).apply {
                        putExtra(com.example.freelancer.activities.ComplaintDetailActivity.EXTRA_COMPLAINT, complaint)
                        putExtra(com.example.freelancer.activities.ComplaintDetailActivity.EXTRA_IS_ADMIN, true)
                    }
                )
            }

            // Tap image → full-screen preview
            complaintImage.setOnClickListener {
                if (!complaint.imageUrl.isNullOrBlank()) {
                    val intent = android.content.Intent(
                        root.context,
                        com.example.freelancer.activities.ImagePreviewActivity::class.java
                    ).apply {
                        putExtra(
                            com.example.freelancer.activities.ImagePreviewActivity.EXTRA_IMAGE_URL,
                            complaint.imageUrl
                        )
                    }
                    root.context.startActivity(intent)
                }
            }
            
            // Setup status dropdown
            setupStatusDropdown(holder, complaint)
            
            // Setup update button
            updateButton.setOnClickListener {
                val selectedStatus = statusDropdown.text.toString()
                val remark = remarkInput.text.toString()
                
                if (selectedStatus.isNotEmpty()) {
                    updateComplaint(holder, complaint, selectedStatus, remark)
                }
            }
        }
    }

    private fun setupStatusDropdown(holder: ViewHolder, complaint: Complaint) {
        val adapter = ArrayAdapter(
            holder.binding.root.context,
            android.R.layout.simple_dropdown_item_1line,
            statusOptions
        )
        
        holder.binding.statusDropdown.apply {
            setAdapter(adapter)
            setText(complaint.status, false)
        }
    }

    private fun updateComplaint(
        holder: ViewHolder,
        complaint: Complaint,
        newStatus: String,
        remark: String
    ) {
        holder.binding.apply {
            // Show loading
            progressBar.visibility = View.VISIBLE
            updateButton.isEnabled = false
            updateButton.text = ""
            
            // Find and update the complaint document
            firestore.collection("complaints")
                .whereEqualTo("userId", complaint.userId)
                .whereEqualTo("title", complaint.title)
                .whereEqualTo("timestamp", complaint.timestamp)
                .get()
                .addOnSuccessListener { documents ->
                    if (documents.isEmpty) {
                        hideLoading(holder)
                        android.widget.Toast.makeText(
                            root.context,
                            "Complaint not found",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                        return@addOnSuccessListener
                    }

                    val document = documents.documents[0]
                    val updates = hashMapOf<String, Any>(
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    
                    // Add remark if provided
                    if (remark.isNotEmpty()) {
                        updates["adminRemark"] = remark
                    }
                    
                    document.reference.update(updates)
                        .addOnSuccessListener {
                            hideLoading(holder)
                            
                            // Update UI
                            currentStatusChip.text = newStatus
                            currentStatusChip.chipBackgroundColor = 
                                android.content.res.ColorStateList.valueOf(getStatusColor(newStatus))
                            
                            // Clear remark input
                            remarkInput.text?.clear()
                            
                            android.widget.Toast.makeText(
                                root.context,
                                "Complaint updated successfully",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()

                            // Only notify when status actually changed
                            if (newStatus != complaint.status) {
                                createNotification(complaint.userId, document.id, newStatus)
                            }

                            // Notify success
                            onUpdateSuccess()
                        }
                        .addOnFailureListener { exception ->
                            hideLoading(holder)
                            android.widget.Toast.makeText(
                                root.context,
                                "Failed to update: ${exception.message}",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                }
                .addOnFailureListener { exception ->
                    hideLoading(holder)
                    android.widget.Toast.makeText(
                        root.context,
                        "Error finding complaint: ${exception.message}",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun hideLoading(holder: ViewHolder) {
        holder.binding.apply {
            progressBar.visibility = View.GONE
            updateButton.isEnabled = true
            updateButton.text = "Update Complaint"
        }
    }

    private fun fetchUserEmail(userId: String, callback: (String?) -> Unit) {
        firestore.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                val email = document.getString("email")
                callback(email)
            }
            .addOnFailureListener {
                callback(null)
            }
    }

    private fun getStatusColor(status: String): Int {
        return when (status) {
            "Pending" -> Color.parseColor("#FF9800") // Orange - Warning
            "In Progress" -> Color.parseColor("#2196F3") // Blue - Info
            "Resolved" -> Color.parseColor("#4CAF50") // Green - Success
            "Rejected" -> Color.parseColor("#F44336") // Red - Error
            else -> Color.parseColor("#9E9E9E") // Gray
        }
    }

    private fun createNotification(userId: String, complaintId: String, newStatus: String) {
        val message = when (newStatus) {
            "Resolved"    -> "Your complaint has been resolved."
            "Rejected"    -> "Your complaint has been rejected."
            "In Progress" -> "Your complaint is in progress."
            else          -> return // No notification for Pending or unknown statuses
        }
        val notification = hashMapOf(
            "userId"      to userId,
            "complaintId" to complaintId,
            "message"     to message,
            "timestamp"   to FieldValue.serverTimestamp(),
            "isRead"      to false
        )
        firestore.collection("notifications")
            .add(notification)
            .addOnFailureListener { /* non-critical — silently ignore */ }
    }

    override fun getItemCount(): Int = complaints.size
}
