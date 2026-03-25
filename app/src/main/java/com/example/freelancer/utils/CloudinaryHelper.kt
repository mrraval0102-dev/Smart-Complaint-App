package com.example.freelancer.utils

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.freelancer.config.CloudinaryConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Helper class for Cloudinary image upload operations
 */
object CloudinaryHelper {
    
    private var isInitialized = false
    
    /**
     * Initialize Cloudinary MediaManager with credentials
     * Should be called once before using upload functions
     */
    fun initialize(context: Context) {
        if (!isInitialized && CloudinaryConfig.isConfigured()) {
            try {
                MediaManager.init(context, CloudinaryConfig.getConfig())
                isInitialized = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Upload image to Cloudinary
     * @param context Application context
     * @param imageUri URI of the image to upload
     * @return Cloudinary URL of uploaded image, or null if upload fails
     */
    suspend fun uploadImage(context: Context, imageUri: Uri): String? {
        // Ensure Cloudinary is initialized
        if (!isInitialized) {
            initialize(context)
        }
        
        if (!CloudinaryConfig.isConfigured()) {
            return null
        }
        
        return suspendCancellableCoroutine { continuation ->
            try {
                MediaManager.get().upload(imageUri)
                    .callback(object : UploadCallback {
                        override fun onStart(requestId: String) {
                            // Upload started
                        }
                        
                        override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                            // Upload progress
                        }
                        
                        override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                            val imageUrl = resultData["secure_url"] as? String
                            if (continuation.isActive) {
                                continuation.resume(imageUrl)
                            }
                        }
                        
                        override fun onError(requestId: String, error: ErrorInfo) {
                            if (continuation.isActive) {
                                continuation.resume(null)
                            }
                        }
                        
                        override fun onReschedule(requestId: String, error: ErrorInfo) {
                            if (continuation.isActive) {
                                continuation.resume(null)
                            }
                        }
                    })
                    .dispatch()
            } catch (e: Exception) {
                e.printStackTrace()
                if (continuation.isActive) {
                    continuation.resume(null)
                }
            }
        }
    }
    
    /**
     * Check if Cloudinary is properly configured
     */
    fun isConfigured(): Boolean {
        return CloudinaryConfig.isConfigured()
    }
}
