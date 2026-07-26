# NALCO CONNECT
### Logistics, Workforce Operations & Industrial Safety Platform

<div align="center">

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=android&logoColor=white)
![Clean Architecture](https://img.shields.io/badge/MVVM%20%2F%20Clean%20Architecture-00C853?style=for-the-badge)
![Firebase](https://img.shields.io/badge/Firebase%20Firestore%20%26%20FCM-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Android API 26+](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)

</div>

---

## Executive Summary

**NALCO CONNECT** is a production-grade, enterprise mobile application designed to unify plant safety protocols, geofenced workforce attendance tracking, township logistics, and real-time emergency responses into a cohesive, role-gated mobile ecosystem. Built during a software engineering internship at the **National Aluminium Company Limited (NALCO)**, the platform enforces strict functional boundary isolation across personnel tiers while guaranteeing instantaneous data synchronization across active industrial operations. By leveraging Clean Architecture, reactive state pipelines, and robust safety mechanics, it delivers a highly functional, fault-tolerant MVP tailored for mission-critical enterprise environments.

---

## 1. Role-Based Portals & Access Control

To ensure operational integrity and data security across diverse plant sectors, **NALCO CONNECT** implements strict functional and architectural boundary separation between three distinct personnel tiers. Access control is deterministically enforced at both the UI routing layer and the backend repository layer.

```
+-----------------------------------------------------------------------------------+
|                                 NALCO CONNECT                                     |
|                            Enterprise Gateway & RBAC                              |
+-------------------------+-------------------------------+-------------------------+
                          |                               |
                          v                               v
            +---------------------------+   +---------------------------+
            |    Regular Employee       |   |      Shift Manager        |
            |    Portal ('E' Series)    |   |    Portal ('M' Series)    |
            +---------------------------+   +---------------------------+
            | • Geofenced Clock-In      |   | • Attendance Approvals    |
            | • Leave Balance & Forms   |   | • Leave Pipeline Review   |
            | • Quarters / Grievances   |   | • SOS Acknowledgment      |
            | • One-Tap SOS & Hide Alert|   | • Ground Team Dispatch    |
            +---------------------------+   +---------------------------+
                                          |
                                          v
                            +---------------------------+
                            |       Master Admin        |
                            |    Portal ('A' Series)    |
                            +---------------------------+
                            | • Quarters Allotment Engine|
                            | • 3-Column Kanban Board   |
                            | • Plant-Wide Broadcasting |
                            | • Master System Audit Logs|
                            | • Global SOS Revocation   |
                            +---------------------------+
```

### 📱 Regular Employee Portal (`E` Series)
Tailored for daily operational efficiency, personal logistics, and immediate safety signaling for on-ground workforce members:
*   **Geofenced Clock-In & Time Tracking**: Automatically validates employee GPS coordinates against designated NALCO facility polygon boundaries before authorizing shift clock-in/out logs.
*   **Leave Applications & Balance History**: Real-time tracking of Casual, Medical, and Earned leave balances, complete with an intuitive submission form and historical audit timeline.
*   **Quarters & Grievance Forms**: Seamless submission of township maintenance requests, facility complaints, and housing inquiries with direct camera/photo attachment support.
*   **One-Tap SOS Trigger with Local Banner Suppression**: A dedicated high-priority emergency panic button that instantly broadcasts GPS telemetry. Includes a client-side **"Hide Alert"** suppression toggle that clears local screen obstruction while preserving active emergency status in the cloud.

### 👨‍💼 Shift Manager Portal (`M` Series)
Engineered for supervisory oversight, departmental workflow management, and rapid emergency triage:
*   **Department Attendance Roster Approvals**: Comprehensive supervisory view of shift attendance rosters, enabling managers to review, validate, or flag geofence anomalies for their assigned units.
*   **Hierarchical Leave Pipeline Reviews**: Streamlined approval and rejection workflow for subordinate leave requests, automatically updating employee balance ledgers upon processing.
*   **Real-Time SOS Acknowledgment & Ground Response Team Dispatchment**: Instantaneous intake of emergency broadcast beacons from departmental staff. Managers can acknowledge active alerts and assign dedicated on-ground rescue teams with real-time status logging.

### 👑 Master Admin Portal (`A` Series)
Designed for high-level governance, township administration, system-wide broadcasting, and global security override:
*   **Township Quarters Allotment Engine**: Enterprise-level administration tool for managing employee housing grades, processing vacancy queues, and executing quarters allotments.
*   **Maintenance & Grievances Management (3-Column Kanban Board)**: An interactive visual management board categorizing township and facility tickets across three distinct operational states:
    *   `LODGED`: Newly submitted grievances awaiting triage.
    *   `DISPATCHED`: Maintenance crew assigned and work in progress.
    *   `RESOLVED`: Verified completion with resolution audit notes.
*   **Plant-Wide Personnel Broadcasting Engine**: Author and push rich, urgent enterprise notifications across FCM topics (e.g., all-hands safety notices, shift changes, or plant maintenance alerts).
*   **Master System Audit Logs**: Immutable chronological ledger tracking all system transactions, security events, authentication handshakes, and administrative overrides.
*   **Exclusive Global Emergency SOS Revocation Overlay**: Executive command interface granting Master Admins the sole authority to globally resolve and terminate active SOS incident alerts across all enterprise client devices once ground safety is confirmed.

---

## 2. Key Engineering & Architectural Highlights

NALCO CONNECT was architected not merely as a functional prototype, but as a robust, scalable engineering achievement that embodies industry best practices in mobile development.

### 🔐 Dynamic Prefix-Based RBAC
Instead of relying on fragile client-side toggles or insecure role flags, the application implements an automated, deterministic parsing engine based on enterprise employee ID prefixes (`E`, `M`, `A`). During authentication, the repository layer parses the credential prefix to dynamically inject the appropriate navigation graph, scope ViewModel state, and enforce Firestore document read/write boundaries. This guarantees complete UI and data isolation between regular workforce personnel and administrative executives.

### 🛡️ Asynchronous State & Recomposition Guards
In a complex Jetpack Compose environment, race conditions during asynchronous user profile hydration can lead to severe UI glitches or fatal recomposition crashes. NALCO CONNECT implements strict null-check guards, sealed interface UI states (`Loading`, `Success`, `Error`), and deferred state transitions within ViewModel coroutine scopes. This defensive engineering ensures that UI hierarchies never attempt to render role-gated components until underlying identity tokens and permissions are fully validated and settled.

### ⚡ Real-Time Data Pipeline
To meet the rigorous safety demands of industrial logistics, static REST polling was completely abandoned in favor of a reactive real-time data pipeline. Powered by Kotlin `StateFlow`, `SharedFlow`, and structured Coroutines paired with Cloud Firestore snapshot listeners, UI components react instantaneously to database mutations. When an SOS alert is triggered or a grievance moves across the Kanban board, every subscribed device updates sub-second without manual refresh cycles.

### 🔕 Local UI Suppression vs. Remote Global State
A sophisticated architectural distinction is established between **transient client-side UI state** and **persistent global domain state** during emergency operations:
*   **Local UI Suppression ("Hide Alert")**: When an employee triggers an SOS, an urgent banner overlays their screen. The user can dismiss this visual obstruction locally to continue navigating the app (e.g., to look up emergency evacuation maps or call plant security). This suppression is strictly local to the device's runtime view model.
*   **Remote Global State**: The underlying Firestore emergency document remains in an `ACTIVE` state across the entire enterprise network. Supervisors and Master Admins continue to track the beacon on their command dashboards until a Master Admin executes an explicit, authenticated database revocation.

### 🌐 Dynamic Multi-Lingual Engine
Recognizing the linguistic diversity of the NALCO industrial workforce, the platform incorporates a dynamic, runtime language switcher. Built upon reactive resource wrapping, the engine seamlessly toggles the entire application interface between **English (EN)**, **Hindi (HI)**, and **Odia (OR)** without requiring activity recreation or JVM restart, lowering technical barriers for plant workers.

---

## 3. Visual Showcase & Diagrams

### UI Showcase Table
The interface is crafted using Jetpack Compose and Material 3 design principles, ensuring high contrast, touch-friendly touch targets for gloved industrial environments, and clear typography.

| 📱 Regular Employee | 👨‍💼 Shift Manager | 👑 Master Admin |
| :---: | :---: | :---: |
| `screen_emp_dashboard.png`<br><br>**Geofenced Attendance & SOS Trigger**<br>*Clean operational dashboard featuring one-tap geofence validation, leave balance overview, and the central panic button.* | `screen_mgr_roster.png`<br><br>**Roster Approvals & Emergency Dispatch**<br>*Supervisory command interface displaying real-time departmental attendance rosters and SOS triage cards.* | `screen_admin_kanban.png`<br><br>**3-Column Grievance Kanban & Audit Logs**<br>*High-density executive view featuring interactive drag-and-drop grievance management and system broadcasts.* |

---

### System Architecture Diagram
The application follows a rigorous **5-Tier Clean Architecture** pattern, ensuring strict decoupling between presentation components, business logic, and remote data sources.

```mermaid
graph TD
    subgraph Tier1 ["1. Presentation Shell"]
        UI["Jetpack Compose UI Shell"]
        Nav["Dynamic Routing & RBAC Host"]
    end

    subgraph Tier2 ["2. Role Portals"]
        Emp["Regular Employee Portal (E-Series)"]
        Mgr["Shift Manager Portal (M-Series)"]
        Adm["Master Admin Portal (A-Series)"]
    end

    subgraph Tier3 ["3. Portal Features"]
        Geo["Geofenced Attendance Engine"]
        SOS["Emergency SOS & Local Suppression"]
        Griev["3-Column Grievance Kanban Board"]
        Roster["Roster Approvals & Leave Pipeline"]
        Audit["System Audit Logs & Broadcasts"]
    end

    subgraph Tier4 ["4. State & Repository Layer"]
        VM["ViewModel Layer (StateFlow & Recomposition Guards)"]
        Repo["Repository Pattern (Coroutine Dispatchers)"]
    end

    subgraph Tier5 ["5. Cloud & Backend Services"]
        Auth["Firebase Authentication"]
        DB["Cloud Firestore (Real-Time Snapshot Listeners)"]
        FCM["Firebase Cloud Messaging (Topic Fan-Out)"]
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

---

### FCM Emergency SOS Sequence Diagram
When an industrial safety event occurs, low-latency communication is paramount. This sequence diagram illustrates the real-time notification and topic fan-out flow across multiple devices.

```mermaid
sequenceDiagram
    autonumber
    actor Emp as Regular Employee (E-Series)
    participant App as Android Client App
    participant FS as Cloud Firestore
    participant FCM as Firebase Cloud Messaging
    actor Mgr as Shift Manager (M-Series)
    actor Adm as Master Admin (A-Series)

    Emp->>App: Long-Press SOS Trigger (3 seconds)
    App->>App: Capture Live GPS Coordinates
    App->>FS: Write Incident Document (/sos_alerts/{id})
    activate FS
    FS-->>App: Acknowledge Write & Trigger Local Alert Banner
    deactivate FS

    note over App: Employee can use Local UI Banner Suppression ("Hide Alert")<br/>without modifying remote global state.

    FS->>FCM: Trigger Firestore Cloud Function / Event Arc
    activate FCM
    FCM->>FCM: Topic Fan-Out ("emergency_alerts")
    FCM-->>Mgr: Push High-Priority SOS Notification
    FCM-->>Adm: Push Global Emergency Alert Overlay
    deactivate FCM

    Mgr->>FS: Acknowledge & Dispatch Ground Response Team
    FS-->>App: Real-Time Snapshot Update (Status: DISPATCHED)
    FS-->>Adm: Update Active Map Coordinator Feed

    Adm->>FS: Execute Exclusive Global Revocation Overlay
    FS-->>App: Real-Time Snapshot Update (Status: RESOLVED)
    note over App,Adm: Emergency SOS Revoked Globally Across All Client Portals
```

---

## 4. Tech Stack & Architecture

NALCO CONNECT leverages modern Android development standards, combining declarative UI frameworks with asynchronous coroutines and cloud-native backend infrastructure.

| Category | Technology Stack | Key Implementations & Responsibilities |
| :--- | :--- | :--- |
| **Language & Concurrency** | **Kotlin**, **Coroutines**, **StateFlow** / **SharedFlow** | 100% Kotlin codebase. Asynchronous I/O and network operations executed on structured coroutine dispatchers. Reactive UI state management via cold `StateFlow` and event-driven `SharedFlow`. |
| **UI & Design System** | **Jetpack Compose**, **Material 3**, **Custom Virtual Keypad** | Fully declarative UI built with Material Design 3 tokens. Features custom-rendered components, including an industrial-grade secure virtual keypad for MFA/PIN verification. |
| **Cloud & Data** | **Firebase Auth**, **Cloud Firestore**, **Firebase Cloud Messaging (FCM)** | Enterprise identity verification with reCAPTCHA/OTP. NoSQL real-time document synchronization with custom security rules. Topic-based push notification fan-out for critical emergency alerts. |
| **Architecture Pattern** | **MVVM**, **Clean Architecture**, **Repository Pattern** | Strict separation of concerns across Presentation, Domain, and Data layers. Repositories abstract network and local data sources, exposing immutable domain models to ViewModels. |

---

## 5. Getting Started & Local Setup

Follow this step-by-step guide to set up the repository, configure the cloud environment, and execute the Android application locally for evaluation and testing.

### Prerequisites
Ensure your local development environment meets the following specifications before proceeding:
*   **IDE**: Android Studio Ladybug+ (2024.2.1 or newer)
*   **Java Development Kit**: JDK 17
*   **Android SDK**: API Level 34 (Android 14)
*   **Minimum Target SDK**: API Level 26 (Android 8.0 Oreo)

### 1. Clone the Repository
Open your terminal and clone the project directory:
```bash
git clone https://github.com/rahulsatpathy/nalco-connect.git
cd nalco-connect
```

### 2. Configure Firebase Cloud Project
To enable authentication, real-time Firestore sync, and push notifications, you must link the client app to a Firebase project:
1.  Navigate to the [Firebase Console](https://console.firebase.google.com/) and create a new project named **NALCO-Connect-Dev**.
2.  Register a new Android application with the exact package name: `com.example` (or match the `applicationId` defined in `app/build.gradle.kts`).
3.  Enable the following Firebase services:
    *   **Authentication**: Enable Email/Password and Phone (OTP) authentication providers.
    *   **Cloud Firestore**: Create a Firestore database in Test/Production mode and set up the `/users`, `/attendance`, `/sos_alerts`, and `/grievances` collections.
    *   **Firebase Cloud Messaging (FCM)**: Enable Cloud Messaging for push notification dispatching.

### 3. Add `google-services.json`
Download the generated configuration file from the Firebase Console and place it directly into the `/app` module directory:
```bash
# Verify file placement
ls -l app/google-services.json
```
*(Note: Without this configuration file, Gradle sync and runtime initialization will fail).*

### 4. Build and Run the Project
1.  Launch **Android Studio Ladybug+** and select **Open existing project**, pointing to the root `nalco-connect` folder.
2.  Allow Gradle to download dependencies and complete the project synchronization.
3.  Set up an Android Virtual Device (AVD) running **Android API 34** (or connect a physical Android device via USB/Wi-Fi Debugging).
4.  Execute the build by clicking the **Run 'app'** button (or pressing `Shift + F10`), or run via terminal:
    ```bash
    ./gradlew assembleDebug
    ./gradlew installDebug
    ```

---

## 6. Author & Credits

<div align="center">

**NALCO CONNECT - Logistics & Industrial Safety Platform**  
*Conceptualized, architected, and developed during a Software Engineering Internship at*  
**National Aluminium Company Limited (NALCO)**

---

**Developed by Rahul Satpathy**  
Senior Software Engineer & Developer Advocate

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://linkedin.com)
[![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)](https://github.com)
[![Contact](https://img.shields.io/badge/Email-D14836?style=for-the-badge&logo=gmail&logoColor=white)](mailto:contact@example.com)

</div>

---

> [!IMPORTANT]
> **Enterprise Proprietary Notice**: This application architecture and system design were developed specifically for enterprise industrial operations at NALCO. Security policies, geofenced boundaries, and real-time telemetry protocols are strictly enforced for authorized personnel only.

---
