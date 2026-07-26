package com.example

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object NotificationHelper {
    private const val CHANNEL_ID_EMERGENCY = "NALCO_EMERGENCY_SOS"
    private const val CHANNEL_ID_BROADCAST = "NALCO_BROADCASTS"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Emergency SOS Channel - Urgent High Priority with heads-up banner & vibration
            val sosName = "Nalco Critical Emergency SOS"
            val sosDesc = "High-priority alerts for worker distress and emergency SOS triggers"
            val sosChannel = NotificationChannel(
                CHANNEL_ID_EMERGENCY,
                sosName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = sosDesc
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
                setBypassDnd(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                setSound(
                    alarmSound,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            }
            notificationManager.createNotificationChannel(sosChannel)

            // Broadcast Notice Channel
            val bcastName = "Nalco Broadcast Announcements"
            val bcastDesc = "Plant notices, maintenance alerts, and general announcements"
            val bcastChannel = NotificationChannel(
                CHANNEL_ID_BROADCAST,
                bcastName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = bcastDesc
                enableVibration(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(bcastChannel)
        }
    }

    fun showSosNotification(
        context: Context,
        userName: String,
        locationName: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("TARGET_TAB", "SOS")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "🚨 CRITICAL EMERGENCY SOS FIRED!"
        val body = "Worker $userName ($locationName) triggered a panic signal!"

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_EMERGENCY)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setFullScreenIntent(pendingIntent, true) // Heads-up banner

        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        notificationManager.notify(1001, builder.build())
    }

    fun showBroadcastNotification(
        context: Context,
        title: String,
        bodyPreview: String,
        isUrgent: Boolean = false
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("TARGET_TAB", "DASHBOARD")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            1002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val fullTitle = "📢 New Announcement: $title"

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_BROADCAST)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(fullTitle)
            .setContentText(bodyPreview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyPreview))
            .setPriority(if (isUrgent) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    fun showStatusUpdateNotification(
        context: Context,
        title: String,
        body: String,
        targetTab: String = "LEAVE"
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("TARGET_TAB", targetTab)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            1003,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_BROADCAST)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    fun subscribeToTopics(context: Context) {
        try {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("all_users")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        android.util.Log.d("NotificationHelper", "Subscribed to topic: all_users")
                    }
                }
            com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("emergency_alerts")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        android.util.Log.d("NotificationHelper", "Subscribed to topic: emergency_alerts")
                    }
                }
            com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("management")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        android.util.Log.d("NotificationHelper", "Subscribed to topic: management")
                    }
                }
        } catch (e: Exception) {
            android.util.Log.e("NotificationHelper", "FCM topic subscription fallback", e)
        }
    }

    fun sendFcmTopicNotification(topic: String, title: String, body: String, isHighPriority: Boolean = false) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val url = URL("https://fcm.googleapis.com/fcm/send")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Authorization", "key=AIzaSyA-mV0ua7-szaC8FmXIvunVPS3uOKQpYoI")
                conn.doOutput = true

                val jsonBody = JSONObject().apply {
                    put("to", "/topics/$topic")
                    if (isHighPriority) {
                        put("priority", "high")
                    }
                    put("notification", JSONObject().apply {
                        put("title", title)
                        put("body", body)
                        put("sound", "default")
                    })
                }

                val os = conn.outputStream
                os.write(jsonBody.toString().toByteArray(Charsets.UTF_8))
                os.flush()
                os.close()

                val responseCode = conn.responseCode
                android.util.Log.d("NotificationHelper", "FCM Topic POST to /topics/$topic status: $responseCode")
            } catch (e: Exception) {
                android.util.Log.e("NotificationHelper", "Error sending FCM push notification to topic $topic", e)
            }
        }
    }

    fun showNotification(context: Context, title: String, content: String) {
        if (title.contains("SOS", ignoreCase = true)) {
            showSosNotification(context, "Worker", content)
        } else {
            showBroadcastNotification(context, title, content)
        }
    }
}
