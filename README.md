# Smart Complaint App

**An Android application for submitting, tracking, and managing complaints through a centralized digital platform.**

Smart Complaint App provides a structured way for users to report issues, attach supporting photographs, follow complaint progress, and receive in-app status notifications. Administrators can review submissions, search and filter complaints, update their status, and add remarks.

> **Project type:** Android application  
> **Primary language:** Kotlin  
> **UI:** XML layouts  
> **Backend services:** Firebase Authentication and Cloud Firestore  
> **Image hosting:** Cloudinary

---

## Table of contents

- [Overview](#overview)
- [Application screenshots](#application-screenshots)
- [Features](#features)
- [Complaint lifecycle](#complaint-lifecycle)
- [Technology stack](#technology-stack)
- [Application structure](#application-structure)
- [How the application works](#how-the-application-works)
- [Setup and installation](#setup-and-installation)
- [Firebase configuration](#firebase-configuration)
- [Cloudinary configuration](#cloudinary-configuration)
- [Firestore data structure](#firestore-data-structure)
- [Security notes](#security-notes)
- [Troubleshooting](#troubleshooting)
- [Future enhancements](#future-enhancements)
- [License](#license)

---

## Overview

Many organizations still receive complaints through informal conversations, paper forms, phone calls, or disconnected communication channels. This can make it difficult for users to follow the progress of an issue and for administrators to organize incoming reports.

Smart Complaint App addresses this problem with a mobile-first complaint management workflow:

1. A user creates an account and signs in.
2. The user submits a complaint with a title, description, and supporting image.
3. The complaint is saved in Cloud Firestore, while its image is uploaded to Cloudinary.
4. The user can view submitted complaints and their current statuses.
5. An administrator reviews complaints and updates their status.
6. When a supported status change occurs, an in-app notification is created for the complaint owner.

The application includes separate user and administrator experiences.

## Application screenshots

The screenshots below show the application's main user and administrator screens. They are stored in the repository's `images/` directory and use relative paths so they also display when the repository is viewed on GitHub.

<table>
  <tr>
    <td align="center" width="50%">
      <img src="images/login.jpeg" width="220" alt="Login screen"><br>
      <strong>Login</strong><br>
      <sub>Existing users sign in with their email and password.</sub>
    </td>
    <td align="center" width="50%">
      <img src="images/signup.jpeg" width="220" alt="Registration screen"><br>
      <strong>Registration</strong><br>
      <sub>New users create an account.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="images/complaint_detail.jpeg" width="220" alt="User complaint dashboard"><br>
      <strong>User Dashboard</strong><br>
      <sub>Users browse their submitted complaints and see their statuses.</sub>
    </td>
    <td align="center" width="50%">
      <img src="images/complaint.jpeg" width="220" alt="New complaint form"><br>
      <strong>Submit a Complaint</strong><br>
      <sub>Users enter a title and description and attach an image.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="images/notification.jpeg" width="220" alt="Notifications screen"><br>
      <strong>Notifications</strong><br>
      <sub>Users view complaint status update messages.</sub>
    </td>
    <td align="center" width="50%">
      <img src="images/profile.jpeg" width="220" alt="User profile and settings"><br>
      <strong>Profile and Settings</strong><br>
      <sub>Users view profile details and change the app theme.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="images/admin.jpeg" width="220" alt="Administrator dashboard"><br>
      <strong>Admin Dashboard</strong><br>
      <sub>Administrators view complaint statistics and manage submissions.</sub>
    </td>
    <td align="center" width="50%">
      <img src="images/admin_detail.jpeg" width="220" alt="Administrator complaint management"><br>
      <strong>Complaint Management</strong><br>
      <sub>Administrators review complaint details, change status, and add remarks.</sub>
    </td>
  </tr>
</table>

## Features

### User features

- **Account registration:** Create an account using a name, email address, and password.
- **Login:** Authenticate with Firebase Authentication.
- **Role-based navigation:** Users are directed to the user dashboard after their role is checked.
- **Complaint submission:** Submit a complaint with a title, description, and supporting image.
- **Image upload:** Upload complaint images to Cloudinary and save the resulting image URL with the complaint.
- **Complaint history:** View complaints submitted by the signed-in user.
- **Complaint details:** Open a complaint to inspect its information.
- **Status tracking:** See whether a complaint is Pending, In Progress, Resolved, or Rejected.
- **In-app notifications:** View messages created when an administrator changes a complaint to In Progress, Resolved, or Rejected.
- **Profile:** View the signed-in user's profile information.
- **Theme preferences:** Choose Light, Dark, or System Default theme.
- **Logout:** Sign out of the application.

### Administrator features

- **Administrator dashboard:** View total, pending, in-progress, resolved, and rejected complaint counts.
- **Activity summaries:** View today's submissions, submissions from the last seven days, and active cases.
- **Complaint list:** Review submitted complaints.
- **Search:** Search complaint titles and descriptions.
- **Status filters:** Filter complaints by All, Pending, In Progress, Resolved, or Rejected.
- **Complaint review:** View complaint descriptions, attached images, and submitter information.
- **Status updates:** Change a complaint's status.
- **Administrator remarks:** Add an optional remark when updating a complaint.
- **Notifications:** A status-change notification is created for the complaint owner for In Progress, Resolved, and Rejected changes.

## Complaint lifecycle

The application uses four complaint statuses:

| Status | Meaning |
|---|---|
| **Pending** | The complaint has been submitted and is awaiting review. |
| **In Progress** | The complaint is being handled. |
| **Resolved** | The reported issue has been marked as resolved. |
| **Rejected** | The complaint has been rejected by an administrator. |

Typical workflow:

```text
User submits complaint
        |
        v
     Pending
        |
        v
Administrator reviews complaint
        |
        +--------------------+
        |          |         |
        v          v         v
   In Progress  Resolved  Rejected
        |
        v
Administrator can update the status again if required
```

## Technology stack

| Technology | Use in the application |
|---|---|
| Kotlin | Android application logic |
| XML | Screen and component layouts |
| Android Studio | Development environment |
| AndroidX / AppCompat | Android compatibility and activity support |
| Material Components | UI components |
| ViewBinding | Type-safe access to XML views |
| Firebase Authentication | Email/password authentication |
| Cloud Firestore | User, complaint, and notification data |
| Cloudinary Android SDK | Complaint image uploads |
| Glide | Loading images from image URLs |
| Kotlin Coroutines | Suspending image upload workflow |
| RecyclerView | Complaint and notification lists |
| Gradle Kotlin DSL | Project build configuration |

### Main project configuration

The uploaded project currently specifies:

| Setting | Configured value |
|---|---|
| Application ID | `com.example.freelancer` |
| Namespace | `com.example.freelancer` |
| Minimum SDK | 26 (Android 8.0) |
| Compile SDK | 35 |
| Target SDK | 35 |
| Version name | `1.0` |
| Version code | `1` |
| Kotlin | `2.0.21` |
| Android Gradle Plugin | `8.13.2` |
| Gradle wrapper | `9.3.1` |
| Java/Kotlin bytecode target | 11 |

## Application structure

The project is organized by responsibility. The main application code is under `app/src/main/java/com/example/freelancer/`.

```text
Smart-Complaint-App/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/freelancer/
│   │       │   ├── activities/
│   │       │   │   ├── AddComplaintActivity.kt
│   │       │   │   ├── AdminDashboardActivity.kt
│   │       │   │   ├── ComplaintDetailActivity.kt
│   │       │   │   ├── HomeActivity.kt
│   │       │   │   ├── ImagePreviewActivity.kt
│   │       │   │   ├── LoginActivity.kt
│   │       │   │   ├── NotificationActivity.kt
│   │       │   │   ├── ProfileActivity.kt
│   │       │   │   ├── RegisterActivity.kt
│   │       │   │   └── SplashActivity.kt
│   │       │   ├── adapters/
│   │       │   ├── config/
│   │       │   ├── models/
│   │       │   ├── utils/
│   │       │   ├── MainActivity.kt
│   │       │   └── SmartComplaintApp.kt
│   │       ├── res/
│   │       │   ├── drawable/
│   │       │   ├── drawable-night/
│   │       │   ├── layout/
│   │       │   ├── menu/
│   │       │   ├── values/
│   │       │   ├── values-night/
│   │       │   └── xml/
│   │       └── AndroidManifest.xml
│   └── build.gradle.kts
│
├── images/                     # README screenshots
├── gradle/
│   └── wrapper/
├── ADMIN_DASHBOARD_READY.md
├── CLOUDINARY_SETUP.md
├── FIREBASE_SECURITY_RULES.md
├── PROJECT_SUMMARY.md
├── README.md
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

### Package responsibilities

| Package | Responsibility |
|---|---|
| `activities` | Application screens and user interactions |
| `adapters` | RecyclerView adapters for complaints and notifications |
| `config` | Cloudinary configuration |
| `models` | User and complaint data models |
| `utils` | Firebase access, image upload, input validation, and theme management |

## How the application works

### 1. Authentication

- Users register through the registration screen.
- Firebase Authentication creates the account.
- A corresponding user document is stored in the `users` collection with a default `user` role.
- On login, the application reads the user's role from Firestore.
- The app navigates to the user dashboard or administrator dashboard based on the role.

### 2. Complaint submission

- The user enters a complaint title and description.
- The user selects an image.
- The image is uploaded to Cloudinary.
- The returned image URL and complaint information are stored in the `complaints` collection.
- New complaints are created with the initial status `Pending`.

### 3. Complaint review and status update

- The administrator opens the Admin Dashboard.
- Complaints can be searched and filtered by status.
- The administrator selects a new status and can enter an optional remark.
- The complaint document is updated in Firestore.
- When the status changes to In Progress, Resolved, or Rejected, a notification document is created for the complaint owner.

### 4. Notifications

- The Notifications screen loads notification documents for the signed-in user.
- Notifications are ordered by timestamp.
- The application supports marking notifications as read.

## Setup and installation

### Prerequisites

Install or prepare:

- Android Studio with a compatible Android Gradle Plugin toolchain.
- JDK 17 for running the configured Android Gradle Plugin.
- Android SDK Platform 35.
- An Android device or emulator running Android 8.0 (API 26) or later.
- A Firebase project.
- A Cloudinary account.

### 1. Get the project

Clone your repository:

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
```

Alternatively, download the project ZIP and extract it.

### 2. Open in Android Studio

1. Open Android Studio.
2. Select **Open**.
3. Choose the `Smart-Complaint-App` project directory.
4. Wait for Gradle sync to finish.
5. Resolve any SDK or dependency prompts shown by Android Studio.

### 3. Configure Firebase

1. Open the [Firebase Console](https://console.firebase.google.com/).
2. Create a Firebase project.
3. Add an Android app using the application ID `com.example.freelancer`.
4. Download the generated `google-services.json`.
5. Place the file in the project's `app/` directory.
6. Enable **Email/Password** under Firebase Authentication sign-in providers.
7. Create a Cloud Firestore database.
8. Configure and test Firestore security rules for both user and administrator operations.

See [`FIREBASE_SECURITY_RULES.md`](FIREBASE_SECURITY_RULES.md) for the rules currently included with the project. Review the security warning below before using those rules.

### 4. Configure Cloudinary

The app reads these properties from the root-level `local.properties` file:

```properties
cloudinary.cloud_name=YOUR_CLOUD_NAME
cloudinary.api_key=YOUR_API_KEY
cloudinary.api_secret=YOUR_API_SECRET
```

Use your own Cloudinary account values. Do not copy credentials from another developer's machine.

The project reads these values in `app/build.gradle.kts` and exposes them through `BuildConfig`. See [`CLOUDINARY_SETUP.md`](CLOUDINARY_SETUP.md) for the current project configuration.

**Important:** The current implementation includes the Cloudinary API secret in the Android application configuration. This is not safe for a production APK because values packaged in a mobile app can be extracted. Use a trusted backend to generate signed upload parameters, or use a properly restricted unsigned-upload preset, before production release. Do not publish the API secret.

### 5. Run the application

1. Connect an Android device with USB debugging enabled, or start an emulator.
2. Select the app run configuration in Android Studio.
3. Click **Run**.
4. Register a user account and sign in.
5. To test administrator navigation, configure an administrator account and role in Firestore using a secure, trusted process.

## Firebase configuration

The application uses these Firestore collections:

| Collection | Purpose |
|---|---|
| `users` | Stores user profile information and role |
| `complaints` | Stores complaint details, image URL, status, timestamps, and optional administrator remark |
| `notifications` | Stores status update messages for users |

The application expects a user document to contain fields such as:

- `name`
- `email`
- `role`

A complaint document uses fields including:

- `userId`
- `title`
- `description`
- `imageUrl`
- `status`
- `timestamp`
- `adminRemark` (optional or initially empty)

Notification documents include:

- `userId`
- `complaintId`
- `message`
- `timestamp`
- `isRead`

Field names and status values are case-sensitive. Keep them consistent with the application code.

## Security notes

Security rules must be enforced by Firebase, not just by hiding administrator screens in the Android interface.

**Important review required:** The `FIREBASE_SECURITY_RULES.md` file included in this project currently allows a user to update their own complaint, but it does not grant an administrator permission to update other users' complaints. The Admin Dashboard code does attempt to update complaint documents. Therefore, the included rules and the administrator workflow are not fully aligned. Before testing or deploying the administrator update feature, update the Firestore rules to authorize only authenticated administrators with a verified admin role to perform permitted status and remark updates. Do not solve this by allowing every authenticated user to update every complaint.

Additional precautions:

- Never commit `local.properties`.
- Never publish Cloudinary API secrets or private credentials.
- Do not rely on client-side role checks as the only authorization mechanism.
- Restrict Firestore reads and writes according to the user's role and ownership.
- Validate complaint fields and allowed status transitions in Firestore rules or trusted backend logic.
- Test rules using the Firebase Rules Playground or Emulator Suite before deployment.

## Troubleshooting

| Problem | What to check |
|---|---|
| Gradle sync fails | Check JDK compatibility, SDK Platform 35, internet access, and Gradle sync output. |
| Firebase services do not initialize | Confirm `google-services.json` is inside `app/` and its package matches `com.example.freelancer`. |
| Login or registration fails | Confirm Email/Password is enabled in Firebase Authentication and check the device's internet connection. |
| Firestore permission denied | Review the published Firestore rules and confirm the signed-in user's role and ownership. |
| Complaint image does not upload | Verify the Cloudinary values in root `local.properties` and confirm Cloudinary is configured. |
| Complaint does not appear | Check the Firestore `complaints` collection, required fields, user ID, and status value. |
| Admin cannot update a complaint | Check that Firestore rules explicitly authorize a verified administrator to update the required fields. |

## Future enhancements

Potential improvements for later versions include:

- Firebase Cloud Messaging for push notifications.
- Complaint categories, priority levels, and assignment to departments.
- Location tagging for complaints.
- Analytics and exportable reports.
- Complaint comments and two-way communication.
- Audit history for administrator actions and status changes.
- Stronger backend-mediated authorization and secure image upload signing.

These are proposed enhancements and should not be considered implemented unless added to the application.

## License

This project is developed for educational and learning purposes. Add a formal open-source license file if you intend to distribute the project under a specific license.

---

**Smart Complaint App** — making complaint reporting and follow-up more organized, accessible, and transparent.
