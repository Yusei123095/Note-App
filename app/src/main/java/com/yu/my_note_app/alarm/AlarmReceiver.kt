package com.yu.my_note_app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.yu.my_note_app.NoteApplication
import com.yu.my_note_app.notification.showAlarmNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * アラームの時刻になったときにシステム（AlarmManager）から呼ばれる Receiver。
 * AndroidManifest.xml に登録してある（exported="false" なので他のアプリからは呼べない）。
 */
class AlarmReceiver: BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        // AlarmScheduler で "alarm://<id>" という URI を付けているので、host 部分が ID になる
        val alarmId = intent?.data?.host

        // Repository は Application が持っているので、そこから取り出す
        val appContext = context?.applicationContext as NoteApplication
        val alarmRepo = appContext.alarmRepository


        if (alarmId != null){
            // onReceive はメインスレッドで動き、return するとプロセスが止められる可能性がある。
            // goAsync() を呼ぶと、finish() を呼ぶまで少し待ってもらえる（DB 読み込みの時間を確保する）
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch{
                try {
                    // 削除済みなどで見つからなければ何もしない
                    val alarm = alarmRepo.getAlarmById(alarmId) ?: return@launch
                    showAlarmNotification(context, alarm)
                    // 繰り返しなら次の日時に予約し直し、そうでなければ無効にする
                    alarmRepo.onAlarmFired(alarm)
                    Log.d("Alarm test", "Alarm works successfully")
                }
                finally {
                    // 成功・失敗・途中 return のどれでも必ず完了を伝える
                    pendingResult.finish()
                }
            }

        }

    }


}
