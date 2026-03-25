package com.example.freelancer.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.freelancer.R
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

data class NotificationItem(
    val id: String,
    val message: String,
    val timestamp: Timestamp?,
    val isRead: Boolean
)

class NotificationsAdapter(
    private val items: List<NotificationItem>,
    private val onTap: (NotificationItem) -> Unit
) : RecyclerView.Adapter<NotificationsAdapter.ViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault())

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val unreadDot: View = view.findViewById(R.id.unreadDot)
        val messageText: TextView = view.findViewById(R.id.messageText)
        val timestampText: TextView = view.findViewById(R.id.timestampText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.messageText.text = item.message
        holder.timestampText.text = item.timestamp?.toDate()
            ?.let { dateFormat.format(it) } ?: ""
        holder.unreadDot.visibility = if (item.isRead) View.GONE else View.VISIBLE
        holder.itemView.setOnClickListener { onTap(item) }
    }

    override fun getItemCount() = items.size
}
