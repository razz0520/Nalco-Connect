<div align="center">

# 🏭 NALCO CONNECT

### Plant Safety, Workforce Attendance & Township Services App

Built during my internship at the **System Department, NALCO, Damanjodi**

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=android&logoColor=white)
![MVVM](https://img.shields.io/badge/MVVM%20%2F%20Clean%20Architecture-00C853?style=for-the-badge)
![Firebase](https://img.shields.io/badge/Firebase%20Firestore%20%26%20FCM-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Android API 26+](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)

</div>

> **Status:** Internship prototype (MVP). Not a live system at NALCO.

---

## 📌 Overview

**NALCO Connect** brings plant safety alerts, GPS-based attendance, leave requests, and township complaints into one Android app.

Different people see different screens. An employee, a shift manager, and an admin each get their own portal, and the app limits what each one can see and change.

---

## 1. Role-Based Portals

The app has three types of users. The first letter of the employee ID decides which portal opens.

```
+-----------------------------------------------------------------------------------+
|                                 NALCO CONNECT                                     |
|                                 Login + Role Check                                |
+-------------------------+-------------------------------+-------------------------+
                          |                               |
                          v                               v
            +---------------------------+   +---------------------------+
            |    Regular Employee       |   |      Shift Manager        |
            |    Portal ('E' Series)    |   |    Portal ('M' Series)    |
            +---------------------------+   +---------------------------+
            | • Clock-In inside plant   |   | • Attendance Approvals    |
            | • Leave Balance & Forms   |   | • Leave Request Review    |
            | • Quarters / Complaints   |   | • SOS Acknowledgment      |
            | • One-Tap SOS & Hide Alert|   | • Response Team Dispatch  |
            +---------------------------+   +---------------------------+
                                          |
                                          v
                            +---------------------------+
                            |       Master Admin        |
                            |    Portal ('A' Series)    |
                            +---------------------------+
                            | • Quarters Allotment      |
                            | • 3-Column Complaint Board|
                            | • Plant-Wide Broadcasts   |
                            | • System Audit Logs       |
                            | • Close SOS for Everyone  |
                            +---------------------------+
```

### 📱 Regular Employee (`E` Series)

- **GPS Clock-In:** Checks that you are inside the plant area before you can clock in or out.
- **Leave:** Apply for Casual, Medical, and Earned leave. See your balance and history.
- **Quarters & Complaints:** Submit township maintenance and housing requests, with photo attachment.
- **One-Tap SOS:** Sends your live GPS location to managers and admins.
- **Hide Alert:** Hides the SOS banner on your own phone so you can keep using the app. The alert stays active for everyone else.

### 👨‍💼 Shift Manager (`M` Series)

- **Attendance Approvals:** Review the team's attendance and flag location problems.
- **Leave Approvals:** Approve or reject leave requests. The employee's leave balance updates automatically.
- **SOS Response:** Receive alerts, acknowledge them, and assign a ground response team.

### 👑 Master Admin (`A` Series)

- **Quarters Allotment:** Manage housing grades, the waiting queue, and allotments.
- **Complaint Board (3 columns):**
  - `LODGED`: new complaint, waiting to be picked up
  - `DISPATCHED`: maintenance crew assigned
  - `RESOLVED`: work done, with a closing note
- **Broadcasts:** Send urgent notices to all staff, such as safety alerts or shift changes.
- **Audit Logs:** A time-ordered record of important actions in the system.
- **Close SOS:** Only an Admin can end an active SOS alert for all devices.

---

## 2. Engineering Highlights

### 🔐 Role Check from Employee ID Prefix
After login, the app reads the first letter of the employee ID (`E`, `M`, `A`). It then opens the right screens, loads the right data, and applies the matching Firestore rules. This keeps employee screens and admin screens separate.

### 🛡️ Safe Loading of User Data
User profile data loads asynchronously. If the screen draws before it finishes, it can crash or show the wrong role's screen. To prevent this, the app:
- uses null checks
- uses three UI states: `Loading`, `Success`, `Error`
- delays showing role-based screens until the profile and permissions are ready

### ⚡ Real-Time Updates
The app does not poll the server. It listens to Firestore changes using `StateFlow`, `SharedFlow`, and Coroutines. When an SOS is raised or a complaint moves across the board, connected devices update without a manual refresh.

### 🔕 Hide Alert vs. Real Alert State
During an emergency, the screen state and the real alert state are kept separate:

- **Hide Alert (local):** The employee dismisses the banner on their own phone. They can then check evacuation maps or call plant security.
- **Alert status (shared):** The alert stays `ACTIVE` in Firestore. Managers and admins keep seeing it until an Admin closes it.

### 🌐 Three Languages
The interface switches between **English, Hindi, and Odia** inside the app, without restarting it. This helps staff who are not comfortable in English.

---

## 3. Screenshots

| 📱 Employee | 👨‍💼 Shift Manager | 👑 Admin |
|---|---|---|
| ![Employee](docs/screenshots/screen_emp_dashboard.png) | ![Manager](docs/screenshots/screen_mgr_roster.png) | ![Admin](docs/screenshots/screen_admin_kanban.png) |
| **Clock-In & SOS** | **Roster & SOS Response** | **Complaint Board & Broadcasts** |

---

## 4. Architecture

The app is split into 5 layers so that UI, logic, and data stay separate.

```mermaid
graph TD
    subgraph Tier1 ["1. Presentation"]
        UI["Jetpack Compose UI"]
        Nav["Navigation & Role Routing"]
    end

    subgraph Tier2 ["2. Role Portals"]
        Emp["Employee Portal (E)"]
        Mgr["Shift Manager Portal (M)"]
        Adm["Admin Portal (A)"]
    end

    subgraph Tier3 ["3. Features"]
        Geo["GPS Attendance"]
        SOS["SOS & Hide Alert"]
        Griev["Complaint Board"]
        Roster["Roster & Leave Approvals"]
        Audit["Audit Logs & Broadcasts"]
    end

    subgraph Tier4 ["4. State & Data Layer"]
        VM["ViewModels (StateFlow)"]
        Repo["Repositories (Coroutines)"]
    end

    subgraph Tier5 ["5. Firebase"]
        Auth["Authentication"]
        DB["Cloud Firestore"]
        FCM["Cloud Messaging"]
    end

    UI --> Nav
    Nav -->|"Prefix: E"| Emp
    Nav -->|"Prefix: M"| Mgr
    Nav -->|"Prefix: A"| Adm

    Emp --> Geo & SOS
    Mgr --> Roster & SOS
    Adm --> Griev & Audit & SOS

    Geo & SOS & Griev & Roster & Audit --> VM
    VM --> Repo
    Repo --> Auth & DB & FCM
```

### SOS Flow

```mermaid
sequenceDiagram
    autonumber
    actor Emp as Employee (E)
    participant App as Android App
    participant FS as Cloud Firestore
    participant FCM as Cloud Messaging
    actor Mgr as Shift Manager (M)
    actor Adm as Admin (A)

    Emp->>App: Press and hold SOS
    App->>App: Get live GPS location
    App->>FS: Save alert in /sos_alerts
    FS-->>App: Confirm and show alert banner

    note over App: Employee can tap "Hide Alert".<br/>This only hides the banner on their phone.

    FS->>FCM: Trigger notification
    FCM-->>Mgr: Push SOS notification
    FCM-->>Adm: Push SOS notification

    Mgr->>FS: Acknowledge and assign response team
    FS-->>App: Live update (DISPATCHED)
    FS-->>Adm: Update dashboard

    Adm->>FS: Close the alert
    FS-->>App: Live update (RESOLVED)
    note over App,Adm: Alert is closed on all devices
```

---

## 5. Tech Stack

| Area | Technology | Used For |
|---|---|---|
| **Language** | Kotlin, Coroutines, StateFlow / SharedFlow | 100% Kotlin. Background work with Coroutines. Live UI updates with Flows. |
| **UI** | Jetpack Compose, Material 3, Custom Virtual Keypad | Declarative screens. A custom on-screen keypad for PIN entry. |
| **Backend** | Firebase Auth, Cloud Firestore, Cloud Messaging | Login with OTP and reCAPTCHA. Live database with security rules. Push alerts by topic. |
| **Architecture** | MVVM, Clean Architecture, Repository Pattern | UI, logic, and data kept in separate layers. |

More detail:
- 📄 [ARCHITECTURE.md](ARCHITECTURE.md)
- 🗄️ [DATABASE_SCHEMA.md](DATABASE_SCHEMA.md)

---

## 6. Getting Started

### Requirements
- Android Studio Ladybug (2024.2.1) or newer
- JDK 17
- Android SDK 34
- Minimum Android version: API 26 (Android 8.0)

### Setup

**1. Clone the repo**
```bash
git clone https://github.com/razz0520/Nalco-Connect.git
cd Nalco-Connect
```

**2. Create a Firebase project**

1. Go to the [Firebase Console](https://console.firebase.google.com/) and create a new project.
2. Add an Android app. Use the `applicationId` from `app/build.gradle.kts`.
3. Turn on:
   - **Authentication** (Email/Password and Phone OTP)
   - **Cloud Firestore** (collections: `/users`, `/attendance`, `/sos_alerts`, `/grievances`)
   - **Cloud Messaging**
4. Deploy the rules from [`firestore.rules`](firestore.rules).

**3. Add `google-services.json`**

Download it from the Firebase Console and place it in the `app/` folder. The app will not build without it.

**4. Build and run**
```bash
./gradlew assembleDebug
./gradlew installDebug
```
You can also press **Run** in Android Studio.

---

## 7. Known Limitations

- This is an internship prototype. It has not been used for real plant operations.
- The role comes from the employee ID prefix, so security depends fully on the Firestore rules. These need an independent review before any real use.
- GPS checks can be faked on rooted or modified phones.
- Update speed and notification delay have not been measured.

### Next Steps
- Add unit and UI tests
- Get the security rules reviewed
- Add offline support for weak network areas
- Test with real users at the plant

---

## 8. Author

**NALCO Connect**
*Designed and built during an internship at the System Department, National Aluminium Company Limited (NALCO), Damanjodi.*

**Developed by Rahul Satpathy**

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/rahul-satpathy-46119a367/)
[![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/razz0520)

### 🙏 Acknowledgements

Thanks to **Chandra Shekhar Soni**, Senior Manager (System Department), NALCO, for guidance and support during the internship, and to the System Department team.

---

> **Note:** This project was built for learning. It does not contain NALCO's real employee data, plant boundaries, or internal security settings. All sample data is made up.
