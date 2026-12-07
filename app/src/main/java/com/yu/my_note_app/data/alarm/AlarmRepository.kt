package com.yu.my_note_app.data.alarm


import android.util.Log
import androidx.sqlite.SQLiteException
import com.yu.my_note_app.alarm.AlarmScheduler
import com.yu.my_note_app.data.SaveResult
import com.yu.my_note_app.util.nextTriggerDateTime
import com.yu.my_note_app.util.toEpochMillis
import com.yu.my_note_app.util.toLocalDateTime
import com.yu.my_note_app.util.toRepeatDays
import kotlinx.coroutines.flow.Flow

/**
 * アラームのデータ操作をまとめるクラス。ViewModel や Receiver はここを通して操作する。
 * DB（AlarmDao）の更新と、システムへの予約（AlarmScheduler）を必ずセットで行うのが役割。
 */
class AlarmRepository(private val dao: AlarmDao, private val alarmScheduler: AlarmScheduler) {
    // 全アラームを監視する
    fun observeAll(): Flow<List<Alarm>> = dao.observeAll()
    // 有効なアラームを早い順に num 件だけ監視する
    fun observeUpcoming(num: Int = 3): Flow<List<Alarm>> =
        dao.observeUpcomingAlarms(num)

    // ID で 1 件取得する。見つからなければ null
    suspend fun getAlarmById(id: String): Alarm? = dao.getAlarmById(id)

    // 新規保存：DB に追加してから、指定時刻に鳴るよう予約する
    suspend fun insertAlarm(alarm: Alarm): SaveResult = try {
        dao.insert(alarm)
        alarmScheduler.schedule(alarm)
        SaveResult.Success
    } catch (e: SQLiteException){
        Log.e("NoteRepo", "insert failed", e)
        SaveResult.Failure
    }

    // 更新：DB を更新できたら予約し直す（同じ ID なので古い予約は上書きされる）
    suspend fun updateAlarm(alarm: Alarm): SaveResult = try {
        if (dao.update(alarm) > 0) {
            alarmScheduler.schedule(alarm)
            SaveResult.Success
        }
        else SaveResult.NotFound
    } catch (e: SQLiteException){
        Log.e("NoteRepo", "insert failed", e)
        SaveResult.Failure
    }

    // 鳴った後に AlarmReceiver から呼ばれる。
    // 繰り返しなら次の日時に予約し直し、そうでなければ無効にする（使った予約はキャンセル不要）
    suspend fun onAlarmFired(alarm: Alarm) {
        val firedAt = alarm.triggerAt.toLocalDateTime()
        val next = nextTriggerDateTime(
            alarm.repeatDays.toRepeatDays(),
            firedAt.toLocalTime())

        if(next == null) {
            dao.turnOff(alarm.id)
        } else {
            val updated = alarm.copy(triggerAt = toEpochMillis(next.toLocalDate(), next.toLocalTime()))
            if (dao.update(updated) > 0) alarmScheduler.schedule(updated)
        }
    }

    suspend fun turnOffAlarm(alarm: Alarm): SaveResult = try {
        if (dao.turnOff(alarm.id) > 0){
            alarmScheduler.cancel(alarm)
            SaveResult.Success
        }
        else SaveResult.NotFound
    } catch (e: SQLiteException){
        SaveResult.Failure
    }

    // オンにする。DB から読み直し、今の時刻で鳴る時刻を決めてから保存・予約する
    // （メニューを開いている間に時刻が過ぎることもあるので、画面が持っている値は使わない）
    // 時刻が過ぎた繰り返しアラームは、次の曜日に進める。1 回だけのアラームなら PastTime
    suspend fun turnOnAlarm(id: String): SaveResult {
        return try {
            val alarm = dao.getAlarmById(id) ?: return SaveResult.NotFound
            val triggerAt = alarm.turnOnTriggerAt() ?: return SaveResult.PastTime
            val updated = alarm.copy(enable = true, triggerAt = triggerAt)
            if (dao.update(updated) > 0) {
                alarmScheduler.schedule(updated)
                SaveResult.Success
            }
            else SaveResult.NotFound
        } catch (e: SQLiteException) {
            SaveResult.Failure
        }
    }

    // 削除：DB から削除できたら、予約もキャンセルする（消したアラームが鳴らないように）
    suspend fun deleteAlarm(alarm: Alarm): SaveResult = try {
        if (dao.delete(alarm) > 0) {
            alarmScheduler.cancel(alarm)
            SaveResult.Success
        }
        else SaveResult.NotFound


    } catch (e: SQLiteException){
        SaveResult.Failure
    }


}
