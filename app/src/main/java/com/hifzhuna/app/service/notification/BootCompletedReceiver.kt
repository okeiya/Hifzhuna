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
class BootCompletedReceiver : BroadcastReceiver() {

    @Inject
    lateinit var hafalanDao: HafalanDao

    @Inject
    lateinit var alarmScheduler: HafalanAlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val activeTargets = hafalanDao.getAllReminderEnabledTargets()
                activeTargets.forEach { target ->
                    alarmScheduler.scheduleDailyReminder(
                        targetId = target.id,
                        hour = target.reminderHour,
                        minute = target.reminderMinute,
                        forceNextDay = false
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}