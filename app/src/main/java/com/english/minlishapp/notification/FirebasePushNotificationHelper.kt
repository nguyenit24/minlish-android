package com.english.minlishapp.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.english.minlishapp.MainActivity
import com.english.minlishapp.R

object FirebasePushNotificationHelper {
    private const val CHANNEL_ID = "minlish_firebase_push_channel"
    private const val CHANNEL_NAME = "MinLish Push"
    private const val CHANNEL_DESC = "Thông báo nhắc học từ Firebase"
    private val LEGACY_CHANNEL_IDS = setOf(
        "minlish_daily_learning_channel",
        "minlish_due_review_channel",
        "minlish_push_channel"
    )
    private val LEGACY_CHANNEL_NAMES = setOf(
        "MinLish Daily Learning",
        "MinLish Due Review",
        "MinLish Push",
        "Miscellaneous"
    )

    fun show(context: Context, title: String, body: String) {
        ensureChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val notificationId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        cleanupLegacyChannels(manager)
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = CHANNEL_DESC
        }
        manager.createNotificationChannel(channel)
    }

    private fun cleanupLegacyChannels(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        manager.notificationChannels.forEach { channel ->
            val isCurrent = channel.id == CHANNEL_ID
            val isLegacyById = channel.id in LEGACY_CHANNEL_IDS
            val isLegacyByName = LEGACY_CHANNEL_NAMES.contains(channel.name.toString())
            if (!isCurrent && (isLegacyById || isLegacyByName)) {
                manager.deleteNotificationChannel(channel.id)
            }
        }
    }
}
