package com.yu.my_note_app.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

/** ミリ秒 → 日付（端末のタイムゾーン） */
fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

/** ミリ秒 → 時刻（端末のタイムゾーン） */
fun Long.toLocalTime(): LocalTime =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalTime()

/** ミリ秒 → 日付と時刻（端末のタイムゾーン） */
fun Long.toLocalDateTime(): LocalDateTime =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDateTime()

/** 日付 ＋ 時刻 → ミリ秒（端末のタイムゾーン）。アラームの triggerAt に使う */
fun toEpochMillis(date: LocalDate, time: LocalTime): Long =
    LocalDateTime.of(date, time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

/** 新しいアラームの初期値：今から 2 分後（秒は 0） */
fun defaultDateTime(): LocalDateTime =
    LocalDateTime.now().plusMinutes(2).withSecond(0).withNano(0)

fun getCurrentTimeMillis(): Long = System.currentTimeMillis()

// 繰り返す曜日は、DB（Alarm.repeatDays）に 1 つの Int で保存する。
// 1 曜日 = 1 ビット：月曜 = bit 0 … 日曜 = bit 6。繰り返しなし = null

/** 曜日のセット → DB に保存する Int。空なら null */
fun Set<DayOfWeek>.toRepeatBits(): Int? =
    if (isEmpty()) null else fold(0) { bits, day -> bits or (1 shl (day.value - 1)) }

/** DB の Int → 曜日のセット。null なら空 */
fun Int?.toRepeatDays(): Set<DayOfWeek> =
    if (this == null) emptySet()
    else DayOfWeek.values().filter { this and (1 shl (it.value - 1)) != 0 }.toSet()

/**
 * 繰り返すアラームが次に鳴る日時。繰り返しがなければ null。
 * 今日から 7 日後までを順に見て、繰り返す曜日で、かつ now より後の最初の日時を返す。
 * （7 日後まで見るのは、繰り返す曜日が今日だけで時刻がもう過ぎたとき、来週の同じ曜日にするため）
 *
 * 例：now = 月曜 10:00、time = 09:00、repeatDays = 月・水 → 水曜 09:00
 *
 * @param now この時刻より後を探す。開始日が未来のアラームなら、その日の 0 時を渡す
 */
fun nextTriggerDateTime(
    repeatDays: Set<DayOfWeek>,
    time: LocalTime,
    now: LocalDateTime = LocalDateTime.now()
): LocalDateTime? {
    if (repeatDays.isEmpty()) return null
    return (0..7L).asSequence()
        .map { now.toLocalDate().plusDays(it).atTime(time) }
        .first { it.dayOfWeek in repeatDays && it.isAfter(now) }
}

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
