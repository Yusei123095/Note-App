package com.yu.my_note_app.data.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlin.jvm.java
import android.app.AlarmManager.RTC_WAKEUP
import androidx.core.app.AlarmManagerCompat.canScheduleExactAlarms

const val REQUEST_CODE = 0
class AlarmScheduler(private val context: Context) {
    val alarmManager = context
        .getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun pendingIntent(alarmId: String): PendingIntent{
        val intent = Intent(context,
            AlarmReceiver::class.java)
            .setData(Uri.parse("alarm://$alarmId"))

        val pendingIntent = PendingIntent.getBroadcast(context,
            REQUEST_CODE,
            intent,
            FLAG_UPDATE_CURRENT)

        return pendingIntent

    }

    fun schedule(alarmInfo: Alarm){
        if (! canScheduleExactAlarms(alarmManager)) return

        alarmManager.setExactAndAllowWhileIdle(
            RTC_WAKEUP, alarmInfo.triggerAt,
            pendingIntent(alarmInfo.id)
        )
    }

    fun cancel(alarmInfo: Alarm){
        alarmManager.cancel(pendingIntent(alarmId = alarmInfo.id))
    }
}