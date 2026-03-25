# Design Document: Smart Complaint App

## Overview

The Smart Complaint App is a native Android application built with Kotlin that implements a complete complaint management system. The architecture follows Android best practices with clear separation between UI, business logic, and data layers. The app uses Firebase services for authentication and data storage, Cloudinary for image management, and Material Design 3 for a modern, consistent user interface.

The application consists of six main screens (Splash, Login, Register, Home, Add Complaint, Complaint Detail, Profile) connected through a navigation graph. All screens use ViewBinding for type-safe view access, and the app implements comprehensive error handling to ensure zero crashes under any condition.

## Architecture

### High-Level Architecture

The app follows a layered architecture pattern:

```
┌─────────────────────────────────────┐
│         Presentation Layer          │
│  (Activities, Fragments, ViewBinding)│
└─────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────┐
│         Business Logic Layer        │
│    (Validation, Data Transformation) │
└─────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────┐
│           Data Layer                │
│  (Firebase, Cloudinary, Repositories)│
└─────────────────────────────────────┘
```

### Technology Stack

- **Language**: Kotlin
- **UI Framework**: Android SDK with Material Design 3
- **View Binding**: ViewBinding (no findViewById)
- **Authentication**: Firebase Authentication (Email/Password)
- **Database**: Firebase Firestore
- **Image Storage**: Cloudinary
- **Image Loading**: Glide
- **Async Operations**: Kotlin Coroutines
- **Navigation**: Android Navigation Component

### Screen Flow

```mermaid
graph TD
    A[Splash Screen] -->|Authenticated| B[Home Screen]
    A -->|Not Authenticated| C[Login Screen]
    C -->|Register| D[Register Screen]
    D -->|Success| B
    C -->|Success| B
    B -->|Bottom Nav| E[Add Complaint Screen]
    B -->|Bottom Nav| F[Profile Screen]
    B -->|Item Click| G[Complaint Detail Screen]
    E -->|Submit Success| B
    F -->|Logout| C
```

## Components and Interfaces

### 1. Splash Screen (SplashActivity)

**Purpose**: Initial entry point that checks authentication status and routes users appropriately.

**UI Components**:
- App logo (ImageView)
- App name (TextView)
- Progress indicator (ProgressBar)

**Logic**:
```kotlin
class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    private lateinit var auth: FirebaseAuth
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialize ViewBinding
        // Initialize Firebase Auth
        // Delay 2 seconds
        // Check auth.currentUser
        // Navigate to Home or Login
    }
    
    private fun checkAuthStatus() {
        // If currentUser != null -> Home
        // Else -> Login
    }
}
```

**Navigation**:
- If authenticated → HomeActivity
- If not authenticated → LoginActivity

### 2. Login Screen (LoginActivity)

**Purpose**: Authenticate existing users with email and password.

**UI Components**:
- Email input (TextInputEditText with TextInputLayout)
- Password input (TextInputEditText with TextInputLayout)
- Login button (MaterialButton)
- Register link (TextView)
- Progress indicator (ProgressBar)

**Validation Rules**:
- Email: Must not be empty, must match email pattern
- Password: Must not be empty, minimum 6 characters

**Logic**:
```kotlin
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    
    private fun validateInputs(): Boolean {
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()
        
        // Validate email format
        // Validate password length
        // Return true if all valid
    }
    
    private fun loginUser() {
        if (!validateInputs()) return
        
        // Show progress
        // auth.signInWithEmailAndPassword()
        // On success: navigate to Home
        // On failure: show error message
        // Hide progress
    }
}
```

**Error Handling**:
- Empty fields → Display validation error on field
- Invalid email format → "Invalid email format"
- Wrong credentials → "Invalid email or password"
- Network error → "Network error. Please check your connection"
- Other Firebase errors → Display Firebase error message

### 3. Register Screen (RegisterActivity)

**Purpose**: Create new user accounts with name, email, and password.

**UI Components**:
- Name input (TextInputEditText with TextInputLayout)
- Email input (TextInputEditText with TextInputLayout)
- Password input (TextInputEditText with TextInputLayout)
- Register button (MaterialButton)
- Login link (TextView)
- Progress indicator (ProgressBar)

**Validation Rules**:
- Name: Must not be empty
- Email: Must not be empty, must match email pattern
- Password: Must not be empty, minimum 6 characters

