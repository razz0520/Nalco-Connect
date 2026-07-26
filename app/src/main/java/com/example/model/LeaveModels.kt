package com.example.model

import java.time.LocalDate

enum class LeaveType { 
    CL,       // Casual Leave (Sunday Excluded)
    RH,       // Restricted Holiday (Sunday Excluded)
    EL,       // Earned Leave (Sequential Block)
    HPL,      // Half-Pay Leave (Sequential Block)
    COMMUTED, // Commuted Leave (Debits 2x HPL, Requires Medical Certificate)
    CCL       // Child Care Leave (Sequential Block)
}

enum class LeaveStatus { 
    PENDING_MANAGER, 
    PENDING_ADMIN, 
    APPROVED, 
    REJECTED 
}

// Ledger attached to each user profile instance
data class DetailedLeaveBalance(
    var casualCount: Int = 12,
    var restrictedCount: Int = 2,
    var earnedCount: Int = 30,
    var halfPayCount: Int = 20,
    var childCareCount: Int = 730
)

// Primary leave request structure passed between roles
data class HierarchicalLeaveRequest(
    val ticketId: String = java.util.UUID.randomUUID().toString(),
    val applicantId: String,
    val applicantName: String,
    val applicantRole: String, // "EMPLOYEE" or "MANAGER"
    val leaveType: LeaveType,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val totalCalendarDays: Int,
    val deductibleDays: Int,
    var status: LeaveStatus = LeaveStatus.PENDING_MANAGER
)
