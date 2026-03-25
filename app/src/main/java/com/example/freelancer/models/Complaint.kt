package com.example.freelancer.models

import android.os.Parcelable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import kotlinx.parcelize.Parcelize

@Parcelize
data class Complaint(
    @DocumentId
    val complaintId: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val status: String = "Pending",
    val timestamp: Timestamp? = null,
    val adminRemark: String = "",
    val updatedAt: Timestamp? = null
) : Parcelable {

    fun toMap(): HashMap<String, Any?> {
        return hashMapOf(
            "userId" to userId,
            "title" to title,
            "description" to description,
            "imageUrl" to imageUrl,
            "status" to status,
            "timestamp" to (timestamp ?: Timestamp.now()),
            "adminRemark" to adminRemark,
            "updatedAt" to (updatedAt ?: Timestamp.now())
        )
    }
}