package com.example.freelancer.activities

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.freelancer.R
import com.example.freelancer.databinding.ActivityComplaintDetailBinding
import com.example.freelancer.models.Complaint
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class ComplaintDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_COMPLAINT = "complaint"
        const val EXTRA_IS_ADMIN  = "is_admin"
    }

    private lateinit var binding: ActivityComplaintDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Complaint Details"
        }

        val complaint = intent.getParcelableExtra<Complaint>(EXTRA_COMPLAINT)
        val isAdmin   = intent.getBooleanExtra(EXTRA_IS_ADMIN, false)

        if (complaint == null) {
            Toast.makeText(this, getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        bindComplaint(complaint, isAdmin)
    }

    private fun bindComplaint(complaint: Complaint, isAdmin: Boolean) {
        binding.apply {
            // Title
            titleText.text = complaint.title

            // Status chip
            statusText.text = complaint.status
            statusText.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                getStatusColor(complaint.status)
            )

            // Created timestamp
            timestampText.text = formatTimestamp(complaint.timestamp)

            // Description
            descriptionText.text = complaint.description

            // Image
            Glide.with(this@ComplaintDetailActivity)
                .load(complaint.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .centerCrop()
                .into(complaintImage)

            complaintImage.setOnClickListener {
                if (complaint.imageUrl.isNotBlank()) {
                    startActivity(
                        Intent(this@ComplaintDetailActivity, ImagePreviewActivity::class.java)
                            .putExtra(ImagePreviewActivity.EXTRA_IMAGE_URL, complaint.imageUrl)
                    )
                }
            }

            // Admin remark — always show card; fallback text when empty
            remarkCard.visibility = View.VISIBLE
            adminRemarkText.text = complaint.adminRemark
                .takeIf { it.isNotBlank() }
                ?: "No admin remark yet"

            // Complaint ID (always visible)
            complaintIdText.text = complaint.complaintId.ifBlank { "—" }

            // User ID row — admin only
            if (isAdmin) {
                userIdLabel.visibility = View.VISIBLE
                userIdText.visibility  = View.VISIBLE
                userIdText.text        = complaint.userId.ifBlank { "—" }
            } else {
                userIdLabel.visibility = View.GONE
                userIdText.visibility  = View.GONE
            }

            // Last updated — show only when updatedAt is present
            if (complaint.updatedAt != null) {
                updatedAtLabel.visibility = View.VISIBLE
                updatedAtText.visibility  = View.VISIBLE
                updatedAtText.text        = formatTimestamp(complaint.updatedAt)
            } else {
                updatedAtLabel.visibility = View.GONE
                updatedAtText.visibility  = View.GONE
            }
        }
    }

    private fun getStatusColor(status: String): Int {
        return when (status) {
            "Pending"     -> android.graphics.Color.parseColor("#FF9800")
            "In Progress" -> android.graphics.Color.parseColor("#2196F3")
            "Resolved"    -> android.graphics.Color.parseColor("#4CAF50")
            "Rejected"    -> android.graphics.Color.parseColor("#F44336")
            else          -> android.graphics.Color.parseColor("#9E9E9E")
        }
    }

    private fun formatTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) return "Unknown"
        val now  = System.currentTimeMillis()
        val time = timestamp.toDate().time
        val diff = now - time
        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
            diff < TimeUnit.HOURS.toMillis(1)   -> {
                val m = TimeUnit.MILLISECONDS.toMinutes(diff)
                "$m ${if (m == 1L) "minute" else "minutes"} ago"
            }
            diff < TimeUnit.DAYS.toMillis(1)    -> {
                val h = TimeUnit.MILLISECONDS.toHours(diff)
                "$h ${if (h == 1L) "hour" else "hours"} ago"
            }
            diff < TimeUnit.DAYS.toMillis(7)    -> {
                val d = TimeUnit.MILLISECONDS.toDays(diff)
                "$d ${if (d == 1L) "day" else "days"} ago"
            }
            else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(time))
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}
