package com.example.freelancer.config


import com.example.freelancer.BuildConfig

/**
 * Cloudinary configuration constants
 * 
 * Credentials are loaded from local.properties via BuildConfig
 * This keeps sensitive data out of version control
 * 
 * See CLOUDINARY_SETUP.md for detailed setup instructions
 */
object CloudinaryConfig {
    
    // Cloudinary credentials loaded from BuildConfig (local.properties)
     const val CLOUD_NAME = BuildConfig.CLOUDINARY_CLOUD_NAME
     const val API_KEY = BuildConfig.CLOUDINARY_API_KEY
     const val API_SECRET = BuildConfig.CLOUDINARY_API_SECRET
    
    /**
     * Get Cloudinary configuration as a map
     * @return Map containing cloud_name, api_key, and api_secret
     */
    fun getConfig(): Map<String, String> {
        return mapOf(
            "cloud_name" to CLOUD_NAME,
            "api_key" to API_KEY,
            "api_secret" to API_SECRET
        )
    }
    
    /**
     * Check if Cloudinary credentials are configured
     * @return true if credentials are set, false if still using placeholders, empty, or null strings
     */
    fun isConfigured(): Boolean {
        val invalidValues = setOf("your_cloud_name", "your_api_key", "your_api_secret", "null", "")
        
        return CLOUD_NAME.trim() !in invalidValues && 
               API_KEY.trim() !in invalidValues && 
               API_SECRET.trim() !in invalidValues
    }
}
