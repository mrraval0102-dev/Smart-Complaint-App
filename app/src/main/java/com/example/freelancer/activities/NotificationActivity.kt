package com.example.freelancer.activities

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.freelancer.R
import com.example.freelancer.adapters.NotificationItem
import com.example.freelancer.adapters.NotificationsAdapter
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class NotificationActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private val notificationsList = mutableListOf<NotificationItem>()
    private lateinit var adapter: NotificationsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.rootView.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        adapter = NotificationsAdapter(notificationsList) { item -> markAsRead(item) }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadNotifications()
    }

    private fun loadNotifications() {
        val uid = auth.currentUser?.uid ?: return
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val emptyState = findViewById<TextView>(R.id.emptyStateText)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        emptyState.visibility = View.GONE

        firestore.collection("notifications")
            .whereEqualTo("userId", uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                progressBar.visibility = View.GONE
                notificationsList.clear()
                for (doc in documents) {
                    notificationsList.add(
                        NotificationItem(
                            id = doc.id,
                            message = doc.getString("message") ?: "",
                            timestamp = doc.getTimestamp("timestamp"),
                            isRead = doc.getBoolean("isRead") ?: true
                        )
                    )
                }
                adapter.notifyDataSetChanged()
                if (notificationsList.isEmpty()) {
                    emptyState.visibility = View.VISIBLE
                } else {
                    recyclerView.visibility = View.VISIBLE
                    // Collect unread doc IDs
                    val unreadIds = documents.documents
                        .filter { it.getBoolean("isRead") == false }
                        .map { it.id }
                    // Update in-memory list immediately so UI shows all as read
                    if (unreadIds.isNotEmpty()) {
                        val unreadSet = unreadIds.toHashSet()
                        for (i in notificationsList.indices) {
                            if (notificationsList[i].id in unreadSet) {
                                notificationsList[i] = notificationsList[i].copy(isRead = true)
                            }
                        }
                        adapter.notifyDataSetChanged()
                        // Persist to Firestore silently in background
                        markAllUnreadAsRead(unreadIds)
                    }
                }
            }
            .addOnFailureListener {
                progressBar.visibility = View.GONE
                emptyState.visibility = View.VISIBLE
                Toast.makeText(this, getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
            }
    }

    private fun markAllUnreadAsRead(ids: List<String>) {
        if (ids.isEmpty()) return
        val batch = firestore.batch()
        ids.forEach { id ->
            batch.update(firestore.collection("notifications").document(id), "isRead", true)
        }
        batch.commit() // fire-and-forget; non-critical
    }

    private fun markAsRead(item: NotificationItem) {
        if (item.isRead) return
        firestore.collection("notifications").document(item.id)
            .update("isRead", true)
            .addOnSuccessListener {
                val idx = notificationsList.indexOfFirst { it.id == item.id }
                if (idx >= 0) {
                    notificationsList[idx] = item.copy(isRead = true)
                    adapter.notifyItemChanged(idx)
                }
            }
    }
}
