package com.example.model

data class BroadcastNotice(
    val noticeId: String = "",
    val title: String = "",
    val messageContent: String = "",
    val priorityTag: String = "General Info", // General Info, Maintenance, Emergency Urgent
    val publisherName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

