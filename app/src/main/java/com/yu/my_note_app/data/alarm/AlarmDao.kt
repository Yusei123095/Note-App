package com.yu.my_note_app.data.alarm

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.yu.my_note_app.data.alarm.Alarm
import kotlinx.coroutines.flow.Flow

/**
 * "alarms" テーブルへのアクセス（SQL）を定義するインターフェース。
 * 実装は Room がビルド時に自動生成する。
 *
 * - Flow を返す関数：テーブルが変わるたびに新しい値が流れてくる（UI の監視用）
 * - suspend 関数：1 回だけ実行して結果を返す（コルーチン内で呼ぶ）
 */
@Dao
interface AlarmDao {

    // 全アラームを時刻の早い順で監視する
    @Query("select * from alarms order by triggerAt asc")
    fun observeAll(): Flow<List<Alarm>>

    // 有効なアラームのうち、一番早いものを 1 件取得する
    // 注意：戻り値が非 null なので、該当が 0 件だと例外になる
    @Query("select * from alarms where enable = true order by triggerAt asc limit 1")
    suspend fun getNextAlarm(): Alarm

    // 有効なアラームを早い順に最大 limit 件だけ監視する（ホーム画面の「次のアラーム」表示用）
    @Query("select * from alarms where enable = true order by triggerAt asc limit :limit")
    fun observeUpcomingAlarms(limit: Int) : Flow<List<Alarm>>

    // ID で 1 件取得する。見つからなければ null
    @Query("select * from alarms where id = :id")
    suspend fun getAlarmById(id: String): Alarm?

    // アラームを無効化する（鳴った後に呼ぶ）。戻り値は更新された行数
    @Query("UPDATE alarms SET enable = false WHERE id = :id")
    suspend fun turnOff(id: String): Int

    @Query("UPDATE alarms SET enable = true WHERE id = :id")
    suspend fun turnOn(id: String): Int

    // 新規追加。同じ ID が既にあると例外になる
    @Insert
    suspend fun insert(alarm: Alarm)

    // 主キーが一致する行を上書きする。戻り値は更新された行数（0 = 見つからない）
    @Update
    suspend fun update(alarm: Alarm): Int

    // 主キーが一致する行を削除する。戻り値は削除された行数（0 = 見つからない）
    @Delete
    suspend fun delete(alarm: Alarm): Int

}
