package com.yu.my_note_app.data.note

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * メモ 1 件分のデータ。Room の "notes" テーブルの 1 行に対応する。
 */
@Entity(tableName = "notes")
data class Note(
    // 主キー。UUID を文字列で持つ
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    // 作成日時・更新日時（エポックミリ秒）
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
