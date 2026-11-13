package com.yu.my_note_app.data.alarm

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object NotificationChannels {
    const val ALARM = "Alarm"
    const val GENERAL = "general"

    fun createAll(context: Context){
        val channels = listOf(
            NotificationChannelCompat.Builder(ALARM, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName("アラーム")
                .setDescription("設定した時刻のお知らせ")
                .setVibrationEnabled(true)
                .build(),

            NotificationChannelCompat.Builder(GENERAL, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("お知らせ")
                .setDescription("アプリからの情報")
                .build()
        )

        NotificationManagerCompat.from(context).createNotificationChannelsCompat(channels)
    }

}



fun showAlarmNotification(context: Context, alarm: Alarm){
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ) return

    val notification = NotificationCompat.Builder(
        context, NotificationChannels.ALARM)
        .setContentText(alarm.memo)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .build()

    NotificationManagerCompat.from(context).notify(alarm.id, 0, notification)
}