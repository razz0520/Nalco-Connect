package com.example.model

/**
 * Data model for Attendance Logs and Regularization Requests.
 */
data class AttendanceLog(
    val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val department: String = "",
    val type: String = "PUNCH_IN", // PUNCH_IN, PUNCH_OUT
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Present", // Present, Late, Absent, On Leave
    val geofenceValid: Boolean = true,
    val geofenceLocation: String = "Angul Sector 1 - Plant Gate 2",
    val deviceHash: String = "DEV-8849-X92",
    val regularizationRequested: Boolean = false,
    val regularizationReason: String = "",
    val regularizationStatus: String = "NONE", // NONE, PENDING, APPROVED, REJECTED
    val regularizationReviewNote: String = ""
)

/**
 * Data model for Leave Applications and Quota Tracking.
 */
data class LeaveRequest(
    val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val department: String = "",
    val leaveType: String = "Casual Leave", // Casual Leave, Sick Leave, Earned Leave
    val startDate: String = "",
    val endDate: String = "",
    val totalDays: Int = 1,
    val reason: String = "",
    val status: String = "PENDING_MANAGER_APPROVAL", // PENDING_MANAGER_APPROVAL, PENDING_ADMIN_APPROVAL, APPROVED, REJECTED
    val managerComment: String = "",
    val appliedAt: Long = System.currentTimeMillis(),
    val executiveOverride: Boolean = false,
    val applicantRole: String = "EMPLOYEE", // EMPLOYEE or MANAGER
    val employeeManagerId: String = "M201"
)

/**
 * Data model for Employee Leave Quotas.
 */
data class LeaveBalanceQuota(
    val uid: String = "",
    val casualQuota: Int = 12,
    val sickQuota: Int = 10,
    val earnedQuota: Int = 20
)

/**
 * Data model for Emergency SOS Alerts.
 */
data class SosIncidentAlert(
    val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val department: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val gpsCoordinates: String = "20.8415° N, 85.1524° E",
    val locationName: String = "Bauxite Refinery - Sector C3",
    val status: String = "ACTIVE", // ACTIVE, RESPONDING, RESOLVED
    val respondingManager: String = "",
    val resolutionNotes: String = "",
    val priority: String = "HIGH_CRITICAL"
)

/**
 * Data model for Grievances with Anonymous Filing support.
 */
data class GrievanceTicket(
    val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val department: String = "",
    val category: String = "Workplace Facility", // Workplace Facility, Safety Concern, Ethics, Management
    val description: String = "",
    val isAnonymous: Boolean = false,
    val status: String = "SUBMITTED", // SUBMITTED, IN_REVIEW, ESCALATED, RESOLVED
    val assignedManager: String = "",
    val escalatedToAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val resolutionNotes: String = "",
    val slaHoursRemaining: Int = 48
)

/**
 * Data model for Housing Quarter Allotments & Tickets.
 */
data class HousingQuarterTicket(
    val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val quarterNumber: String = "",
    val quarterType: String = "Type-B Quarter (2 BHK)",
    val sectorArea: String = "Sector 1 - Nalco Nagar",
    val priorityTag: String = "Standard Allocation",
    val requestType: String = "ALLOTMENT", // ALLOTMENT, MAINTENANCE
    val category: String = "Quarter Allotment",
    val description: String = "",
    val urgency: String = "NORMAL", // NORMAL, URGENT, EMERGENCY
    val status: String = "UNDER_MASTER_ADMIN_REVIEW", // SUBMITTED, UNDER_MASTER_ADMIN_REVIEW, ALLOTTED, APPROVED, REJECTED
    val costEstimate: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val resolutionNotes: String = ""
)

/**
 * Data model for Shift Policies & Rules.
 */
data class SystemPolicyConfig(
    val gracePeriodMinutes: Int = 15,
    val lateThresholdTime: String = "09:15 AM",
    val overtimeThresholdHours: Int = 8,
    val yearlyCasualQuota: Int = 12,
    val yearlySickQuota: Int = 10,
    val yearlyEarnedQuota: Int = 20,
    val carryForwardAllowed: Boolean = true
)
