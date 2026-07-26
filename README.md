# NALCO CONNECT - Logistics & Industrial Safety Platform

<div align="center">
  <img src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" alt="GHBanner" width="100%" />
</div>

## 1. Project Title & Overview
**NALCO CONNECT** is a secure, high-integrity enterprise mobile application ecosystem designed for the **National Aluminium Company Limited (NALCO)**. 

### Primary Objective
The platform provides a unified hub for on-cadre permanent personnel to seamlessly manage industrial operations, workforce activities, township facilities, and critical safety workflows within a single application.

### High-Level Architecture
NALCO CONNECT features a two-tiered architecture:
*   **Frontend Client**: A high-fidelity, adaptive Android application implemented with Jetpack Compose & Kotlin that enforces real-time client-side security policies and deterministic UI routing.
*   **Backend Services**: A secure Node.js/TypeScript gateway backed by Firebase (Firestore, Auth, FCM) for geofencing, access management, and secure multi-factor authentication.

### Target Users
The platform targets three primary organizational roles securely partitioned via a deterministic ID prefix Role-Based Access Control (RBAC) policy:
*   **Regular Employees** (Prefix `E`)
*   **Shift Managers** (Prefix `S`)
*   **Master Admins** (Prefix `M`)

---

## 2. Key Features & Role-Based Access

The NALCO CONNECT platform automatically mounts the correct portal workspace matching the authenticated user's ID prefix:

### 🏢 Regular Employee Portal
Designed for daily operational usage and personal workflows:
*   **Attendance Tracker**: Daily clock-ins/outs with integrated time tracking.
*   **Geofence Verification**: Compares GPS coordinates to verify check-ins inside NALCO facility boundaries.
*   **Emergency SOS Alerting**: Centered 3-second long-press panic button that broadcasts high-priority alerts with real-time GPS coordinates.
*   **Leave Portal**: Track leave balances, submit leave applications, and monitor approval status.
*   **Township & Grievances**: Streamlined access to guest house booking, quarters allotment, and a maintenance ticketing system allowing direct image uploads for rapid grievance resolution.

### 📋 Shift Manager / Upper Manager Portal
Designed for departmental operations and team supervision:
*   **Broadcast Announcements**: Push important updates and notices to departmental teams.
*   **Shift & Workforce Management**: Manage team rostering and approval queues for employee leaves and grievances.
*   **Attendance Logs**: Department-wide access to review worker check-ins, check-outs, and geofence validation status.

### 🛡️ Master Admin Portal
Designed for global system visibility and enterprise security:
*   **User Role Provisioning**: Secure onboarding, offboarding, and role adjustments for all personnel.
*   **System Governance**: Monitor SOS alerts via an active map coordinator and access the Emergency Control Room.
*   **Full Audit Logs**: Complete enterprise audits spanning all system activity.

---

## 3. Tech Stack & Prerequisites

### Core Tech Stack
*   **Client Framework**: Android SDK
*   **Language**: Kotlin (with Java Compatibility)
*   **UI Toolkit**: Jetpack Compose & XML Layouts
*   **Authentication**: Firebase Auth (with Google reCAPTCHA v2 and OTP integration)
*   **Database**: Cloud Firestore (NoSQL)
*   **Notifications**: Firebase Cloud Messaging (FCM)

### Prerequisites & SDK Specifications
*   **IDE**: Android Studio
*   **Minimum SDK**: `24`
*   **Target/Compile SDK**: `36`
*   **JDK Version**: `Java 11` (sourceCompatibility/targetCompatibility = JavaVersion.VERSION_11)

### Key Dependencies
*   `androidx.compose.*` (Material 3, UI Tooling, Runtime)
*   `com.google.firebase:firebase-firestore`
*   `com.google.firebase:firebase-auth`
*   `com.google.firebase:firebase-messaging`
*   `androidx.room` (Room Database)
*   `com.squareup.retrofit2:retrofit` (Retrofit)
*   `com.squareup.moshi:moshi-kotlin` (Moshi)
*   `org.jetbrains.kotlinx:kotlinx-coroutines-android` (Coroutines)

---

## 4. Project Architecture & Directory Structure