**Logic**:
```kotlin
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    
    private fun validateInputs(): Boolean {
        // Validate name, email, password
        // Return true if all valid
    }
    
    private fun registerUser() {
        if (!validateInputs()) return
        
        val name = binding.nameInput.text.toString().trim()
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()
        
        // Show progress
        // auth.createUserWithEmailAndPassword()
        // On success: create user document in Firestore
        // On success: navigate to Home
        // On failure: show error message
        // Hide progress
    }
    
    private fun createUserDocument(userId: String, name: String, email: String) {
        val user = hashMapOf(
            "name" to name,
            "email" to email,
            "role" to "user"
        )
        
        firestore.collection("users")
            .document(userId)
            .set(user)
    }
}
```

**Error Handling**:
- Empty fields → Display validation error on field
- Invalid email format → "Invalid email format"
- Email already exists → "Email already in use"
- Weak password → "Password should be at least 6 characters"
- Network error → "Network error. Please check your connection"
- Firestore write failure → "Failed to create user profile"

### 4. Home Screen (HomeActivity)

**Purpose**: Display list of all complaints with bottom navigation.

**UI Components**:
- RecyclerView for complaints list
- SwipeRefreshLayout for pull-to-refresh
- BottomNavigationView (Home, Add Complaint, Profile)
- Empty state view (TextView with icon)
- Progress indicator (ProgressBar)

**RecyclerView Item Layout** (complaint_item.xml):
- CardView container with rounded corners and elevation
- ImageView for complaint thumbnail (using Glide)
- TextView for complaint title
- TextView for complaint status with colored background
- TextView for timestamp

**Logic**:
```kotlin
class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var complaintsAdapter: ComplaintsAdapter
    private val complaintsList = mutableListOf<Complaint>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialize ViewBinding
        // Setup RecyclerView
        // Setup BottomNavigation
        // Setup SwipeRefresh
        // Load complaints
    }
    
    private fun setupRecyclerView() {
        complaintsAdapter = ComplaintsAdapter(complaintsList) { complaint ->
            navigateToDetail(complaint)
        }
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = complaintsAdapter
        }
    }
    
    private fun loadComplaints() {
        // Show progress
        firestore.collection("complaints")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                complaintsList.clear()
                for (doc in documents) {
                    val complaint = doc.toObject(Complaint::class.java)
                    complaintsList.add(complaint)
                }
                complaintsAdapter.notifyDataSetChanged()
                // Hide progress
                // Show/hide empty state
            }
            .addOnFailureListener { e ->
                // Hide progress
                // Show error message
            }
    }
    
    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_add -> {
                    startActivity(Intent(this, AddComplaintActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }
}
```

**ComplaintsAdapter**:
```kotlin
class ComplaintsAdapter(
    private val complaints: List<Complaint>,
    private val onItemClick: (Complaint) -> Unit
) : RecyclerView.Adapter<ComplaintsAdapter.ViewHolder>() {
    
    class ViewHolder(val binding: ComplaintItemBinding) : 
        RecyclerView.ViewHolder(binding.root)
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ComplaintItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val complaint = complaints[position]
        holder.binding.apply {
            titleText.text = complaint.title
            statusText.text = complaint.status
            
            // Load image with Glide
            Glide.with(root.context)
                .load(complaint.imageUrl)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.error_image)
                .into(imageView)
            
            // Format timestamp
            timestampText.text = formatTimestamp(complaint.timestamp)
            
            // Set status color
            statusText.setBackgroundColor(getStatusColor(complaint.status))
            
            root.setOnClickListener { onItemClick(complaint) }
        }
    }
    
    override fun getItemCount() = complaints.size
}
```

### 5. Add Complaint Screen (AddComplaintActivity)

**Purpose**: Allow users to create new complaints with title, description, and image.

**UI Components**:
- Title input (TextInputEditText with TextInputLayout)
- Description input (TextInputEditText with TextInputLayout, multiline)
- Image preview (ImageView)
- Select image button (MaterialButton)
- Submit button (MaterialButton)
- Progress indicator (ProgressBar)

**Validation Rules**:
- Title: Must not be empty
- Description: Must not be empty
- Image: Must be selected

