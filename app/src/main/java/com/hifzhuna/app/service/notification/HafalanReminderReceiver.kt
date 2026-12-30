package com.hifzhuna.app.service.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.hifzhuna.app.data.local.db.dao.HafalanDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HafalanReminderReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_HAFALAN_REMINDER = "com.hifzhuna.app.ACTION_HAFALAN_REMINDER"
        const val EXTRA_TARGET_ID = "extra_target_id"
    }

    @Inject
    lateinit var hafalanDao: HafalanDao

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var alarmScheduler: HafalanAlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val targetId = intent.getLongExtra(EXTRA_TARGET_ID, -1L)
        if (targetId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val detail = hafalanDao.getTargetWithSurah(targetId)
                if (detail != null && detail.target.reminderEnabled) {
                    notificationHelper.showHafalanReminder(
                        targetId = detail.target.id,
                        surahName = detail.surah.nameLatin,
                        startAyah = detail.target.startAyah,
                        endAyah = detail.target.endAyah
                    )
                    // Jadwalkan ulang untuk hari berikutnya
                    alarmScheduler.scheduleDailyReminder(
                        targetId = detail.target.id,
                        hour = detail.target.reminderHour,
                        minute = detail.target.reminderMinute,
                        forceNextDay = true
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}