package com.yu.my_note_app.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.yu.my_note_app.R
import com.yu.my_note_app.data.alarm.Alarm

/**
 * 通知チャンネルの定義。
 * Android 8 以降はチャンネルがないと通知を出せない。
 * ユーザーはチャンネルごとに通知の ON/OFF や音を設定できる。
 */
object NotificationChannels {
    // チャンネル ID。一度作ると端末に残るので、変えると古いチャンネルも残り続ける
    const val ALARM = "alarm"
    const val GENERAL = "general"

    // アプリ起動時（NoteApplication.onCreate）に呼ぶ。既にあるチャンネルを作り直しても問題ない
    fun createAll(context: Context){
        val channels = listOf(
            // アラーム用：IMPORTANCE_HIGH なので画面上部にポップアップ（ヘッズアップ）表示される
            NotificationChannelCompat.Builder(ALARM, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName("アラーム")
                .setDescription("設定した時刻のお知らせ")
                .setVibrationEnabled(true)
                .build(),

            // 一般のお知らせ用：IMPORTANCE_LOW なので音は鳴らない
            NotificationChannelCompat.Builder(GENERAL, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("お知らせ")
                .setDescription("アプリからの情報")
                .build()
        )

        NotificationManagerCompat.from(context).createNotificationChannelsCompat(channels)
    }

}



/**
 * アラームの通知を表示する。AlarmReceiver から呼ばれる。
 */
fun showAlarmNotification(context: Context, alarm: Alarm){

    // Android 13 以降は通知権限がないと表示できないので、未許可なら何もしない
    // （権限のリクエストは RequestAlarmPermissions で行う）
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ) return

    val notification = NotificationCompat.Builder(
        context, NotificationChannels.ALARM)
        .setSmallIcon(R.drawable.ic_launcher_foreground) // 必須。ないと通知が表示されない
        .setContentTitle("アラーム")
        .setContentText(alarm.memo)
        .setPriority(NotificationCompat.PRIORITY_HIGH)   // Android 7 以前用の優先度（8 以降はチャンネルの重要度が使われる）
        .setAutoCancel(true)                             // タップしたら通知を消す
        .build()
    // tag = アラーム ID、id = 0 で通知を識別する。同じアラームの通知は上書きされる
    NotificationManagerCompat.from(context).notify(alarm.id, 0, notification)
}
