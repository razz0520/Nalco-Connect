package com.example.model

/**
 * Leave approval states.
 */
enum class LegacyLeaveStatus(val value: String) {
    PENDING("Pending Approval"),
    APPROVED("Approved"),
    REJECTED("Rejected / Closed");

    companion object {
        fun fromString(value: String): LegacyLeaveStatus {
            return entries.find { it.value.equals(value, ignoreCase = true) } 
                ?: PENDING
        }
    }
}

/**
 * Leave balance tallies split by categories.
 */
data class LeaveBalances(
    val casualLeavesLeft: Int = 12,
    val medicalLeavesLeft: Int = 8,
    val earnedLeavesLeft: Int = 15
)

/**
 * Represents a leave request application.
 */
data class Leave(
    val leaveId: String = "", // UUID key
    val uid: String = "", // Employee requesting the leave
    val type: String = "Casual Leave", // e.g. "Casual Leave", "Sick leave", "Maternity leave", "Medical leave"
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val justification: String = "",
    val status: String = LegacyLeaveStatus.PENDING.value,
    val balanceTallies: LeaveBalances = LeaveBalances(),
    val approvingManagerId: String? = null, // ID of the shift manager or admin who reviewed the request
    val rejectionReason: String? = null
)
