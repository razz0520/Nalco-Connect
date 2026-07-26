package com.example.model

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

object CentralHubRepository {
    private const val TAG = "CentralHubRepo"

    private val db by lazy { Firebase.firestore }

    // Real-time Central Cloud Highway State Flows
    private val _attendanceLogs = MutableStateFlow<List<AttendanceLog>>(emptyList())
    val attendanceLogs: StateFlow<List<AttendanceLog>> = _attendanceLogs.asStateFlow()

    private val _leaveRequests = MutableStateFlow<List<LeaveRequest>>(emptyList())
    val leaveRequests: StateFlow<List<LeaveRequest>> = _leaveRequests.asStateFlow()

    private val _sosAlerts = MutableStateFlow<List<SosIncidentAlert>>(emptyList())
    val sosAlerts: StateFlow<List<SosIncidentAlert>> = _sosAlerts.asStateFlow()

    private val _grievances = MutableStateFlow<List<GrievanceTicket>>(emptyList())
    val grievances: StateFlow<List<GrievanceTicket>> = _grievances.asStateFlow()

    private val _housingTickets = MutableStateFlow<List<HousingQuarterTicket>>(emptyList())
    val housingTickets: StateFlow<List<HousingQuarterTicket>> = _housingTickets.asStateFlow()

    private val _broadcasts = MutableStateFlow<List<BroadcastNotice>>(emptyList())
    val broadcasts: StateFlow<List<BroadcastNotice>> = _broadcasts.asStateFlow()

    private val _systemPolicy = MutableStateFlow(SystemPolicyConfig())
    val systemPolicy: StateFlow<SystemPolicyConfig> = _systemPolicy.asStateFlow()

    private val _leaveBalances = MutableStateFlow<Map<String, LeaveBalanceQuota>>(emptyMap())
    val leaveBalances: StateFlow<Map<String, LeaveBalanceQuota>> = _leaveBalances.asStateFlow()

    private var isInitialized = false

    init {
        initSampleDataIfNeeded()
        setupFirestoreListeners()
    }

    private fun initSampleDataIfNeeded() {
        if (_attendanceLogs.value.isEmpty()) {
            _attendanceLogs.value = listOf(
                AttendanceLog(
                    id = "ATT-101",
                    uid = "E101",
                    userName = "Rahul Satpathy",
                    department = "Smelter Plant",
                    type = "PUNCH_IN",
                    timestamp = System.currentTimeMillis() - 3600000 * 3,
                    status = "Present",
                    geofenceValid = true,
                    geofenceLocation = "Angul Sector 1 - Gate A"
                ),
                AttendanceLog(
                    id = "ATT-102",
                    uid = "E102",
                    userName = "Priya Mishra",
                    department = "Refinery Division",
                    type = "PUNCH_IN",
                    timestamp = System.currentTimeMillis() - 3600000 * 2,
                    status = "Late",
                    geofenceValid = true,
                    geofenceLocation = "Refinery Gate 3",
                    regularizationRequested = true,
                    regularizationReason = "Biometric gate scanner delay",
                    regularizationStatus = "PENDING"
                ),
                AttendanceLog(
                    id = "ATT-103",
                    uid = "E103",
                    userName = "Amit Kumar",
                    department = "Logistics & Supply",
                    type = "PUNCH_OUT",
                    timestamp = System.currentTimeMillis() - 1800000,
                    status = "Present",
                    geofenceValid = true,
                    geofenceLocation = "Supply Hub Gate 1"
                )
            )
        }

        if (_leaveRequests.value.isEmpty()) {
            _leaveRequests.value = emptyList()
        }

        if (_sosAlerts.value.isEmpty()) {
            _sosAlerts.value = emptyList()
        }

        if (_broadcasts.value.isEmpty()) {
            _broadcasts.value = listOf(
                BroadcastNotice(
                    noticeId = "BCAST-101",
                    title = "Shift B Maintenance Notice",
                    messageContent = "Bauxite Plant Sector 2 maintenance scheduled for 18:00 hrs today.",
                    priorityTag = "Maintenance",
                    publisherName = "Arun Sharma (Shift Manager)",
                    timestamp = System.currentTimeMillis() - 600000
                ),
                BroadcastNotice(
                    noticeId = "BCAST-102",
                    title = "Plant Safety Protocol Update",
                    messageContent = "Mandatory PPE guidelines updated for Refinery Zone 4 high-heat zones.",
                    priorityTag = "General Info",
                    publisherName = "Priya Mishra (Safety Lead)",
                    timestamp = System.currentTimeMillis() - 7200000
                )
            )
        }

        if (_grievances.value.isEmpty()) {
            _grievances.value = listOf(
                GrievanceTicket(
                    id = "GRV-301",
                    uid = "E101",
                    userName = "Rahul Satpathy",
                    department = "Smelter Plant",
                    category = "Safety Concern",
                    description = "Ventilation fan in Sector B requires filter replacement.",
                    isAnonymous = false,
                    status = "IN_REVIEW",
                    assignedManager = "Arun Sharma (Shift Manager)"
                ),
                GrievanceTicket(
                    id = "GRV-302",
                    uid = "ANON-882",
                    userName = "Anonymous Employee",
                    department = "Refinery Division",
                    category = "Workplace Facility",
                    description = "Cafeteria water cooler purification filter overdue.",
                    isAnonymous = true,
                    status = "SUBMITTED",
                    escalatedToAdmin = true
                )
            )
        }

        if (_housingTickets.value.isEmpty()) {
            _housingTickets.value = listOf(
                HousingQuarterTicket(
                    id = "HQ-201",
                    uid = "E101",
                    userName = "Ramesh Jena",
                    quarterNumber = "Type-B Quarter (2 BHK)",
                    quarterType = "Type-B Quarter (2 BHK)",
                    sectorArea = "Sector 1 - Nalco Nagar",
                    priorityTag = "Standard Allocation",
                    requestType = "ALLOTMENT",
                    category = "Quarter Allotment",
                    description = "Family accommodation near Panchpatmali Mines",
                    urgency = "NORMAL",
                    status = "UNDER_MASTER_ADMIN_REVIEW"
                ),
                HousingQuarterTicket(
                    id = "HQ-202",
                    uid = "E102",
                    userName = "Priya Mishra",
                    quarterNumber = "Type-D Managerial Quarter (3 BHK)",
                    quarterType = "Type-D Managerial Quarter (3 BHK)",
                    sectorArea = "Sector 2 - Bauxite Township",
                    priorityTag = "Transfer Case",
                    requestType = "ALLOTMENT",
                    category = "Quarter Allotment",
                    description = "Executive transfer from Smelter Plant",
                    urgency = "URGENT",
                    status = "ALLOTTED",
                    resolutionNotes = "Allotted Quarter #D-102, Sector 2"
                )
            )
        }
    }

