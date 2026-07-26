package com.example.logic

import com.example.model.LeaveType
import java.time.LocalDate
import java.time.DayOfWeek

object LeaveCalculationEngine {
    fun calculateDeductibleDays(startDate: LocalDate, endDate: LocalDate, leaveType: LeaveType): Int {
        if (startDate.isAfter(endDate)) return 0
        
        var totalDeductible = 0
        var currentCursor = startDate

        while (!currentCursor.isAfter(endDate)) {
            when (leaveType) {
                LeaveType.CL, LeaveType.RH -> {
                    // Central PSU Rule: Exclude Sundays from deduction blocks
                    if (currentCursor.dayOfWeek != DayOfWeek.SUNDAY) {
                        totalDeductible++
                    }
                }
                else -> {
                    totalDeductible++
                }
            }
            currentCursor = currentCursor.plusDays(1)
        }
        
        return if (leaveType == LeaveType.COMMUTED) totalDeductible * 2 else totalDeductible
    }
}
