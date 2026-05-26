package com.english.minlishapp.notification

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MinlishFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val notification = message.notification
        val title = notification?.title ?: "MinLish"
        val body = notification?.body ?: message.data["body"] ?: return

        FirebasePushNotificationHelper.show(this, title, body)
    }
}
