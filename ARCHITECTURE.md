# NALCO CONNECT - ARCHITECTURE & SYSTEMS BLUEPRINT
*Enterprise Multi-Module Industrial Mobile Application Platform*

---

## 1. EXECUTIVE SUMMARY & IDENTIFICATION RULES (RBAC)

### 1.1 Product Overview
**NALCO CONNECT** is a secure, high-integrity enterprise mobile application ecosystem designed for the **National Aluminium Company Limited (NALCO)**. The platform provides a unified hub for on-cadre permanent personnel (Regular Employees, Shift Managers, and Master Administrators) to manage industrial operations, workforce activities, township facilities, and critical safety workflows.

The system is split into two major architectural layers:
*   **Frontend Client**: A high-fidelity, adaptive Android application implemented in **Jetpack Compose / Kotlin** that enforces real-time client-side security policies and intuitive user journeys.
*   **Backend Services**: A secure **Node.js / TypeScript / Express** gateway implementing defensive interceptors, geofencing coordinates analysis, multi-factor lifecycle management, and hashed persistence.

---

### 1.2 Case-Sensitive ID Prefix Enforcement Rules (RBAC)
To optimize network routing, enable rapid preprocessing, and strictly partition administrative authority, the system enforces a deterministic, prefix-based Role-Based Access Control (RBAC) policy. User ID strings are validated against case-sensitive layout rules at the first entry boundary.

```
                  ┌───────────────────────────────┐
                  │   Incoming ID Validation      │
                  └───────────────┬───────────────┘
                                  │
         ┌────────────────────────┼────────────────────────┐
         ▼ (Prefix 'E')           ▼ (Prefix 'S')           ▼ (Prefix 'M')
┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐
│ Regular Employee│      │  Shift Manager  │      │  Master Admin   │
│  e.g., E-10245  │      │  e.g., S-50284  │      │  e.g., M-99381  │
│  Regex: ^E\d+$  │      │  Regex: ^S\d+$  │      │  Regex: ^M\d+$  │
└─────────────────┘      └─────────────────┘      └─────────────────┘
```

#### Alphanumeric Layout Validation Specifications
| Role Group | Prefix Identifier | Target Regex | Payload Example | Access Rights & Modules Authorized |
| :--- | :---: | :--- | :--- | :--- |
| **Regular Employee** | `E` | `/^E-[0-9]{4,8}$/` | `E-204856` | Workforce Hub (Attendance/Leaves), Township Services, Safety Panic SOS. |
| **Shift Manager** | `S` | `/^S-[0-9]{4,8}$/` | `S-504938` | Departmental Approval Queues, Team Roster Planner, Employee Portal. |
| **Master Admin** | `M` | `/^M-[0-9]{4,8}$/` | `M-902184` | Flash-Overlay Emergency Command Console, SOS Maps, full system telemetry. |

#### Structural Advantages of Deterministic Routing
1.  **Zero-Latency Routing Decisions**: Micro-gateways, reverse proxies, and ingress controllers inspect the first character of the parsed payload byte stream (`E`, `S`, or `M`) to immediately route requests to specific container groups without pulling full profiles from global DB catalogs first.
2.  **Decoupled Payload Parsing**: Fast failure parsing avoids resource exhaustion. If the prefix structure fails the initial regular expression check (`INVALID_ID_PREFIX_FORMAT`), execution terminates immediately with a standard TCP `400 Bad Request` before invoking cryptographic token verification.
3.  **Client-Side UI Self-Assembly**: The frontend dynamically constructs navigation portals, feature panels, and permissions blocks locally using compile-time static conditional checking on the user state structure.

---

## 2. MULTI-FACTOR AUTHENTICATION & DEFENSIVE SECURITY INTERCEPTORS

```
                             [ INCOMING LOGIN REQUEST ]
                                         │
                                         ▼
                 ┌────────────────────────────────────────────────┐
                 │ 1. Prefix Validator (E, S, M Regex Compliance) │
                 └───────────────────────┬────────────────────────┘
                                         │ (Passed)
                                         ▼
                 ┌────────────────────────────────────────────────┐
                 │ 2. Google reCAPTCHA v2 Checkbox Verification    │
                 └───────────────────────┬────────────────────────┘
                                         │ (Verified)
                                         ▼
                 ┌────────────────────────────────────────────────┐
                 │ 3. Contextual Geofence Guard (Haversine < 2km) │
                 └───────────────────────┬────────────────────────┘
                                         │ (Inside Perimeter)
                                         ▼
                       [ ALLOW TO DECRYPT & GENERATE SESSION ]
```

