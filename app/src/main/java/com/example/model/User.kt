package com.example.model

/**
 * Supported User Roles in NALCO CONNECT.
 */
enum class UserRole(val value: String) {
    REGULAR_EMPLOYEE("Regular Employee"),
    SHIFT_MANAGER("Shift Manager"),
    MASTER_ADMIN("Master Admin");

    companion object {
        fun fromString(value: String): UserRole {
            return entries.find { it.value.equals(value, ignoreCase = true) } 
                ?: REGULAR_EMPLOYEE
        }
    }
}

/**
 * Supported Preferred Languages in NALCO CONNECT.
 */
enum class AppLanguage(val code: String) {
    EN("EN"), // English
    HI("HI"), // Hindi
    OR("OR"); // Odia

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code.equals(code, ignoreCase = true) } 
                ?: EN
        }
    }
}

/**
 * User Geofence Coordinates boundary definitions.
 */
data class GeofenceCenter(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val radiusInMeters: Double = 500.0
)

/**
 * Represents a secure user profile within NALCO CONNECT.
 */
data class User(
    val uid: String = "",
    val employeeId: String = "",
    val name: String = "",
    val role: String = UserRole.REGULAR_EMPLOYEE.value,
    val designation: String = "",
    val department: String = "",
    val geofenceCenter: GeofenceCenter = GeofenceCenter(),
    val preferredLanguage: String = AppLanguage.EN.code,
    val createdAt: Long = System.currentTimeMillis()
) {
    
    companion object {
        // Validation patterns enforced across the whole enterprise
        val REGEX_EMPLOYEE = Regex("^E\\d{3,}$")
        val REGEX_MANAGER = Regex("^M\\d{3,}$")
        val REGEX_ADMIN = Regex("^A\\d{3,}$")

        /**
         * Validates the format of any given Employee ID string against NALCO's strict prefix specs.
         */
        fun isValidEmployeeId(employeeId: String): Boolean {
            return REGEX_EMPLOYEE.matches(employeeId) || 
                   REGEX_MANAGER.matches(employeeId) || 
                   REGEX_ADMIN.matches(employeeId)
        }

        /**
         * Resolves the user role based strictly on the case-sensitive prefix structure.
         */
        fun resolveRoleFromId(employeeId: String): UserRole? {
            return when {
                REGEX_EMPLOYEE.matches(employeeId) -> UserRole.REGULAR_EMPLOYEE
                REGEX_MANAGER.matches(employeeId) -> UserRole.SHIFT_MANAGER
                REGEX_ADMIN.matches(employeeId) -> UserRole.MASTER_ADMIN
                else -> null
            }
        }
    }

    /**
     * Instantly checks profile validity prior to local persistence or remote sync.
     */
    fun validate(): Boolean {
        val resolvedRole = resolveRoleFromId(employeeId) ?: return false
        if (resolvedRole.value != role) return false
        if (uid != employeeId) return false // UID must match the Employee ID standard
        return true
    }
}
