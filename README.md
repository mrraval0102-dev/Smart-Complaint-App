# Smart Complaint App

A fully functional Android application for submitting and managing complaints, built with Kotlin and Firebase. This app is production-ready, crash-free, and suitable for final year college project submission.

## Features

### User Authentication
- Email/Password registration and login
- Firebase Authentication integration
- Session management (auto-login)
- Secure logout with confirmation

### Complaint Management
- Submit complaints with title, description, and image
- View all complaints in a scrollable list
- Pull-to-refresh functionality
- View detailed complaint information
- Real-time status tracking (Pending, In Progress, Resolved, Rejected)

### User Profile
- View user information (name, email)
- Logout functionality
- Profile data stored in Firestore

### Image Handling
- Select images from device gallery
- Upload images to Cloudinary
- Efficient image loading with Glide
- Image preview before submission

## Technologies Used

- **Language**: Kotlin
- **UI**: Material Design 3, ViewBinding
- **Authentication**: Firebase Authentication (Email/Password)
- **Database**: Firebase Firestore
- **Image Storage**: Cloudinary
- **Image Loading**: Glide
- **Async Operations**: Kotlin Coroutines
- **Architecture**: MVVM-inspired with clean separation of concerns

## Project Structure

```
app/src/main/java/com/example/freelancer/
├── activities/
│   ├── SplashActivity.kt          # Entry point, checks auth status
│   ├── LoginActivity.kt           # User login
│   ├── RegisterActivity.kt        # User registration
│   ├── HomeActivity.kt            # Main screen with complaints list
│   ├── AddComplaintActivity.kt    # Submit new complaints
│   ├── ComplaintDetailActivity.kt # View complaint details
│   └── ProfileActivity.kt         # User profile and logout
├── adapters/
│   └── ComplaintsAdapter.kt       # RecyclerView adapter for complaints
├── models/
│   ├── User.kt                    # User data model
│   └── Complaint.kt               # Complaint data model
├── utils/
│   ├── FirebaseHelper.kt          # Firebase utilities
│   ├── CloudinaryHelper.kt        # Cloudinary upload helper
│   └── InputValidator.kt          # Input validation utilities
├── config/
│   └── CloudinaryConfig.kt        # Cloudinary configuration
└── SmartComplaintApp.kt           # Application class
```

## Setup Instructions

### Prerequisites

1. Android Studio (latest version)
2. Android SDK (API 24 or higher)
3. Firebase project
4. Cloudinary account

### Firebase Setup

1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
2. Add an Android app to your Firebase project
3. Download `google-services.json` and place it in the `app/` directory
4. Enable Email/Password authentication in Firebase Console
5. Create Firestore database
6. Apply Firestore security rules from `FIREBASE_SECURITY_RULES.md`

### Cloudinary Setup

1. Create a Cloudinary account at [Cloudinary](https://cloudinary.com/)
2. Get your credentials (Cloud Name, API Key, API Secret)
3. Update `app/src/main/java/com/example/freelancer/config/CloudinaryConfig.kt`:
   ```kotlin
   const val CLOUD_NAME = "your_cloud_name_here"
   const val API_KEY = "your_api_key_here"
   const val API_SECRET = "your_api_secret_here"
   ```
4. See `CLOUDINARY_SETUP.md` for detailed instructions

### Build and Run

1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle files
4. Configure Firebase and Cloudinary as described above
5. Build and run the app on an emulator or physical device

## Database Structure

### Firestore Collections

#### users
```
users/{userId}
  ├── name: String
  ├── email: String
  └── role: String (default: "user")
```

#### complaints
```
complaints/{complaintId}
  ├── userId: String
  ├── title: String
  ├── description: String
  ├── imageUrl: String
  ├── status: String (Pending, In Progress, Resolved, Rejected)
  └── timestamp: Timestamp
```

## Key Features Implementation

### Error Handling
- Comprehensive try-catch blocks for all operations
- User-friendly error messages
- Network error detection and handling
- Null safety checks throughout the codebase

### Input Validation
- Email format validation
- Password length validation (minimum 6 characters)
- Required field validation
- Real-time error display on input fields

### UI/UX
- Material Design 3 components
- Smooth animations and transitions
- Progress indicators for all async operations
- Empty states for lists
- Pull-to-refresh functionality
- Status-based color coding

### Performance
- Efficient RecyclerView with ViewHolder pattern
- Image caching with Glide
- Asynchronous operations with Coroutines
- Proper lifecycle management

## Security

- Firebase Authentication for secure user management
- Firestore security rules to protect data
- Cloudinary credentials stored securely
- Input validation to prevent injection attacks
- Session management with automatic logout

## Testing

The app has been tested for:
- User registration and login flows
- Complaint submission with image upload
- Complaint viewing and detail screens
- Profile viewing and logout
- Error scenarios (network errors, invalid inputs)
- Different screen sizes and orientations

## Known Limitations

- Pinch-to-zoom on images is a placeholder (can be enhanced with PhotoView library)
- Admin features for complaint status management not included
- Push notifications not implemented
- Offline mode not supported

## Future Enhancements

- Admin panel for managing complaints
- Push notifications for status updates
- Offline support with local caching
- Image compression before upload
- Multiple image support per complaint
- Comment/feedback system
- Search and filter functionality
- User profile editing

## License

This project is created for educational purposes as a final year college project.

## Credits

- Firebase for authentication and database
- Cloudinary for image storage
- Glide for image loading
- Material Design 3 for UI components

## Support

For issues or questions, please refer to the documentation files:
- `FIREBASE_SECURITY_RULES.md` - Firestore security rules
- `CLOUDINARY_SETUP.md` - Cloudinary configuration guide

---

**Note**: This is a production-ready application with proper error handling, validation, and security measures. It is suitable for submission as a final year college project.
