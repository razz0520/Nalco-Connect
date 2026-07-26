package com.example.model

/**
 * High-priority GeoPoint coordinates for SOS tracing.
 */
data class GeoPoint(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

/**
 * SOS Token response status.
 */
enum class EmergencyStatus(val value: String) {
    ACTIVE("Active Response"),
    RESOLVED("Resolved");

    companion object {
        fun fromString(value: String): EmergencyStatus {
            return entries.find { it.value.equals(value, ignoreCase = true) } 
                ?: ACTIVE
        }
    }
}

/**
 * Represents a high-priority distress SOS signal transmitted with real-time location.
 */
data class EmergencyToken(
    val tokenId: String = "", // UUID key
    val uid: String = "", // Submitting user in distress
    val timestamp: Long = System.currentTimeMillis(),
    val liveLocation: GeoPoint = GeoPoint(),
    val status: String = EmergencyStatus.ACTIVE.value
)