### 2.1 Google reCAPTCHA v2 Checkbox Validation Sequence
To mitigate bot-net credential stuffing and replay attacks, all credentials submissions require verification of a client-side Google reCAPTCHA v2 checkbox response string.

1.  **Token Acquisition**: The Android application loads the recaptcha web widget, captures user confirmation, and packages the generated client response token (`g-recaptcha-response`) inside the header/body parameter `recaptchaToken`.
2.  **Server-to-Server Postback Interception**: The `validateLoginPayload` Express middleware intercepts the request and issues an immediate POST to Google's validation endpoints:
    *   **Post Destination**: `https://www.google.com/recaptcha/api/siteverify`
    *   **Body Variables**:
        *   `secret`: Read directly from system secrets via `process.env.RECAPTCHA_SECRET_KEY` (configured securely inside AI Studio's Secrets Manager, injecting via local `.env`).
        *   `response`: The client-provided `recaptchaToken` value.
3.  **Fast Exit**: If the postback results in a payload indicating `success: false`, execution stops instantly. An error response of `400 Bad Request` with error code `CAPTCHA_VERIFICATION_FAILED` is returned. No database evaluation is attempted.

---

### 2.2 Contextual Geofence Guard (Haversine Perimeter Validation)
Operational integrity requires restricting administrative or core employee logins to the localized physical boundaries of NALCO facilities.

*   **Target Facility Coordinates (Angul Smelter, Odisha)**:
    *   Latitude: `20.8492`
    *   Longitude: `85.1492`
*   **Perimeter Enforcement Bounds**: Radius limit exactly **`2.0 Kilometers`** (`MAX_ALLOWED_DISTANCE_KM`).

#### The Haversine Formula Implementation
The backend computes the precise orthodromic distance (great-circle distance) between the client device GPS coordinates (`latitude`, `longitude`) sent from the app's location services and the NALCO facility center using the Haversine formula:

$$d = 2R \arcsin\left(\sqrt{\sin^2\left(\frac{\Delta \phi}{2}\right) + \cos(\phi_1)\cos(\phi_2)\sin^2\left(\frac{\Delta \lambda}{2}\right)}\right)$$

Where:
*   $\phi_1, \phi_2$ are latitudes of the device and facility in radians.
*   $\Delta \phi = \phi_2 - \phi_1$ and $\Delta \lambda = \lambda_2 - \lambda_1$ (longitude difference) in radians.
*   $R = 6371\text{ km}$ (Earth's mean radius).

```typescript
function calculateHaversineDistance(lat1: number, lon1: number, lat2: number, lon2: number): number {
  const R = 6371; // Radius of the Earth in km
  const dLat = (lat2 - lat1) * (Math.PI / 180);
  const dLon = (lon2 - lon1) * (Math.PI / 180);
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(lat1 * (Math.PI / 180)) * Math.cos(lat2 * (Math.PI / 180)) *
    Math.sin(dLon / 2) * Math.sin(dLon / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return R * c;
}
```

#### Security Auditing & Geofence Breaches
If the distance exceeds `2.0 km`, the middleware:
1.  Logs an entry detailing the breach (timestamp, User ID, calculated distance, and exact GPS telemetry) to the local audit filesystem `/security_alerts/violations.json`.
2.  Stops further processing and issues a `403 Forbidden` response with error code `GEOFENCE_VIOLATION`.

---

### 2.3 Mobile Multi-Factor (MFA) OTP Lifecycle Engine
Upon authentication approval, the user triggers an Out-of-Band (OOB) verification phase using a one-time password lifecycle model.

```
[MFA Request] ──► Generate 6-Digit Code ──► Hash & Store ──► Dispatch via Twilio SDK
                                                                  │
  ┌───────────────────────────────────────────────────────────────┘
  ▼
[Verify OTP] ──► Attempt?
                      ├──► Correct  ──► Update Password Profile & Purge OTP Session
                      └──► Incorrect ──► Decrypt attempts remaining
                                              ├──► Attempts > 0  ──► Keep alive
                                              └──► Attempts <= 0 ──► Secure Revocation & Purge
```

*   **OTP Generation**: Created using `crypto.randomInt` to generate cryptographically secure 6-digit numeric combinations (e.g. `481920`).
*   **Secure In-Memory Storage**: The generated string is immediately hashed using SHA-256 (`crypto.createHash('sha256')`) and cached inside an isolated in-memory map schema matching DB model patterns:
    *   `userId`: Primary relational profile key.
    *   `codeHash`: Secure hash signature to prevent physical data leaks from backend dump files.
    *   `phoneNumber`: Secure recipient verification contact.
    *   `expiresAt`: Date object configured for exactly **5 Minutes** from initialization.
    *   `attemptsLeft`: Count counter capped strictly at **`3 Attempts`**.
*   **Twilio Integration Architecture**: The system integrates with Twilio Node SDK using environment variables declared inside AI Studio's Secrets workspace:
    *   `TWILIO_ACCOUNT_SID`: Account identifier reference.
    *   `TWILIO_AUTH_TOKEN`: Secure authentication credential.
    *   `TWILIO_FROM_NUMBER`: Outbound shortcode/phone variable.
*   **Lockout Policy**: If the verification attempts fall to zero or if the clock time exceeds `expiresAt`, the transaction record is deleted from memory, and the login flow resets to step 1.

---

### 2.4 Secure Password Reset Hashing Controller
When a user updates their password within the password reset interface, the backend controller performs a strict validation sequence:
1.  **Dual Input Equivalence**: Verifies `newPassword === confirmPassword`. If they differ, the operation fails instantly with a `400 Bad Request`.
2.  **MFA Token Verification**: Validates that a successful OTP validation session matches the user's profile and has not been cleared or revoked.
3.  **Bcrypt Cryptographic Processing**: The plaintext password string is processed using `bcryptjs` with a work factor of **10 rounds (`saltRounds = 10`)** to produce a secure salted hash.
4.  **Database Commit**: The hashed output is saved to the primary database profile while the plaintext passwords are completely garbage collected.

---

## 3. FRONTEND UI ARCHITECTURE & PROGRESSIVE DISCLOSURE STEPS

The NALCO CONNECT interface follows the strict rules of Material Design 3 (M3) utilizing a deep industrial-metallurgical style:

*   **Theme Color Palette**:
    *   Primary Headings & Structural Backdrops: **Deep Steel Navy** (`#0A2540`)
    *   Interactive Highlights, Indicators & Accents: **Matte Industrial Orange** (`#F97316`)
    *   Alert Signals, Emergency Nodes & Active SOS: **Safety Crimson** (`#A51D24` / `#EF4444`)

---

### 3.1 Dynamic Background Carousel
To establish an elegant, immersive visual environment, the login container displays high-fidelity representation scenes of the smelting processes behind a clean, hardware-accelerated blurring and animation layer:

*   **smelter_scene**: High-contrast golden smelter layout showing raw silver ingots stacked securely.
*   **refinery_scene**: Purple/Deep Blue cooling towers glowing with molten metal channels.
*   **mining_scene**: Deep-dust bauxite extraction machinery silhouetted under industrial skies.

#### Graphic Transitions
*   **Cycle Interval**: Automatic rotations occur every **5 Seconds**.
*   **Crossfade Speed**: Fully smooth **1500ms** crossfade transition using `Crossfade` transitions.
*   **Aesthetic Adjustments**: Rendered inside a background container fitted with an interactive dynamic **`8.dp` blur filter**, framing high-contrast layout configurations.
*   **Rotation Spec**: Subtle **3-degree slow rotation loops** execute continuously via Infinite Transition engines to emulate live operational feeds.

---

### 3.2 Dynamic Multi-Lingual Support (Localization Configuration)
To accommodate various local workforce requirements, the login screen provides a fully integrated **Material 3 DropdownMenu** component that maps the selected language state to a centralized translation dictionary. It supports high-speed dynamic switching between **ENGLISH**, **HINDI**, and **ODIA**.

The string dictionary function (`getLoginText`) normalizes the passed language parameter string to uppercase and supports both the short codes (`EN`, `HI`, `OR`) and full-name variants (`ENGLISH`, `HINDI`, `ODIA`) case-insensitively, guaranteeing fault-tolerant state-binding across login states (`LOGIN_STATE`, `FORGOT_PASSWORD_STATE`, `RESET_PASSWORD_STATE`):

```kotlin
fun getLoginText(key: String, lang: String): String {
    val norm = lang.uppercase()
    return when {
        norm == "HI" || norm == "HINDI" -> when (key) {
            "title" -> "नाल्को कनेक्ट"
            "subtitle" -> "उद्यम सुरक्षित पोर्टल"
            "emp_id" -> "कर्मचारी आईडी (Employee ID)"
            // ... Hindi keys
        }
        norm == "OR" || norm == "ODIA" || norm == "OD" -> when (key) {
            "title" -> "ନାଲକୋ କନେକ୍ଟ"
            "subtitle" -> "ଏଣ୍ଟରପ୍ରାଇଜ୍ ସୁରକ୍ଷିତ ପୋର୍ଟାଲ୍"
            "emp_id" -> "କର୍ମଚାରୀ ଆଇଡି (Employee ID)"
            // ... Odia keys
        }
        else -> when (key) { // English default
            "title" -> "NALCO CONNECT"
            "subtitle" -> "SECURE ENTERPRISE GATEWAY"
            "emp_id" -> "Employee ID"
            // ... English keys
        }
    }
}
```

---

### 3.3 The Randomized Virtual Secure Keyboard
To combat screen recording malware, keyloggers, and overlay tampering, password inputs utilize an interactive, randomized secure virtual keyboard generated directly inside Jetpack Compose:

```
┌──────────────────────────────────────┐
│  Randomized Secured Virtual Keypad   │
├─────┬─────┬─────┬─────┬─────┬─────┬──┤
│  k  │  7  │  R  │  #  │  y  │  o  │..│
├─────┼─────┼─────┼─────┼─────┼─────┼──┤
│  9  │  B  │  @  │  v  │  1  │  z  │..│
└─────┴─────┴─────┴─────┴─────┴─────┴──┘
```

*   **Keyboard Character Aggregation**: Contains lowercase letters, uppercase letters, numeric characters, and standard operational symbols.
*   **Automated Keyboard Shuffle on Login**: The manual "SHUFFLE" button has been completely deleted to eliminate UI clutter. Shuffling is fully automated behind the scenes. The keyboard starts in sorted layout on initial mount and randomizes its layout inside the grid wrapper **exclusively and unconditionally on any press action of the primary "LOGIN" button** (even if the user has input invalid credentials).
*   **Explicit Native Keyboard Dismissal & Focus Interceptor**: The password input field is set as `readOnly = true` to physically disable and prevent the OS soft keyboard from popping up. A focus-change listener automatically interceptively hides any system keyboard via `LocalSoftwareKeyboardController.current?.hide()` and slides the secure digital keypad into view instantly when the password field is focused.
*   **Security Performance**: Eliminates static structural keyboard click patterns, rendering standard touch-capture side-channel interception techniques useless.

---

### 3.4 Linear Stepper State Transitions (Progressive Disclosure)
The authentication container guides users cleanly through different authentication phases using a structured stepper flow:

```
┌───────────────────────────┐
│        LOGIN_STATE        ├─────────────────────────────┐
└─────────────▲─────────────┘                             │
              │                                           │ (Forgot Link Click)
              │ (Cancel / Complete)                       ▼
┌─────────────┴─────────────┐                 ┌───────────────────────────┐
│    RESET_PASSWORD_STATE   │◄────────────────┤   FORGOT_PASSWORD_STATE   │
└───────────────────────────┘    (OTP Valid)  └───────────────────────────┘
```

1.  **LOGIN_STATE**:
    *   Default view. Enforces language switching, randomized security keyboard interaction, and login submission checks.
2.  **FORGOT_PASSWORD_STATE**:
    *   Triggered when clicking the "Forgot Password?" anchor. Provides standard entry layouts to accept User ID and contact variables to dispatch OTP tokens via the Twilio micro-controller.
3.  **RESET_PASSWORD_STATE**:
    *   Triggered immediately upon validating the OTP response from the SMS system. Enforces password parameters checking, hashes matching strings, and updates database records.

---

## 4. CONDITIONAL NAVIGATION & MODULE MAPS

After authentication checks are completed successfully, the user interface automatically mounts the correct portal workspace matching the parsed ID prefix.

```
                              [ AUTHORIZED PORTAL MOUNT ]
                                           │
         ┌─────────────────────────────────┼─────────────────────────────────┐
         ▼                                 ▼                                 ▼
┌───────────────────────────┐     ┌───────────────────────────┐     ┌───────────────────────────┐
│ REGULAR EMPLOYEE WORKSPACE│     │  SHIFT MANAGER WORKSPACE  │     │  MASTER ADMIN WORKSPACE   │
├───────────────────────────┤     ├───────────────────────────┤     ├───────────────────────────┤
│ • Workforce Hub           │     │ • Approval Queues         │     │ • Emergency Control Room  │
│ • Township Services       │     │ • Team Roster Planner     │     │ • Active Map Coordinator  │
│ • Safety SOS Module       │     │ • Employee Portal Mirror  │     │ • Enterprise Audits       │
└───────────────────────────┘     └───────────────────────────┘     └───────────────────────────┘
```

---

### 4.1 Regular Employee Portal
Designed for daily operational usage:

*   **Workforce Hub**:
    *   **Geofence-Verified Attendance**: Compares GPS coordinates to verify check-ins and logs attendance instantly.
    *   **Leave Applications module**: Permits checking leaves history balances, requesting leaves, and monitoring approval status.
*   **Township Services**:
    *   **Quarters Allotment**: Review available corporate residential options and request housing changes.
    *   **Guest House booking**: Request visitor reservations inside company-owned lodging blocks.
    *   **Maintenance Ticketing & Automated Bypass**: Allows reporting plumbing, electric, or carpentry failures directly. If an employee attaches a native camera image asset (visual proof), the pipeline **completely bypasses the Shift Manager's approval queues**, routing the ticket payload directly into a simulated background "Maintenance Operations Queue" and instantly upgrading its status to `ASSIGNED_TO_CREW`.
*   **Safety SOS Switch**:
    *   An interactive, emergency-grade Safety Trigger button centered on the screen.
    *   **Activation Requirement**: Requires a continuous **3-Second Long-Press**. The app provides continuous haptic feedback patterns (vibrations) throughout the 3-second hold to avoid accidental triggers.
    *   **Trigger Effect**: Broadcasts GPS coordinates to the Master Control Room and triggers alarms instantly.

---

### 4.2 Shift Manager Portal
Designed to optimize supervisor workflows:

*   **Approval Queues**:
    *   Review pending Leave Applications submitted by employees within their shift team.
    *   Accept or Reject leaves with single-click interactions that instantly update the database.
    *   Review geofence-violating attendance entries and regularize valid shift records securely.
*   **Team Roster Planner**:
    *   Enables managers to modify active shift schedules, assign bauxite smelting zones, and reallocate team coverage lists in real time.
*   **Local Emergency Interceptor**:
    *   A high-priority persistent UI alert card ("Active Section Emergency") that triggers in real-time. If any Regular Employee under the manager's specific department rotation triggers their SOS panic switch, this component instantly overlays a flashing amber-and-red banner over the manager's active roster/approval view.
    *   Displays the endangered worker's Name, ID, active GPS coordinate string, and features an immediate tap action target labeled "Acknowledge & Deploy Triage".

---

### 4.3 Master Admin Portal
Designed to manage critical safety events and global configurations:

*   **Emergency Control Room**:
    *   Mounts a full-screen, high-priority **Flash-Overlay Emergency Command Console**.
    *   Triggers automatically with red-border warning alerts whenever any field worker triggers a 3-second SOS panic switch.
*   **Active Map Coordinator**:
    *   Renders an interactive native map tracking active SOS alarms.
    *   Updates in real time to pin-point precise GPS coordinates, User ID, and contact phone numbers of the employee in danger.
    *   Provides quick-actions to dispatch security teams or medical units instantly.
*   **Global Systems Configuration (Sidebar Tab)**:
    *   An integrated control panel expanding the Master Admin View.
    *   Provides functional mock input fields allowing admins to dynamically adjust global geofence boundaries (center coordinates and accuracy radius parameters).
    *   Enables manual modification of supervisor-to-employee department mappings.
    *   Permits composing and dispatching plant-wide safety broadcast alerts.

---

## 5. APPENDICES & CODE CHANGELOG

The following revision registry tracks development history, architectural modifications, and infrastructure changes made across both the client and server codebases.

| System Timestamp | Author | Modified Files / Components | Code Modification & Architectural Impact Description |
| :--- | :---: | :--- | :--- |
| `2026-07-07T22:45:00Z` | AI | `NewScreens.kt` | Added custom `NalcoSymbol` and `NalcoLogo` vector rendering. Fixed Leave Status approval mappings to database fields. |
| `2026-07-07T22:49:00Z` | AI | `NewScreens.kt` | Implemented background vector scenes (`NalcoSmelterScene`, `NalcoRefineryScene`, `NalcoMiningScene`) with dynamic animation offsets and tilt behaviors. |
| `2026-07-07T22:52:00Z` | AI | `NewScreens.kt` | Configured crossfade login container using the randomized background vector scenes. Linked vector logo elements to primary brand headers. |
| `2026-07-07T22:56:00Z` | AI | `NewScreens.kt` | Resolved compiler unresolved references for animations. Linked custom animation cycles to standard Material `FastOutSlowInEasing` specifications. |
| `2026-07-07T23:05:00Z` | AI | `NewScreens.kt` | Imported missing Material Compose graphics packages to resolve compiler import errors. |
| `2026-07-07T23:12:00Z` | AI | `/backend/*` | Created Express server infrastructure with security middleware (`authInterceptor`, `geofenceGuard`) and MFA OTP controller logics. |
| `2026-07-07T23:25:00Z` | User | `/backend/src/controllers/mfaController.ts` | Refactored environmental Twilio variables configuration to read directly from process environments. |
| `2026-07-07T23:25:50Z` | User | `/.env` | Configured active system variables for Twilio integration services. |
| `2026-07-09T20:36:00Z` | AI | `/.env.example` | Re-created missing system environment layout template file (`.env.example`) to resolve AGP project evaluation build failures. |
| `2026-07-09T20:47:00Z` | AI | `/ARCHITECTURE.md` | Created the initial comprehensive enterprise system blueprint and living process documentation registry. |
| `2026-07-09T21:10:00Z` | AI/Human | `/app/src/main/java/com/example/NewScreens.kt`, `/ARCHITECTURE.md` | Resolved language dropdown binding, implemented explicit software keyboard auto-dismissal interceptor, removed manual shuffle button, and enforced automated shuffle exclusively on login click. |
| `2026-07-09T21:58:00Z` | AI | `/app/src/main/java/com/example/NewScreens.kt`, `/app/src/main/java/com/example/MainActivity.kt`, `/ARCHITECTURE.md` | Decoupled pre-login selectedLang state resets, repositioned language dropdown layout to top-most z-index overlay to receive touch events, set readOnly=true on password input to disable system IME, added onFocusChanged listeners, and made shuffleKeyboard() trigger unconditionally on LOGIN. |
| `2026-07-09T22:21:00Z` | AI | `/app/src/main/java/com/example/NewScreens.kt`, `/app/src/main/java/com/example/MainActivity.kt`, `/ARCHITECTURE.md` | Added Local Emergency Interceptor banner to Shift Manager portal. Expanded Master Admin view with Global Systems Configuration panel. Implemented Automated Maintenance Ticketing Bypass logic. |
| `2026-07-09T22:58:00Z` | AI | `/app/src/main/java/com/example/MainActivity.kt`, `/app/src/main/java/com/example/NewScreens.kt`, `/ARCHITECTURE.md` | Refactored the complete workspace routing and frontend screen structures. Enforced absolute segregation of powers using three hardcoded test user profiles (E001, M001, A001). Modified route mapping: E001 (Workforce Hub, Township Services, SOS), M001 (Workforce Gate, Broadcasting), A001 (Quarters, Kanban, Surveillance, SOS Admin). |
| `2026-07-13T04:01:08Z` | AI | `/app/src/main/java/com/example/SosContext.kt`, `/app/src/main/java/com/example/MainActivity.kt`, `/app/src/main/java/com/example/NewScreens.kt`, `ARCHITECTURE.md` | Implemented complete SOS state flow using `SosContext` (Jetpack Compose global state) wrapper. Rebuilt Employee `SafetySOSScreen` with 3-second long-press handler and 400ms haptic pulses. Added `SosState` aware Manager Local Interceptor and Admin Control Override Map overlays in `MainActivity.kt`. Localized all safety strings dynamically. |
| `2026-07-13T04:18:04Z` | AI | `/app/src/main/java/com/example/EmployeeScreens.kt`, `/app/src/main/java/com/example/model/Attendance.kt`, `/app/src/main/java/com/example/NewScreens.kt` | Refactored Attendance system: Employees can only log 1 attendance per day. Added 'PENDING', 'APPROVED', and 'REJECTED' to `AttendanceStatus`. Shift Managers can now review and approve/deny pending attendances based on matching departments in the `ApprovalsScreen` (replaced Regularizations tab). |
| `2026-07-13T04:40:58Z` | AI | `/app/src/main/java/com/example/MainActivity.kt`, `/app/src/main/java/com/example/EmployeeScreens.kt` | Ensured managers and employees match departments for realistic testing. Allowed Managers to access Workforce Hub. Modified attendance logic to auto-approve manager check-ins directly. |
| `2026-07-13T05:02:44Z` | AI | `/app/src/main/java/com/example/model/QuartersRequest.kt`, `/app/src/main/java/com/example/EmployeeScreens.kt`, `/app/src/main/java/com/example/AdminScreens.kt`, `ARCHITECTURE.md` | Implemented Quarters Allotment Request and Approval pipeline. Employee Module streams form submissions to shared state pool (`quartersRequests`). Admin Module (`A001`) processes these requests in `QuartersAdminScreen` via the new Quarters Governance Hub, assigning house strings and granting APPROVED/REJECTED status. `M001` remains restricted via route controls. |
| `2026-07-13T06:37:32Z` | AI | `/app/src/main/java/com/example/model/BroadcastNotice.kt`, `/app/src/main/java/com/example/MainActivity.kt`, `/app/src/main/java/com/example/AdminScreens.kt`, `ARCHITECTURE.md` | Implemented Real-Time Broadcast Engine. Manager (`M001`) dispatches structured `BroadcastNotice` payloads in the `PersonnelBroadcastScreen` via a scrollable Active Broadcast Logs interface. This payload streams instantly into the `REAL-TIME LOGISTICS & SAFETY FEEDS` section on the Employee (`E001`) `DashboardScreen` dashboard view. Strict user state segregation limits dispatch capability exclusively to M001. |
| `2026-07-13T06:53:08Z` | AI | `/app/src/main/java/com/example/NewScreens.kt`, `/app/src/main/java/com/example/MainActivity.kt`, `ARCHITECTURE.md` | Diagnosed and fixed the authentication barrier. Migrated hardcoded password states into `NalcoMockDatabase.userPasswords` to persist credentials across the 'Forgot Password' flow. Relaxed strict case-sensitivity to prevent mobile auto-capitalization (e.g. `Employee@123`) from falsely triggering authentication mismatches. |
| `2026-07-15T04:32:09Z` | AI | `/app/src/main/java/com/example/MainActivity.kt`, `EmployeeScreens.kt`, `ARCHITECTURE.md` | Disentangled Dashboard Grid into four distinctly isolated tactical cards (Attendance Tracker, Leave Portal, Township & Grievances, Emergency SOS). Re-routed Leaves and Grievances explicitly to Workforce and Township internal sub-tabs. Removed RBAC Settings from Dashboard, securing it entirely within the global Settings tab view layout. |
| `2026-07-15T05:20:00Z` | AI | `/app/src/main/java/com/example/NewScreens.kt`, `MainActivity.kt`, `ARCHITECTURE.md` | Refactored hierarchical attendance and leave approval chain: M001 reviews E001 leave/attendance. M001 can log their own attendance from `my_attendance` tab inside the gate. A001 reviews M001 logs in the `Executive Shift Verification` pane inside the Enterprise Radar console. Fixed leave duration calculation from static 3 days to dynamic date difference. |
| `2026-07-15T05:31:00Z` | AI | `/app/src/main/java/com/example/NewScreens.kt`, `ARCHITECTURE.md` | Removed Manager "My Logs" functionality and reverted associated Master Admin verification panel as requested by user. |
| `2026-07-15T05:42:00Z` | AI | `/app/src/main/java/com/example/EmployeeScreens.kt`, `/app/src/main/java/com/example/NewScreens.kt` | Refactored attendance approval so that Upper Manager (M001) logs attendance as PENDING in `attendanceList` (Workforce Hub). Master Admin (A001) reviews M001 attendance exclusively in the Executive Shift Verification pane. Upper Manager approvals screen no longer shows manager-level attendance. |
| `2026-07-15T05:50:00Z` | AI | `/app/src/main/java/com/example/NewScreens.kt` | Restored 'My Logs' to the Manager Panel (ApprovalsScreen) but re-routed its output. It now submits attendance as PENDING directly to `attendanceList`, enabling Master Admin to intercept and approve it in the Executive Shift Verification pane, ensuring managers can't auto-approve their own logs. |
| `2026-07-15T06:56:00Z` | AI | `/app/src/main/java/com/example/NewScreens.kt` | Implemented multi-role SOS emergency override overlays strictly within `NewScreens.kt`. Declared a global `SosIncident` state listener. Embedded a high-visibility, reversing-alpha flashing overlay within the `ApprovalsScreen` for the Shift Manager that dynamically mutates response status to 'EN ROUTE'. Hijacked the `EnterpriseRadarScreen` using a full-screen crimson `AnimatedVisibility` overlay that completely obscures live charts with a heavy modal displaying localized status variables, allowing the Master Admin to forcefully archive and clear the state. |
| `2026-07-15T07:10:00Z` | AI | `/app/src/main/java/com/example/AdminScreens.kt` | Implemented a reactive 3-column Kanban board within `KanbanAdminScreen` using `horizontalScroll(rememberScrollState())`. Added a `MaintenanceTicket` data class and `TicketStatus` enum. Built individual pipeline columns (PENDING, IN PROGRESS, RESOLVED) featuring distinct structural aesthetics (amber borders, steel-blue outlines, and muted green layouts). Integrated `getLocalizedText` cleanly via `strings.xml` updates to handle multi-language rendering for EN, HI, and OR profiles natively across all header and button composables. |
| `2026-07-15T08:42:00Z` | AI | `/app/src/main/java/com/example/NewScreens.kt`, `/app/src/main/java/com/example/MainActivity.kt`, `/app/src/main/AndroidManifest.xml` | Refined the Shift Manager `ApprovalsScreen` by removing the "My Logs" redundant tab block layout. Integrated native Android system notification support by adding the `POST_NOTIFICATIONS` permission block to the manifest. Created a singleton `NotificationHelper` and injected local state observers in `MainActivity` to automatically trigger high-priority push notifications across the device globally whenever an SOS signal or a new master broadcast message is detected in the centralized mock repository. |
| `2026-07-16T12:00:00Z` | AI | `/app/src/main/java/com/example/MainActivity.kt`, `/app/src/main/java/com/example/ui/theme/Color.kt`, `/app/src/main/java/com/example/DashboardComponents.kt` | Completed Master Admin Dashboard UI presentation-layer redesign. Unified hardcoded hex values in the bottom navigation into `Color.kt` tokens (`NalcoNavBarBg`, `NalcoAccentOrange`, etc.). Added a `NalcoSpacing` scale in `Theme.kt`. Consolidated the 4 Operational Hub actions into a reusable `HubCard` composable. Made the Real-Time Feed interactive with row-specific routing and density, capping it to the most recent 4 items with a new "View all" (`feed:all`) expanded view route. Added native Compose Vico-style `SnapshotChartSection` bridging the Hub and Feed with live aggregated pie/bar charts. |
| `2026-07-16T13:00:00Z` | AI | `/app/src/main/java/com/example/model/LeaveModels.kt`, `/app/src/main/java/com/example/logic/LeaveCalculationEngine.kt`, `/app/src/main/java/com/example/logic/LeaveValidator.kt` | Added Phase A core data blueprint for the hierarchical leave management system. Resolved `LeaveStatus` naming conflict by transitioning the legacy `Leave.kt` type to `LegacyLeaveStatus`. Successfully integrated RBAC enumerations, balance inspection ledgers, and a statutory leave reduction calculator. |
