package fr.uha.hassenforder.easy.waiter.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import fr.uha.hassenforder.easy.waiter.R

class WaiterNotification (val context : Context)
{
    fun createAndSendNotification (purpose : String, message : String) {
        val notification = createNotification(purpose, message)
        sendNotification(notification)
    }

    fun createNotification (purpose : String, message : String) : Notification {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_foreground)
            .setContentTitle(buildTitle(purpose))
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
        return builder.build()
    }

    private fun buildTitle(purpose: String): String {
        val tmp = StringBuilder()
        tmp.append(NOTIFICATION_TITLE)
        tmp.append(" : ")
        tmp.append(purpose)
        return tmp.toString()
    }

    fun sendNotification (notification: Notification) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            createChannel()
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    fun createChannel () {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?
        if (notificationManager == null) return

        if (notificationManager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.description = CHANNEL_DESCRIPTION

        notificationManager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_NAME = "Waiter notification"
        private const val CHANNEL_DESCRIPTION = "Waiter notification about orders dispatching"
        private const val CHANNEL_ID = "Waiter"

        private const val NOTIFICATION_TITLE = "Waiter"
        private const val NOTIFICATION_ID = 1

    }

}