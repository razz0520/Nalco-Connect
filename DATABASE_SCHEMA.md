# NALCO CONNECT — NoSQL Database Schema & Localization Blueprint

This document specifies the core Firestore database schema design, localization strategies, and role-based access control (RBAC) rules for **NALCO CONNECT**.

---

## 1. System Role Hierarchy & Prefix Validation

The application utilizes a secure three-tier RBAC system. Security is validated at both the client application level and via server-side database rules by inspecting the **Employee ID Prefix**:

| Tier | Role Title | Case-Sensitive Prefix | Validation Regex | Typical Example | Operational Permissions |
|:---|:---|:---:|:---|:---|:---|
| **Tier 1** | **Regular Employee** | `E` | `^E\d{3,}$` | `E1042` | Access sandboxed to personal data (Attendance, Leaves, Complaints, SOS). |
| **Tier 2** | **Shift Manager** | `S` | `^S\d{3,}$` | `S2081` | Department-wide read/update capabilities for operations. |
| **Tier 3** | **Master Admin** | `M` | `^M\d{3,}$` | `M3002` | Global database read/write access. Configuration control. |

---

## 2. NoSQL Collection Schema Design

### Collection 1: `/users`
Stores user identity profiles, administrative designations, and localized preferences.
*   **Path:** `/users/{uid}` (where `uid` matches the Employee ID prefix standard, e.g., `E0105`, `S0204`, `M0001`).

| Field Name | Type | Description / Validation | Multi-Language Localization Rules |
|:---|:---|:---|:---|
| `uid` | String | Unique Firebase auth UID (matches Employee ID). | System Identifier |
| `employeeId` | String | Case-sensitive pattern matching standard. | Read-Only key |
| `name` | String | Full name of the worker. | Rendered in native script if requested |
| `role` | String | One of: `Regular Employee`, `Shift Manager`, `Master Admin` | Translated dynamically using key: `role_regular_employee`, `role_shift_manager`, `role_master_admin` |
| `designation` | String | Job title (e.g., `Operations Helper`, `Process Engineer`). | Translated dynamically using key: `designation_helper`, `designation_engineer` |
| `department` | String | One of: `Smelter Plant`, `Captive Power Plant`, `Alumina Refinery`, `Mines Division` | Translated dynamically using key: `dept_smelter`, `dept_cpp`, `dept_refinery`, `dept_mining` |
| `geofence_center` | Map | Latitude and Longitude values of assigned work location. | Coordinates |
| `preferred_language` | String | Language code: `EN` (English), `HI` (Hindi), or `OR` (Odia). | Native language configuration key |
| `created_at` | Timestamp | Account creation timestamp. | Standard UTC Iso8601 formatting |

---

### Collection 2: `/attendance`
Keeps track of daily clock-in/out times, validation status, and geofence telemetry inside refinery/mines boundary lines.
*   **Path:** `/attendance/{attendanceId}` (where `attendanceId` is generated as `{uid}_{YYYYMMDD}`).

| Field Name | Type | Description / Validation | Multi-Language Localization Rules |
|:---|:---|:---|:---|
| `attendanceId` | String | Compound Document ID key: `E1042_20260707`. | System Key |
| `uid` | String | Refers to corresponding document in `/users`. | System Key |
| `timestamp_in` | Timestamp | Daily clock-in timestamp. | Date and Time representation based on locale |
| `timestamp_out` | Timestamp | Daily clock-out timestamp (nullable). | Date and Time representation based on locale |
| `status` | String | One of: `Present`, `Absent`, `On Leave`. | Localized using key: `status_present`, `status_absent`, `status_on_leave` |
| `geofence_valid` | Boolean | `true` if coordinates were validated inside factory boundaries. | Localized status tag: `geofence_valid`, `geofence_invalid` |
| `device_metadata` | Map | Device brand, model, and OS version. | Telemetry data |

---

### Collection 3: `/leaves`
Manages leaves request pipelines, balance tallies, and validation status workflows.
*   **Path:** `/leaves/{leaveId}` (where `leaveId` is a generated UUID).

| Field Name | Type | Description / Validation | Multi-Language Localization Rules |
|:---|:---|:---|:---|
| `leaveId` | String | Document identifier key. | System Key |
| `uid` | String | Requester user identifier. | System Key |
| `type` | String | One of: `Casual Leave`, `Medical Leave`, `Earned Leave`. | Localized types |
| `start_date` | Timestamp | Starting date of the leave. | Date formatting per locale |
| `end_date` | Timestamp | Ending date of the leave. | Date formatting per locale |
| `status` | String | One of: `Pending Approval`, `Approved`, `Rejected`. | Localized using key: `status_pending`, `status_approved`, `status_rejected` |
| `balance_tallies` | Map | Remaining leave days split by category (e.g., `{casual: 12, medical: 8}`). | Number counts |
| `approving_manager_id` | String | UID of the Shift Manager ('S') or Admin ('M') who approved. | System Key |
| `rejection_reason` | String | Reason for rejection if status is Rejected. | Plaintext string |

---

### Collection 4: `/complaints`
A workflow pipeline for site grievance submissions (safety, machinery, infrastructure).
*   **Path:** `/complaints/{complaintId}` (where `complaintId` is a generated UUID).

