package com.example.model

/**
 * Attendance statuses.
 */
enum class AttendanceStatus(val value: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    PRESENT("Present"),
    ABSENT("Absent"),
    ON_LEAVE("On Leave");

    companion object {
        fun fromString(value: String): AttendanceStatus {
            return entries.find { it.value.equals(value, ignoreCase = true) } 
                ?: ABSENT
        }
    }
}

/**
 * Represents a daily clock-in/out attendance entry with Geofence verification status.
 */
data class Attendance(
    val attendanceId: String = "", // compound key of format "${uid}_${dateString}"
    val uid: String = "", // foreign key referring to /users/{uid}
    val timestampIn: Long = System.currentTimeMillis(),
    val timestampOut: Long? = null,
    val status: String = AttendanceStatus.PRESENT.value,
    val geofenceValid: Boolean = false,
    val deviceMetadata: Map<String, String> = emptyMap()
) {
    /**
     * Helper to verify if the worker has clocked out for the day.
     */
    val isClockedOut: Boolean
        get() = timestampOut != null
}
