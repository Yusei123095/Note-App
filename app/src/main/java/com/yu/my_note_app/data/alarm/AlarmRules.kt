package com.yu.my_note_app.data.alarm

import com.yu.my_note_app.util.getCurrentTimeMillis
import com.yu.my_note_app.util.nextTriggerDateTime
import com.yu.my_note_app.util.toEpochMillis
import com.yu.my_note_app.util.toLocalDateTime
import com.yu.my_note_app.util.toLocalTime
import com.yu.my_note_app.util.toRepeatDays

/**
 * オンにしたときに鳴る時刻（ミリ秒）。オンにできなければ null。
 *
 * - 鳴る時刻がまだ先 → その時刻のまま
 * - 時刻が過ぎていて、繰り返すアラーム → 次の繰り返しの曜日の同じ時刻
 * - 時刻が過ぎていて、1 回だけのアラーム → null（編集画面で新しい時刻を選んでもらう）
 *
 * メニューの表示（AlarmActionSheet）と保存（AlarmRepository.turnOnAlarm）の両方がこれを使うので、
 * 表示される時刻と、実際に予約される時刻が必ずそろう。
 */
fun Alarm.turnOnTriggerAt(now: Long = getCurrentTimeMillis()): Long? =
    if (triggerAt > now) triggerAt
    else nextTriggerDateTime(repeatDays.toRepeatDays(), triggerAt.toLocalTime(), now.toLocalDateTime())
        ?.let { toEpochMillis(it.toLocalDate(), it.toLocalTime()) }