| Field Name | Type | Description / Validation | Multi-Language Localization Rules |
|:---|:---|:---|:---|
| `complaintId` | String | Document identifier key. | System Key |
| `uid` | String | ID of the complainant. | System Key |
| `category` | String | One of: `Civil Maintenance`, `Electrical Maintenance`, `Plumbing Works`. | Localized using key: `category_civil`, `category_electrical`, `category_plumbing` |
| `description` | String | User-supplied grievance summary. | Input translated dynamically or displayed in native script |
| `native_image_storage_url` | String | Firebase Storage URL for captured image evidence. | Media resource |
| `status` | String | One of: `Pending Approval`, `In Progress`, `Resolved`. | Localized status key |
| `updated_at` | Timestamp | Last modification timestamp. | Date and Time representation |

---

### Collection 5: `/emergency_tokens`
High-priority industrial distress alerts with dynamic geo-tracking telemetry.
*   **Path:** `/emergency_tokens/{tokenId}` (where `tokenId` is a generated UUID).

| Field Name | Type | Description / Validation | Multi-Language Localization Rules |
|:---|:---|:---|:---|
| `tokenId` | String | SOS token identifier key. | System Key |
| `uid` | String | Requester ID in danger. | System Key |
| `timestamp` | Timestamp | SOS initiation time. | Urgent localized date/time alert |
| `live_location` | GeoPoint | Real-time latitude/longitude coordinates of the worker. | High-precision coordinates |
| `status` | String | One of: `Active Response`, `Resolved`. | Localized alert status: `status_active`, `status_resolved` |

---

## 3. Multi-Language Localization Keys Configuration

Localized strings reside inside separate resource files to support the three primary target languages (English, Hindi, Odia) seamlessly:

### Translation Source Keys Configuration Mapping Table

| String resource ID | English Value (EN) | Hindi Value (HI) | Odia Value (OR) |
|:---|:---|:---|:---|
| `app_name` | NALCO CONNECT | NALCO CONNECT | NALCO CONNECT |
| `role_regular_employee` | Regular Employee | नियमित कर्मचारी | ସାଧାରଣ କର୍ମଚାରୀ |
| `role_shift_manager` | Shift Manager | शिफ्ट प्रबंधक | ସିଫ୍ଟ ମ୍ୟାନେଜର |
| `role_master_admin` | Master Admin | मुख्य प्रशासक | ମାଞ୍ଜର ଆଡମିନ |
| `dept_smelter` | Smelter Plant | स्मेल्टर संयंत्र | ସ୍ମେଲଟର ପ୍ଲାଣ୍ଟ |
| `dept_cpp` | Captive Power Plant | कैप्टिव पावर प्लांट | କ୍ୟାପ୍ଟିଭ୍ ପାୱାର ପ୍ଲାଣ୍ଟ |
| `dept_refinery` | Alumina Refinery | एल्युमिना रिफाइनरी | ଆଲୁମିନା ରିଫାଇନେରୀ |
| `dept_mining` | Mines Division | खान प्रभाग | ମାଇନ୍ସ ଡିଭିଜନ |
| `status_present` | Present | उपस्थित | ଉପସ୍ଥିତ |
| `status_absent` | Absent | अनुपस्थित | ଅନୁପସ୍ଥିତ |
| `status_on_leave` | On Leave | छुट्टी पर | ଛୁଟିରେ |
| `geofence_valid` | Geofence Verified | जियोफेंस सत्यापित | ଜିଓଫେନ୍ସ ସତ୍ୟାପିତ |
| `geofence_invalid` | Outside Geofence | जियोफेंस के बाहर | ଜିଓଫେନ୍ସ ବାହାରେ |
| `category_civil` | Civil Maintenance | सिविल रखरखाव | ସିଭିଲ୍ ରକ୍ଷଣାବେକ୍ଷଣ |
| `category_electrical` | Electrical Maintenance | विद्युत रखरखाव | ବୈଦ୍ୟୁତିକ ରକ୍ଷଣାବେକ୍ଷଣ |
| `category_plumbing` | Plumbing Works | नलसाजी कार्य | ପ୍ଲମ୍ବିଂ କାର୍ଯ୍ୟ |
| `err_invalid_employee_id`| Invalid Employee ID... | अमान्य कर्मचारी आईडी... | ଅମାନ୍ୟ କର୍ମଚାରୀ ଆଇଡି... |
| `err_unauthorized` | Access Denied. | पहुंच अस्वीकृत। | ପ୍ରବେଶ ଅନୁମତି ନାହିଁ |
| `msg_emergency_triggered`| Emergency SOS Token Issued!| आपातकालीन एसओएस... | ଜରୁରୀକାଳୀନ SOS ଟୋକନ୍... |

---

## 4. Multi-Level RBAC Matrix (CRUD Security Mapping)

The following matrix documents the Firestore access rights defined in `firestore.rules`:

*   **R** = Read access
*   **C** = Create access
*   **U** = Update access
*   **D** = Delete access
*   **Dept** = Restricted solely to matching `department` fields.

| Collection Path | Regular Employee (`E...`) | Shift Manager (`S...`) | Master Admin (`M...`) |
|:---|:---:|:---:|:---:|
| `/users/{userId}` | **R / C / U** (Self Only) | **R / U** (Dept Only) | **C / R / U / D** (Global) |
| `/attendance/{id}` | **R / C / U** (Self Only) | **R / U** (Dept Only) | **C / R / U / D** (Global) |
| `/leaves/{id}` | **R / C / U** (Self Only - Pending) | **R / U** (Dept Only - Approve) | **C / R / U / D** (Global) |
| `/complaints/{id}` | **R / C / U** (Self Only) | **R / U** (Dept Only - Resolve) | **C / R / U / D** (Global) |
| `/emergency_tokens/{id}`| **R / C / U** (Self Only) | **R / U** (Global Access) | **C / R / U / D** (Global) |

---
*End of Design Specification Blueprint.*
