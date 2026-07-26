package com.example.model

/**
 * Grievance categories.
 */
enum class ComplaintCategory(val value: String) {
    CIVIL("Civil Maintenance"),
    ELECTRICAL("Electrical Maintenance"),
    PLUMBING("Plumbing Works");

    companion object {
        fun fromString(value: String): ComplaintCategory {
            return entries.find { it.value.equals(value, ignoreCase = true) } 
                ?: CIVIL
        }
    }
}

/**
 * Complaint workflow status states.
 */
enum class ComplaintStatus(val value: String) {
    PENDING("Pending Approval"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    ASSIGNED_TO_CREW("Assigned to Crew"),
    ESCALATED("ESCALATED");

    companion object {
        fun fromString(value: String): ComplaintStatus {
            return entries.find { it.value.equals(value, ignoreCase = true) } 
                ?: PENDING
        }
    }
}

/**
 * Represents a worker grievance or maintenance issue reported inside NALCO plant premises.
 */
data class Complaint(
    val complaintId: String = "", // UUID key
    val uid: String = "", // Submitting user
    val category: String = ComplaintCategory.CIVIL.value,
    val description: String = "",
    val nativeImageStorageUrl: String? = null, // Path/URL to dynamic snapshot evidence
    val status: String = ComplaintStatus.PENDING.value,
    val updatedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val resolutionText: String? = null
)
