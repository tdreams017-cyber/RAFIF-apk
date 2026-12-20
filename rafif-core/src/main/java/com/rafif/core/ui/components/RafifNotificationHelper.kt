package com.rafif.core.ui.components

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rafif.core.R

const val RAFIF_NOTIFICATION_CHANNEL_ID = "rafif_boutique_alerts"
const val EXTRA_RAFIF_OPEN_NOTIFICATIONS = "rafif_open_notifications"

private const val DEEP_RASPBERRY_ARGB = 0xFFA71950.toInt()
private const val ROSE_BORDER_ARGB = 0xFFF8C5D7.toInt()

@Volatile
private var cachedLargeIconBitmap: Bitmap? = null

fun ensureRafifNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(RAFIF_NOTIFICATION_CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                RAFIF_NOTIFICATION_CHANNEL_ID,
                "RAFIF | رَفِيف",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات رَفِيف الفورية وتحديثات الطلبات والعروض الحصرية"
                enableLights(true)
                lightColor = DEEP_RASPBERRY_ARGB
                enableVibration(true)
                setShowBadge(true)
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

fun sanitizeBrandTextForCustomer(text: String): String {
    return text
        .replace("RAFIF ADMIN", "RAFIF", ignoreCase = true)
        .replace("RAFIF Admin", "RAFIF")
        .replace("تطبيق الإدارة", "رَفِيف")
        .trim()
}

private fun notificationCategoryDisplay(category: String, isArabic: Boolean): String =
    when (category.uppercase()) {
        "ORDER" -> if (isArabic) "تحديث الطلب" else "Order Update"
        "DELIVERY" -> if (isArabic) "التوصيل السريع" else "Express Delivery"
        "PROMO" -> if (isArabic) "عرض حصري" else "Exclusive Offer"
        "ALERT" -> if (isArabic) "تنبيه هام" else "Priority Alert"
        "STAFF" -> if (isArabic) "فريق العمل" else "Team Update"
        else -> if (isArabic) "رَفِيف" else "RAFIF"
    }

private fun loadBrandedLargeIcon(context: Context): Bitmap? {
    cachedLargeIconBitmap?.let { if (!it.isRecycled) return it }
    return try {
        val raw = BitmapFactory.decodeResource(context.resources, R.drawable.img_rafif_icon) ?: return null
        val sizePx = 192
        val scaled = Bitmap.createScaledBitmap(raw, sizePx, sizePx, true)
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val rect = Rect(0, 0, sizePx, sizePx)
        val rectF = RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat())
        val radius = sizePx * 0.24f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawRoundRect(rectF, radius, radius, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(scaled, rect, rect, paint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = ROSE_BORDER_ARGB
        }
        val inset = 3f
        canvas.drawRoundRect(
            RectF(inset, inset, sizePx - inset, sizePx - inset),
            radius,
            radius,
            borderPaint
        )

        if (scaled != raw) scaled.recycle()
        raw.recycle()
        cachedLargeIconBitmap = output
        output
    } catch (_: Throwable) {
        null
    }
}

fun rafifSystemNotificationIntId(notificationKey: String): Int =
    notificationKey.hashCode()

fun showRafifSystemNotification(
    context: Context,
    notificationId: Int,
    title: String,
    body: String,
    category: String = "SYSTEM",
    isArabic: Boolean = true,
    isCustomerAudience: Boolean = true
) {
    if (!hasNotificationPermission(context)) return
    ensureRafifNotificationChannel(context)

    val cleanTitle = if (isCustomerAudience) sanitizeBrandTextForCustomer(title) else title.trim()
    val cleanBody = if (isCustomerAudience) sanitizeBrandTextForCustomer(body) else body.trim()
    val brandLabel = if (isArabic) "رَفِيف • RAFIF" else "RAFIF"
    val catLabel = notificationCategoryDisplay(category, isArabic)
    val subText = if (catLabel == "RAFIF" || catLabel == "رَفِيف") brandLabel else "$brandLabel • $catLabel"

    val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(EXTRA_RAFIF_OPEN_NOTIFICATIONS, true)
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

    val largeIcon = loadBrandedLargeIcon(context)
    val notifCategory = when (category.uppercase()) {
        "PROMO" -> NotificationCompat.CATEGORY_PROMO
        "ORDER", "DELIVERY" -> NotificationCompat.CATEGORY_STATUS
        else -> NotificationCompat.CATEGORY_MESSAGE
    }

    val builder = NotificationCompat.Builder(context, RAFIF_NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_rafif_notif)
        .setColor(DEEP_RASPBERRY_ARGB)
        .setSubText(subText)
        .setContentTitle(cleanTitle)
        .setContentText(cleanBody)
        .setStyle(
            NotificationCompat.BigTextStyle()
                .setBigContentTitle(cleanTitle)
                .bigText(cleanBody)
                .setSummaryText(brandLabel)
        )
        .setCategory(notifCategory)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setDefaults(NotificationCompat.DEFAULT_SOUND or NotificationCompat.DEFAULT_VIBRATE)
        .setAutoCancel(true)
        .setOnlyAlertOnce(true)
        .apply {
            if (largeIcon != null) setLargeIcon(largeIcon)
            if (pendingIntent != null) setContentIntent(pendingIntent)
        }

    try {
        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    } catch (_: SecurityException) {
        // Permission revoked between check and notify
    }
}

fun cancelRafifSystemNotification(context: Context, notificationKey: String) {
    try {
        NotificationManagerCompat.from(context).cancel(rafifSystemNotificationIntId(notificationKey))
    } catch (_: SecurityException) {
        // Ignore if notification access is unavailable
    }
}

fun cancelAllRafifSystemNotifications(context: Context) {
    try {
        NotificationManagerCompat.from(context).cancelAll()
    } catch (_: SecurityException) {
        // Ignore if notification access is unavailable
    }
}
