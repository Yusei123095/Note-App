package com.yu.my_note_app.alarm

import android.app.AlarmManager
import com.yu.my_note_app.data.alarm.Alarm
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlin.jvm.java
import android.app.AlarmManager.RTC_WAKEUP
import androidx.core.app.AlarmManagerCompat.canScheduleExactAlarms

// PendingIntent の requestCode。全アラーム共通で 0 だが、
// Intent の data（URI）がアラームごとに違うので、別々の予約として扱われる
const val REQUEST_CODE = 0

/**
 * Android の AlarmManager にアラームを予約・キャンセルするクラス。
 * 予約はアプリが終了していても有効だが、端末の再起動で消える。
 */
class AlarmScheduler(private val context: Context) {
    val alarmManager = context
        .getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /**
     * 「時刻になったら AlarmReceiver を呼ぶ」という PendingIntent を作る。
     * 同じ alarmId なら同じ PendingIntent とみなされるので、上書きやキャンセルに使える。
     */
    fun pendingIntent(alarmId: String): PendingIntent{
        // ID は extras ではなく data（URI）に入れる。
        // Android は Intent が同じかどうかを判定するとき、data は見るが extras は見ないため
        val intent = Intent(context,
            AlarmReceiver::class.java)
            .setData(Uri.parse("alarm://$alarmId"))

        val pendingIntent = PendingIntent.getBroadcast(context,
            REQUEST_CODE,
            intent,
            // FLAG_UPDATE_CURRENT：既にあれば中身を更新する
            // FLAG_IMMUTABLE：受け取った側に書き換えさせない（Android 12 以降は指定必須。ないとクラッシュする）
            FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE)

        return pendingIntent

    }

    // アラームを予約する。同じ ID で再度呼ぶと前の予約は上書きされる
    fun schedule(alarmInfo: Alarm){
        // 正確なアラームの権限がなければ予約しない（Android 14 以降はデフォルトで未許可）
        if (! canScheduleExactAlarms(alarmManager)) return

        // RTC_WAKEUP：実際の時刻で指定し、スリープ中でも端末を起こす
        // setExactAndAllowWhileIdle：省電力モード（Doze）中でも正確な時刻に実行する
        alarmManager.setExactAndAllowWhileIdle(
            RTC_WAKEUP, alarmInfo.triggerAt,
            pendingIntent(alarmInfo.id)
        )
    }

    // 予約を取り消す。同じ ID から作った PendingIntent を渡すことで対象を特定する
    fun cancel(alarmInfo: Alarm){
        alarmManager.cancel(pendingIntent(alarmId = alarmInfo.id))
    }
}
