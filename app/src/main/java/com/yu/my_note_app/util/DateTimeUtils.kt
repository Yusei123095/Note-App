package com.yu.my_note_app.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

fun formatCreatedAt(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"))

fun formatTimer(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("MM/dd HH:mm"))

/** アラームカードの大きな時刻（例："03:51"） */
fun formatAlarmTime(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("HH:mm"))

/** アラームカードの日付と曜日（例："12/04 (金)"） */
fun formatAlarmDate(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("MM/dd (E)", Locale.JAPANESE))

/**
 * 鳴るまでの残り時間（例："あと 7 分"、"あと 23 時間"、"あと 3 日"）。
 * もう過ぎていれば null を返す。
 *
 * @param now 今の時刻（ミリ秒）。画面側で 1 分ごとに更新した値を渡す
 */
fun formatRemaining(triggerAt: Long, now: Long): String? {
    val remaining = (triggerAt - now).milliseconds
    return when {
        remaining.isNegative() -> null
        remaining.inWholeMinutes < 1 -> "まもなく"
        remaining.inWholeHours < 1 -> "あと ${remaining.inWholeMinutes} 分"
        remaining.inWholeDays < 1 -> "あと ${remaining.inWholeHours} 時間"
        else -> "あと ${remaining.inWholeDays} 日"
    }
}
