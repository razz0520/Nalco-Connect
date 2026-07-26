package com.example.logic

import com.example.model.DetailedLeaveBalance
import com.example.model.LeaveType

object LeaveValidator {
    fun isLeaveAdmissible(balance: DetailedLeaveBalance, leaveType: LeaveType, requestedDays: Int): Boolean {
        if (requestedDays <= 0) return false
        return when (leaveType) {
            LeaveType.CL -> requestedDays <= balance.casualCount
            LeaveType.RH -> requestedDays <= balance.restrictedCount
            LeaveType.EL -> requestedDays <= balance.earnedCount
            LeaveType.HPL -> requestedDays <= balance.halfPayCount
            LeaveType.COMMUTED -> requestedDays <= balance.halfPayCount // Debited from HPL pool
            LeaveType.CCL -> requestedDays <= balance.childCareCount
        }
    }
}
