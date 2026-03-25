package com.example.freelancer.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.freelancer.R
import com.example.freelancer.databinding.ComplaintItemBinding
import com.example.freelancer.models.Complaint
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * RecyclerView adapter for displaying complaints list
 * Uses ViewBinding for type-safe view access
 * Loads images with Glide for efficient caching
 */
class ComplaintsAdapter(
    private val complaints: List<Complaint>,
    private val onItemClick: (Complaint) -> Unit
) : RecyclerView.Adapter<ComplaintsAdapter.ViewHolder>() {

    /**
     * ViewHolder with ViewBinding for complaint_item.xml
     */
    class ViewHolder(val binding: ComplaintItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ComplaintItemBinding.inflate(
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
            
            // Display status with chip styling
            statusText.text = complaint.status
            statusText.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                getStatusColor(complaint.status)
            )
            
            // Format and display timestamp
            timestampText.text = formatTimestamp(complaint.timestamp)
            
            // Load complaint thumbnail using Glide
            Glide.with(root.context)
                .load(complaint.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .centerCrop()
                .into(complaintImage)
            
            // Set item click listener
            root.setOnClickListener {
                onItemClick(complaint)
            }
        }
    }

    override fun getItemCount(): Int = complaints.size

    /**
     * Get color based on complaint status
     * Returns appropriate color for each status type
     */
    private fun getStatusColor(status: String): Int {
        return when (status) {
            "Pending" -> Color.parseColor("#FFA500") // Orange
            "In Progress" -> Color.parseColor("#2196F3") // Blue
            "Resolved" -> Color.parseColor("#4CAF50") // Green
            "Rejected" -> Color.parseColor("#F44336") // Red
            else -> Color.parseColor("#9E9E9E") // Gray for unknown status
        }
    }

    /**
     * Format Firebase Timestamp to human-readable relative time
     * Examples: "Just now", "5 minutes ago", "2 hours ago", "3 days ago"
     */
    private fun formatTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) return "Unknown"
        
        val now = System.currentTimeMillis()
        val time = timestamp.toDate().time
        val diff = now - time
        
        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
            diff < TimeUnit.HOURS.toMillis(1) -> {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
                "$minutes ${if (minutes == 1L) "minute" else "minutes"} ago"
            }
            diff < TimeUnit.DAYS.toMillis(1) -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                "$hours ${if (hours == 1L) "hour" else "hours"} ago"
            }
            diff < TimeUnit.DAYS.toMillis(7) -> {
                val days = TimeUnit.MILLISECONDS.toDays(diff)
                "$days ${if (days == 1L) "day" else "days"} ago"
            }
            else -> {
                // For older dates, show formatted date
                val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                dateFormat.format(Date(time))
            }
        }
    }
}
