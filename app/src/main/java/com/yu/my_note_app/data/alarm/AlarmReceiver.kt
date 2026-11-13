package com.yu.my_note_app.data.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.yu.my_note_app.NoteApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver: BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val alarmId = intent?.data?.host

        val appContext = context?.applicationContext as NoteApplication
        val alarmRepo = appContext.alarmRepository


        if (alarmId != null){
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch{
                try {
                    val alarm = alarmRepo.getAlarmById(alarmId) ?: return@launch
                    showAlarmNotification(context, alarm)
                    Log.d("Alarm test", "Alarm works successfully")
                }
                finally {
                    pendingResult.finish()
                }

            }

        }

    }


}