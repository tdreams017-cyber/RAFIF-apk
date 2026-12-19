package com.rafif.core.ui.components

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rafif.core.R

const val RAFIF_NOTIFICATION_CHANNEL_ID = "rafif_updates"

fun ensureRafifNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(RAFIF_NOTIFICATION_CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                RAFIF_NOTIFICATION_CHANNEL_ID,
                "RAFIF Updates | إشعارات رَفِيف",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Order status updates, deliveries, and exclusive RAFIF boutique offers"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }
}

fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

fun showRafifSystemNotification(
    context: Context,
    notificationId: Int,
    title: String,
    body: String
) {
    if (!hasNotificationPermission(context)) return
    ensureRafifNotificationChannel(context)

    val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = if (launchIntent != null) {
        PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    } else {
        null
    }

    val iconRes = context.resources.getIdentifier("ic_launcher", "mipmap", context.packageName)
        .takeIf { it != 0 } ?: R.mipmap.ic_launcher

    val builder = NotificationCompat.Builder(context, RAFIF_NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(iconRes)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .apply {
            if (pendingIntent != null) setContentIntent(pendingIntent)
        }

    try {
        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    } catch (_: SecurityException) {
        // Permission revoked between check and notify
    }
}
