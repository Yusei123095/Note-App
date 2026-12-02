package com.yu.my_note_app.data.alarm

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * アラーム 1 件分のデータ。Room の "alarms" テーブルの 1 行に対応する。
 */
@Entity(tableName = "alarms")
data class Alarm(
    // 主キー。UUID を文字列で持つ。AlarmScheduler では "alarm://<id>" の形で PendingIntent の識別にも使う
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    // 通知に表示するメモ
    val memo: String,
    // 鳴らす時刻（エポックミリ秒）。AlarmManager にそのまま渡す
    val triggerAt: Long,
    // 有効かどうか。鳴った後は AlarmReceiver が false にする
    val enable: Boolean = true,
    // 繰り返す曜日（未実装。null = 繰り返しなし）
    val repeatDays: Int? = null,
    // 作成日時・更新日時（エポックミリ秒）
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
