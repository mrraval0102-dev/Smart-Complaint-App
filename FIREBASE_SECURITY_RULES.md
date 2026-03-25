# Firebase Firestore Security Rules

This document contains the security rules for the Smart Complaint App Firestore database.

## How to Apply These Rules

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Navigate to **Firestore Database** → **Rules**
4. Copy and paste the rules below
5. Click **Publish**

## Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper function to check if user is authenticated
    function isAuthenticated() {
      return request.auth != null;
    }
    
    // Helper function to check if user owns the resource
    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }
    
    // Users collection rules
    match /users/{userId} {
      // Allow users to read their own profile
      allow read: if isOwner(userId);
      
      // Allow users to create their own profile during registration
      allow create: if isOwner(userId) && 
                      request.resource.data.keys().hasAll(['name', 'email', 'role']) &&
                      request.resource.data.role == 'user';
      
      // Allow users to update their own profile
      allow update: if isOwner(userId);
      
      // Prevent deletion of user profiles
      allow delete: if false;
    }
    
    // Complaints collection rules
    match /complaints/{complaintId} {
      // Allow all authenticated users to read all complaints
      allow read: if isAuthenticated();
      
      // Allow authenticated users to create complaints
      allow create: if isAuthenticated() &&
                      request.resource.data.userId == request.auth.uid &&
                      request.resource.data.keys().hasAll(['userId', 'title', 'description', 'imageUrl', 'status', 'timestamp']) &&
                      request.resource.data.status == 'Pending';
      
      // Allow users to update only their own complaints
      allow update: if isOwner(resource.data.userId);
      
      // Allow users to delete only their own complaints
      allow delete: if isOwner(resource.data.userId);
    }
  }
}
```

## Rule Explanation

### Users Collection

- **Read**: Users can only read their own profile data
- **Create**: Users can create their own profile with required fields (name, email, role)
- **Update**: Users can update their own profile
- **Delete**: Profile deletion is disabled for data integrity

### Complaints Collection

- **Read**: All authenticated users can view all complaints
- **Create**: Authenticated users can create complaints with:
  - userId matching their auth UID
  - Required fields: userId, title, description, imageUrl, status, timestamp
  - Initial status must be "Pending"
- **Update**: Users can only update their own complaints
- **Delete**: Users can only delete their own complaints

## Security Best Practices

✅ All operations require authentication
✅ Users can only modify their own data
✅ Data validation ensures required fields are present
✅ Initial complaint status is enforced as "Pending"
✅ User role is enforced as "user" during registration

## Testing Rules

After applying these rules, test them by:

1. Creating a user account
2. Submitting a complaint
3. Trying to access another user's profile (should fail)
4. Trying to modify another user's complaint (should fail)

## Production Considerations

For production deployment, consider:

- Adding admin roles for complaint management
- Implementing rate limiting
- Adding field-level validation
- Logging security events
- Regular security audits
