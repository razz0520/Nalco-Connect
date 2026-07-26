package com.example.model

data class QuartersRequest(
    val requestId: String = "",
    val uid: String = "",
    val typeRequested: String = "",
    val justification: String = "",
    val status: String = "PENDING", // "PENDING", "APPROVED", "REJECTED"
    val assignedHouse: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
