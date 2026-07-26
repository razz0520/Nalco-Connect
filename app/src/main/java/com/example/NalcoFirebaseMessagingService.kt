package com.example

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class NalcoFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        android.util.Log.d("NalcoFCM", "Refreshed FCM token: $token")
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val type = remoteMessage.data["type"] ?: "BROADCAST"
        val title = remoteMessage.data["title"] ?: remoteMessage.notification?.title ?: "Nalco System Alert"
        val body = remoteMessage.data["body"] ?: remoteMessage.notification?.body ?: "New notification update"
        val userName = remoteMessage.data["userName"] ?: "Worker"
        val locationName = remoteMessage.data["locationName"] ?: "Plant Location"

        if (type.equals("SOS", ignoreCase = true) || title.contains("SOS", ignoreCase = true)) {
            NotificationHelper.showSosNotification(this, userName = userName, locationName = locationName)
        } else {
            val isUrgent = remoteMessage.data["priority"]?.equals("URGENT", ignoreCase = true) == true
            NotificationHelper.showBroadcastNotification(this, title = title, bodyPreview = body, isUrgent = isUrgent)
        }
    }
}
