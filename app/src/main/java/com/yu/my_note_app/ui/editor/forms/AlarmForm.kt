package com.yu.my_note_app.ui.editor.forms

import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.ui.editor.EditorError
import com.yu.my_note_app.util.defaultDateTime
import com.yu.my_note_app.util.getCurrentTimeMillis
import com.yu.my_note_app.util.toEpochMillis
import com.yu.my_note_app.util.toLocalDate
import com.yu.my_note_app.util.toRepeatBits
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class AlarmForm(
    val memo: String = "",
    val date: LocalDate = defaultDateTime().toLocalDate(),
    val time: LocalTime = defaultDateTime().toLocalTime(),
    val repeatDays: Set<DayOfWeek> = emptySet()
) {
    // 鳴らす時刻（エポックミリ秒）。保存するときに使う
    val triggerAt: Long
        get() = toEpochMillis(date, time)

    fun validate(now: Long = getCurrentTimeMillis()): Set<EditorError> = buildSet {
        val thisYear = now.toLocalDate().year
        when {
            date.year !in thisYear..thisYear + 1 -> add(EditorError.YearOutOfRange)
            triggerAt <= now -> add(EditorError.PastTime)
        }
    }

    fun toNew(): Alarm = Alarm(
        memo = this.memo,
        triggerAt = this.triggerAt,
        repeatDays = this.repeatDays.toRepeatBits()
    )

    fun applyTo(original: Alarm): Alarm = original.copy(
        memo = memo,
        triggerAt = triggerAt,
        repeatDays = repeatDays.toRepeatBits(),
        updatedAt = System.currentTimeMillis(),
        enable = true
    )
}