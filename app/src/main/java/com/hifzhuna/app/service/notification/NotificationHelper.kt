package com.hifzhuna.app.service.notification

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
import com.hifzhuna.app.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val HAFALAN_CHANNEL_ID = "hifzhuna_hafalan_reminder_channel"
        const val EXTRA_TARGET_ID = "extra_hafalan_target_id"
    }

    fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(HAFALAN_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    HAFALAN_CHANNEL_ID,
                    "Pengingat Hafalan",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifikasi jadwal muroja'ah dan setoran target hafalan Hifzhuna"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun showHafalanReminder(
        targetId: Long,
        surahName: String,
        startAyah: Int,
        endAyah: Int
    ) {
        if (!hasNotificationPermission()) return
        ensureChannel()

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ID, targetId)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            targetId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, HAFALAN_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Waktunya Muroja'ah Hafalan")
            .setContentText("Target: $surahName (Ayat $startAyah–$endAyah)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context).notify(targetId.toInt(), notification)
    }
}