**Logic**:
```kotlin
class AddComplaintActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddComplaintBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var selectedImageUri: Uri? = null
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.imagePreview.setImageURI(it)
            binding.imagePreview.visibility = View.VISIBLE
        }
    }
    
    private fun selectImage() {
        imagePickerLauncher.launch("image/*")
    }
    
    private fun validateInputs(): Boolean {
        val title = binding.titleInput.text.toString().trim()
        val description = binding.descriptionInput.text.toString().trim()
        
        // Validate title not empty
        // Validate description not empty
        // Validate image selected
        // Return true if all valid
    }
    
    private fun submitComplaint() {
        if (!validateInputs()) return
        
        // Show progress
        // Upload image to Cloudinary
        // On success: create complaint document
        // On success: navigate to Home
        // On failure: show error message
        // Hide progress
    }
    
    private fun uploadImageToCloudinary(imageUri: Uri, callback: (String?) -> Unit) {
        try {
            // Initialize Cloudinary
            val cloudinary = Cloudinary(mapOf(
                "cloud_name" to "YOUR_CLOUD_NAME",
                "api_key" to "YOUR_API_KEY",
                "api_secret" to "YOUR_API_SECRET"
            ))
            
            // Upload in background thread
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val uploadResult = cloudinary.uploader().upload(
                        imageUri.toString(),
                        ObjectUtils.emptyMap()
                    )
                    val imageUrl = uploadResult["secure_url"] as String
                    
                    withContext(Dispatchers.Main) {
                        callback(imageUrl)
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        callback(null)
                    }
                }
            }
        } catch (e: Exception) {
            callback(null)
        }
    }
    
    private fun createComplaintDocument(imageUrl: String) {
        val userId = auth.currentUser?.uid ?: return
        val title = binding.titleInput.text.toString().trim()
        val description = binding.descriptionInput.text.toString().trim()
        
        val complaint = hashMapOf(
            "userId" to userId,
            "title" to title,
            "description" to description,
            "imageUrl" to imageUrl,
            "status" to "Pending",
            "timestamp" to FieldValue.serverTimestamp()
        )
        
        firestore.collection("complaints")
            .add(complaint)
            .addOnSuccessListener {
                // Hide progress
                // Show success message
                // Navigate to Home
            }
            .addOnFailureListener { e ->
                // Hide progress
                // Show error message
            }
    }
}
```

**Error Handling**:
- Empty fields → Display validation error on field
- No image selected → "Please select an image"
- Image upload failure → "Failed to upload image. Please try again"
- Complaint creation failure → "Failed to submit complaint. Please try again"
- Network error → "Network error. Please check your connection"

### 6. Complaint Detail Screen (ComplaintDetailActivity)

**Purpose**: Display full details of a selected complaint.

**UI Components**:
- Full-size image (ImageView with zoom support)
- Title (TextView)
- Description (TextView)
- Status badge (TextView with colored background)
- Timestamp (TextView)
- Back button (Toolbar)

**Logic**:
```kotlin
class ComplaintDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityComplaintDetailBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialize ViewBinding
        // Get complaint data from intent
        // Display complaint details
        // Setup toolbar
    }
    
    private fun displayComplaint(complaint: Complaint) {
        binding.apply {
            titleText.text = complaint.title
            descriptionText.text = complaint.description
            statusText.text = complaint.status
            timestampText.text = formatTimestamp(complaint.timestamp)
            
            // Set status color
            statusText.setBackgroundColor(getStatusColor(complaint.status))
            
            // Load full-size image with Glide
            Glide.with(this@ComplaintDetailActivity)
                .load(complaint.imageUrl)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.error_image)
                .into(imageView)
            
            // Enable zoom on image
            imageView.setOnClickListener {
                // Show full-screen image with zoom
            }
        }
    }
}
```

### 7. Profile Screen (ProfileActivity)

**Purpose**: Display user information and provide logout functionality.

**UI Components**:
- User avatar (ImageView with default icon)
- Name (TextView)
- Email (TextView)
- Logout button (MaterialButton)
- Progress indicator (ProgressBar)

**Logic**:
```kotlin
class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialize ViewBinding
        // Load user profile
        // Setup logout button
    }
    
    private fun loadUserProfile() {
        val userId = auth.currentUser?.uid ?: return
        
        // Show progress
        firestore.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val name = document.getString("name")
                    val email = document.getString("email")
                    
                    binding.nameText.text = name
                    binding.emailText.text = email
                }
                // Hide progress
            }
            .addOnFailureListener { e ->
                // Hide progress
                // Show error message
            }
    }
    
    private fun logout() {
        // Show confirmation dialog
        // On confirm:
        auth.signOut()
        // Clear any cached data
        // Navigate to Login
        // Finish all activities
    }
}
```

## Data Models

### User Model

```kotlin
data class User(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "user"
)
```

**Firestore Structure**:
```
users (collection)
  └── {userId} (document)
        ├── name: String
        ├── email: String
        └── role: String
```

### Complaint Model

```kotlin
data class Complaint(
    val complaintId: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val status: String = "Pending",
    val timestamp: Timestamp? = null
)
```

**Firestore Structure**:
```
complaints (collection)
  └── {complaintId} (document)
        ├── userId: String
        ├── title: String
        ├── description: String
        ├── imageUrl: String
        ├── status: String
        └── timestamp: Timestamp
```

### Status Values

The complaint status field can have the following values:
- "Pending" (default)
- "In Progress"
- "Resolved"
- "Rejected"

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