```text
nalco-connect/
├── app/                        # Main Android App module
│   ├── build.gradle.kts        # App-level build configurations and dependencies
│   ├── google-services.json    # Firebase configuration (Must be added)
│   └── src/
│       └── main/
│           ├── java/com/example/ # Core Kotlin/Java source code
│           ├── res/            # Android resources (drawables, strings, etc.)
│           └── AndroidManifest.xml # Android app manifest
├── assets/                     # Additional project assets
├── backend/                    # Node.js/Express backend services and middlewares
├── gradle/                     # Gradle wrapper and build configurations
├── migration/                  # Database and system migration scripts
├── ARCHITECTURE.md             # Detailed System & Security Blueprint
├── DATABASE_SCHEMA.md          # Comprehensive Firestore Schema & Localization Blueprint
├── build.gradle.kts            # Project-level build configuration
├── settings.gradle.kts         # Project module settings
└── README.md                   # This file
```

---

## 5. Setup & Installation Guide

Follow these steps to run the NALCO CONNECT platform locally:

1. **Clone the Repository:**
   ```bash
   git clone <repository_url>
   cd nalco-connect
   ```

2. **Open in Android Studio:**
   Launch Android Studio, select **Open**, and choose the `nalco-connect` directory. Allow the IDE to sync Gradle and build the project structure.

3. **Firebase Configuration:**
   * Create a new project in the Firebase Console.
   * Add an Android App to the project with the `applicationId` matching `com.example`.
   * Download the `google-services.json` file and place it inside the `app/` directory.

4. **Environment Variables:**
   * Create a file named `.env` in the root directory.
   * Copy the contents of `.env.example` into `.env` and configure your API keys (e.g., `GEMINI_API_KEY`, `TWILIO_ACCOUNT_SID`, etc.).

5. **Firestore & FCM Setup:**
   * **Firestore**: Enable Cloud Firestore in your Firebase project and set up the necessary collections (see schema below). You must also apply the custom security rules.
   * **FCM Topics**: Ensure your backend and app are configured to subscribe users to critical messaging topics:
     * `all_users` (for general company broadcasts)
     * `emergency_alerts` (for routing high-priority SOS pings to Shift Managers and Admins)

6. **Run the Application:**
   * Build the project and deploy it to a physical Android device or an Emulator running API Level 24 or higher.

---

## 6. Environment & Firestore Database Schema

The database utilizes Cloud Firestore to securely map enterprise profiles, attendance logs, and real-time emergency tokens. The schemas heavily utilize localization tags and Role-Based Access Control logic.

### `users` Collection Schema
*   **Path**: `/users/{uid}`
*   **Key Fields**:
    *   `uid`: Firebase Auth UID (String)
    *   `employeeId`: Strict case-sensitive ID prefix (`E...`, `S...`, `M...`) (String)
    *   `name`: User's full name (String)
    *   `role`: Designation inside the app (e.g., Regular Employee, Shift Manager) (String)
    *   `department`: Assigned unit (e.g., Smelter Plant, Alumina Refinery) (String)
    *   `quarterGrade`: Grade of housing/quarters allocated (String)

### `attendance` Collection Schema
*   **Path**: `/attendance/{attendanceId}`
*   **Key Fields**: `timestamp_in`, `timestamp_out`, `status`, `geofence_valid`

### `leaves` & `complaints` Collections
*   Handles leave application processing and township maintenance requests/grievances (with image upload capabilities).

### Alert Schemas
*   **`sos_alerts` (Emergency Tokens)**:
    *   **Path**: `/emergency_tokens/{tokenId}`
    *   **Key Fields**: `uid`, `timestamp`, `live_location` (GeoPoint), `status` (Active/Resolved)
*   **`broadcasts`**: System-wide or department-specific push notifications targeted via FCM topics.

---

## 7. License & Credits

**NALCO CONNECT** is an internal enterprise platform conceptualized and developed for the National Aluminium Company Limited. 

*   *This system is proprietary and restricted to authorized enterprise personnel only.*
*   *Security policies (Geofencing, MFA, Encrypted Logs) are strictly enforced at all boundaries.*