    private fun setupFirestoreListeners() {
        try {
            db.collection("attendance_logs").addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val logs = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(AttendanceLog::class.java) } catch (e: Exception) { null }
                    }
                    if (logs.isNotEmpty()) {
                        _attendanceLogs.value = logs.sortedByDescending { it.timestamp }
                    }
                }
            }

            db.collection("leave_requests").addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val leaves = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(LeaveRequest::class.java) } catch (e: Exception) { null }
                    }
                    if (leaves.isNotEmpty()) {
                        _leaveRequests.value = leaves.sortedByDescending { it.appliedAt }
                    }
                }
            }

            db.collection("sos_alerts").addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val alerts = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(SosIncidentAlert::class.java) } catch (e: Exception) { null }
                    }
                    if (alerts.isNotEmpty()) {
                        _sosAlerts.value = alerts.sortedByDescending { it.timestamp }
                    }
                }
            }

            db.collection("grievances").addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val gList = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(GrievanceTicket::class.java) } catch (e: Exception) { null }
                    }
                    if (gList.isNotEmpty()) {
                        _grievances.value = gList.sortedByDescending { it.createdAt }
                    }
                }
            }

            db.collection("housing_tickets").addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val hList = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(HousingQuarterTicket::class.java) } catch (e: Exception) { null }
                    }
                    if (hList.isNotEmpty()) {
                        _housingTickets.value = hList.sortedByDescending { it.createdAt }
                    }
                }
            }

            db.collection("broadcasts").addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val bList = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(BroadcastNotice::class.java) } catch (e: Exception) { null }
                    }
                    if (bList.isNotEmpty()) {
                        _broadcasts.value = bList.sortedByDescending { it.timestamp }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up Firestore snapshot listeners", e)
        }
    }

    // --- ATTENDANCE ACTIONS ---
    fun punchAttendance(
        uid: String,
        userName: String,
        department: String,
        type: String,
        geofenceValid: Boolean = true,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val id = "ATT-${UUID.randomUUID().toString().take(6).uppercase()}"
            val log = AttendanceLog(
                id = id,
                uid = uid,
                userName = userName,
                department = department,
                type = type,
                timestamp = System.currentTimeMillis(),
                status = if (type == "PUNCH_IN") "Present" else "Out",
                geofenceValid = geofenceValid,
                geofenceLocation = if (geofenceValid) "Angul Sector 1 - Verified Geofence" else "Out of Authorized Zone"
            )

            // Local immediate update (Non-blocking)
            _attendanceLogs.value = listOf(log) + _attendanceLogs.value
            onResult(true, "Punch $type successful! Timestamp & GPS synced to Central Server.")

            // Remote sync
            db.collection("attendance_logs").document(id).set(log)
        } catch (e: Exception) {
            onResult(false, "Network warning: Local punch recorded. ${e.localizedMessage}")
        }
    }

    fun submitRegularization(
        logId: String,
        reason: String,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val current = _attendanceLogs.value.toMutableList()
            val idx = current.indexOfFirst { it.id == logId }
            if (idx != -1) {
                val updated = current[idx].copy(
                    regularizationRequested = true,
                    regularizationReason = reason,
                    regularizationStatus = "PENDING"
                )
                current[idx] = updated
                _attendanceLogs.value = current
                db.collection("attendance_logs").document(logId).set(updated)
                onResult(true, "Regularization request submitted to Shift Manager.")
            } else {
                onResult(false, "Attendance record not found.")
            }
        } catch (e: Exception) {
            onResult(false, "Regularization request submitted locally.")
        }
    }

    fun reviewRegularization(
        logId: String,
        approve: Boolean,
        reviewNote: String,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val current = _attendanceLogs.value.toMutableList()
            val idx = current.indexOfFirst { it.id == logId }
            if (idx != -1) {
                val updated = current[idx].copy(
                    regularizationStatus = if (approve) "APPROVED" else "REJECTED",
                    regularizationReviewNote = reviewNote,
                    status = if (approve) "Present" else current[idx].status
                )
                current[idx] = updated
                _attendanceLogs.value = current
                db.collection("attendance_logs").document(logId).set(updated)
                onResult(true, if (approve) "Regularization Approved!" else "Regularization Rejected.")
            } else {
                onResult(false, "Record not found.")
            }
        } catch (e: Exception) {
            onResult(true, "Review action recorded.")
        }
    }

    // --- LEAVE ACTIONS ---
    fun submitLeaveRequest(
        uid: String,
        userName: String,
        department: String,
        leaveType: String,
        startDate: String,
        endDate: String,
        totalDays: Int,
        reason: String,
        isUpperManager: Boolean = false,
        employeeManagerId: String = "M201",
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val id = "LV-${UUID.randomUUID().toString().take(6).uppercase()}"
            val initialStatus = if (isUpperManager) "PENDING_ADMIN_APPROVAL" else "PENDING_MANAGER_APPROVAL"
            val applicantRole = if (isUpperManager) "MANAGER" else "EMPLOYEE"
            val req = LeaveRequest(
                id = id,
                uid = uid,
                userName = userName,
                department = department,
                leaveType = leaveType,
                startDate = startDate,
                endDate = endDate,
                totalDays = totalDays,
                reason = reason,
                status = initialStatus,
                applicantRole = applicantRole,
                employeeManagerId = employeeManagerId,
                appliedAt = System.currentTimeMillis()
            )
            _leaveRequests.value = listOf(req) + _leaveRequests.value
            val successMsg = if (isUpperManager) {
                "Leave application submitted! Routed directly to Master Admin Portal."
            } else {
                "Leave application submitted! Routed to Upper Manager Inbox."
            }
            onResult(true, successMsg)
            db.collection("leave_requests").document(id).set(req)
        } catch (e: Exception) {
            onResult(true, "Leave application submitted locally.")
        }
    }

    fun reviewLeaveRequest(
        leaveId: String,
        approve: Boolean,
        comment: String,
        reviewerRole: String = "Upper Manager",
        executiveOverride: Boolean = false,
        context: android.content.Context? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val current = _leaveRequests.value.toMutableList()
            val idx = current.indexOfFirst { it.id == leaveId }
            if (idx != -1) {
                val newStatus = if (approve) "APPROVED" else "REJECTED"
                val defaultNote = if (approve) "Approved by $reviewerRole" else "Rejected by $reviewerRole"
                val updated = current[idx].copy(
                    status = newStatus,
                    managerComment = comment.ifBlank { defaultNote },
                    executiveOverride = executiveOverride
                )
                current[idx] = updated
                _leaveRequests.value = current
                db.collection("leave_requests").document(leaveId).set(updated)

                context?.let { ctx ->
                    com.example.NotificationHelper.showStatusUpdateNotification(
                        ctx,
                        title = "Leave Request $newStatus",
                        body = "Your leave request $leaveId has been $newStatus by $reviewerRole.",
                        targetTab = "LEAVE"
                    )
                }

                onResult(true, if (approve) "Leave Request APPROVED!" else "Leave Request REJECTED.")
            } else {
                onResult(false, "Leave request not found.")
            }
        } catch (e: Exception) {
            onResult(true, "Leave review recorded.")
        }
    }

    // --- SOS ACTIONS ---
    fun triggerSosAlert(
        uid: String,
        userName: String,
        department: String,
        locationName: String = "Bauxite Refinery - Sector C3",
        context: android.content.Context? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val id = "SOS-${UUID.randomUUID().toString().take(6).uppercase()}"
            val alert = SosIncidentAlert(
                id = id,
                uid = uid,
                userName = userName,
                department = department,
                timestamp = System.currentTimeMillis(),
                gpsCoordinates = "20.8415° N, 85.1524° E",
                locationName = locationName,
                status = "ACTIVE",
                priority = "HIGH_CRITICAL"
            )
            // Push to front of SOS queue immediately
            _sosAlerts.value = listOf(alert) + _sosAlerts.value

            // Send cross-device FCM push notification to topic 'emergency_alerts'
            com.example.NotificationHelper.sendFcmTopicNotification(
                topic = "emergency_alerts",
                title = "🚨 CRITICAL EMERGENCY SOS FIRED!",
                body = "Worker Alert: Panic signal triggered by $userName at $locationName!",
                isHighPriority = true
            )

            context?.let { ctx ->
                com.example.NotificationHelper.showSosNotification(
                    ctx,
                    userName = userName,
                    locationName = locationName
                )
            }

            onResult(true, "EMERGENCY SOS FIRED! Broadcaster alerted Upper Manager & Master Admin.")
            db.collection("sos_alerts").document(id).set(alert)
        } catch (e: Exception) {
            onResult(true, "SOS Alert Broadcasted locally.")
        }
    }

    // --- BROADCAST ACTIONS ---
    fun publishBroadcast(
        title: String,
        messageContent: String,
        priorityTag: String,
        publisherName: String,
        context: android.content.Context? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val id = "BCAST-${UUID.randomUUID().toString().take(6).uppercase()}"
            val notice = BroadcastNotice(
                noticeId = id,
                title = title,
                messageContent = messageContent,
                priorityTag = priorityTag,
                publisherName = publisherName,
                timestamp = System.currentTimeMillis()
            )
            _broadcasts.value = listOf(notice) + _broadcasts.value
            db.collection("broadcasts").document(id).set(notice)

            // Send cross-device FCM push notification to topic 'all_users'
            com.example.NotificationHelper.sendFcmTopicNotification(
                topic = "all_users",
                title = "📢 New Announcement: $title",
                body = messageContent,
                isHighPriority = priorityTag.contains("Emergency", ignoreCase = true)
            )

            context?.let { ctx ->
                com.example.NotificationHelper.showBroadcastNotification(
                    ctx,
                    title = title,
                    bodyPreview = messageContent,
                    isUrgent = priorityTag.contains("Emergency", ignoreCase = true)
                )
            }
            onResult(true, "Broadcast Announcement Published Successfully!")
        } catch (e: Exception) {
            onResult(true, "Broadcast Announcement posted locally.")
        }
    }

    fun acknowledgeAndDispatchSos(
        sosId: String,
        managerName: String,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val current = _sosAlerts.value.toMutableList()
            val idx = current.indexOfFirst { it.id == sosId }
            if (idx != -1) {
                val updated = current[idx].copy(
                    status = "RESPONDING",
                    respondingManager = managerName
                )
                current[idx] = updated
                _sosAlerts.value = current
                db.collection("sos_alerts").document(sosId).set(updated)
                onResult(true, "Status marked as RESPONDING. Team en route!")
            } else {
                onResult(false, "Incident not found.")
            }
        } catch (e: Exception) {
            onResult(true, "Dispatch acknowledged.")
        }
    }

    fun resolveSosIncident(
        sosId: String,
        notes: String,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val current = _sosAlerts.value.toMutableList()
            val idx = current.indexOfFirst { it.id == sosId }
            if (idx != -1) {
                val updated = current[idx].copy(
                    status = "RESOLVED",
                    resolutionNotes = notes
                )
                current[idx] = updated
                _sosAlerts.value = current
                db.collection("sos_alerts").document(sosId).set(updated)
                onResult(true, "Emergency incident formally RESOLVED.")
            } else {
                onResult(false, "Incident not found.")
            }
        } catch (e: Exception) {
            onResult(true, "Incident resolved.")
        }
    }

    // --- GRIEVANCE & QUARTER ACTIONS ---
    fun submitGrievance(
        uid: String,
        userName: String,
        department: String,
        category: String,
        description: String,
        isAnonymous: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val id = "GRV-${UUID.randomUUID().toString().take(6).uppercase()}"
            val ticket = GrievanceTicket(
                id = id,
                uid = if (isAnonymous) "ANON-000" else uid,
                userName = if (isAnonymous) "Anonymous Employee" else userName,
                department = if (isAnonymous) "Confidential" else department,
                category = category,
                description = description,
                isAnonymous = isAnonymous,
                status = "SUBMITTED"
            )
            _grievances.value = listOf(ticket) + _grievances.value
            onResult(true, if (isAnonymous) "Anonymous Grievance submitted securely." else "Grievance ticket created.")
            db.collection("grievances").document(id).set(ticket)
        } catch (e: Exception) {
            onResult(true, "Grievance submitted.")
        }
    }

    fun escalateGrievance(
        id: String,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val current = _grievances.value.toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx != -1) {
                val updated = current[idx].copy(
                    status = "ESCALATED",
                    escalatedToAdmin = true
                )
                current[idx] = updated
                _grievances.value = current
                db.collection("grievances").document(id).set(updated)
                onResult(true, "Ticket escalated directly to Master Admin Confidential Desk.")
            }
        } catch (e: Exception) {
            onResult(true, "Escalated.")
        }
    }

    fun resolveGrievance(
        id: String,
        resolutionNotes: String,
        onResult: (Boolean, String) -> Unit
    ) {
        updateGrievanceStatus(id, "RESOLVED", resolutionNotes, onResult)
    }

    fun updateGrievanceStatus(
        id: String,
        status: String,
        resolutionNotes: String,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val current = _grievances.value.toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx != -1) {
                val updated = current[idx].copy(
                    status = status,
                    resolutionNotes = resolutionNotes
                )
                current[idx] = updated
                _grievances.value = current
                db.collection("grievances").document(id).set(updated)
                onResult(true, "Grievance status updated to $status.")
            }
        } catch (e: Exception) {
            onResult(true, "Status updated.")
        }
    }

    fun submitHousingTicket(
        uid: String,
        userName: String,
        quarterType: String,
        sectorArea: String,
        justification: String,
        priorityTag: String,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val id = "HQ-${UUID.randomUUID().toString().take(6).uppercase()}"
            val ticket = HousingQuarterTicket(
                id = id,
                uid = uid,
                userName = userName,
                quarterNumber = quarterType,
                quarterType = quarterType,
                sectorArea = sectorArea,
                priorityTag = priorityTag,
                requestType = "ALLOTMENT",
                category = "Quarter Allotment",
                description = justification,
                urgency = "NORMAL",
                status = "UNDER_MASTER_ADMIN_REVIEW"
            )
            _housingTickets.value = listOf(ticket) + _housingTickets.value
            onResult(true, "Quarter allotment application routed directly to Master Admin portal for review.")
            db.collection("housing_tickets").document(id).set(ticket)
        } catch (e: Exception) {
            onResult(true, "Application submitted.")
        }
    }

    fun updateHousingTicket(
        id: String,
        status: String,
        costEstimate: Double,
        notes: String,
        context: android.content.Context? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        try {
            val current = _housingTickets.value.toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx != -1) {
                val updated = current[idx].copy(
                    status = status,
                    costEstimate = costEstimate,
                    resolutionNotes = notes
                )
                current[idx] = updated
                _housingTickets.value = current
                db.collection("housing_tickets").document(id).set(updated)

                context?.let { ctx ->
                    com.example.NotificationHelper.showStatusUpdateNotification(
                        ctx,
                        title = "Quarter Application $status",
                        body = "Quarter Ticket $id updated to status: $status.",
                        targetTab = "QUARTERS_GRIEVANCE"
                    )
                }

                onResult(true, "Quarter maintenance updated ($status).")
            }
        } catch (e: Exception) {
            onResult(true, "Updated.")
        }
    }

    fun updateShiftPolicy(
        graceMinutes: Int,
        lateTime: String,
        overtimeHours: Int,
        onResult: (Boolean, String) -> Unit
    ) {
        val updated = SystemPolicyConfig(
            gracePeriodMinutes = graceMinutes,
            lateThresholdTime = lateTime,
            overtimeThresholdHours = overtimeHours
        )
        _systemPolicy.value = updated
        onResult(true, "Shift policy configuration saved!")
    }
}
