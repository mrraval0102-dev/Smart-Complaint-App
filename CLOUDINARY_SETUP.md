# Cloudinary Setup Instructions

This document explains how to configure Cloudinary credentials for the Smart Complaint App.

## Getting Your Cloudinary Credentials

1. Go to [Cloudinary Console](https://console.cloudinary.com/)
2. Sign up for a free account or log in to your existing account
3. From your dashboard, you'll find:
   - **Cloud Name**
   - **API Key**
   - **API Secret**

## Configuration

### Option 1: Direct Configuration (Development Only)

Open `C:\Users\krushna raval\AndroidStudioProjects\Freelancer\app\src\main\java\com\example\freelancer\config\CloudinaryConfig.kt` and replace the placeholder values:

```kotlin
const val CLOUD_NAME = "your_actual_cloud_name"
const val API_KEY = "your_actual_api_key"
const val API_SECRET = "your_actual_api_secret"
```

**⚠️ WARNING**: Do not commit actual credentials to version control!

### Option 2: Using local.properties (Recommended)

1. Add your credentials to `local.properties` (this file is already in .gitignore):

```properties
cloudinary.cloud_name=your_actual_cloud_name
cloudinary.api_key=your_actual_api_key
cloudinary.api_secret=your_actual_api_secret
```

2. Update `app/build.gradle.kts` to read from local.properties:

```kotlin
android {
    defaultConfig {
        // Load Cloudinary credentials from local.properties
        val properties = Properties()
        properties.load(project.rootProject.file("local.properties").inputStream())
        
        buildConfigField("String", "CLOUDINARY_CLOUD_NAME", "\"${properties.getProperty("cloudinary.cloud_name")}\"")
        buildConfigField("String", "CLOUDINARY_API_KEY", "\"${properties.getProperty("cloudinary.api_key")}\"")
        buildConfigField("String", "CLOUDINARY_API_SECRET", "\"${properties.getProperty("cloudinary.api_secret")}\"")
    }
    
    buildFeatures {
        buildConfig = true
    }
}
```

3. Update `CloudinaryConfig.kt` to use BuildConfig:

```kotlin
const val CLOUD_NAME = BuildConfig.CLOUDINARY_CLOUD_NAME
const val API_KEY = BuildConfig.CLOUDINARY_API_KEY
const val API_SECRET = BuildConfig.CLOUDINARY_API_SECRET
```

## Verification

The app includes a validation method to check if credentials are configured:

```kotlin
if (!CloudinaryConfig.isConfigured()) {
    // Show error message to configure Cloudinary
}
```

## Security Best Practices

- ✅ Never commit credentials to version control
- ✅ Use `local.properties` for local development
- ✅ Use environment variables or secure backend for production
- ✅ Add `local.properties` to `.gitignore`
- ✅ Consider using Android's EncryptedSharedPreferences for runtime storage
