package com.yu.my_note_app.data.note

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * "notes" テーブルへのアクセス（SQL）を定義するインターフェース。
 * 実装は Room がビルド時に自動生成する。
 */
@Dao
interface NoteDao{
    // 全メモを監視する。テーブルが変わるたびに新しいリストが流れてくる
    @Query("select * from notes order by updatedAt desc")
    fun observeAll(): Flow<List<Note>>

    // ID で 1 件取得する
    // 注意：戻り値が非 null なので、見つからないと例外になる
    @Query("select * from notes where id = :id")
    suspend fun getNoteById(id: String): Note

    // 新規追加。同じ ID が既にあると例外になる
    @Insert
    suspend fun insert(note: Note)

    // 主キーが一致する行を削除する。戻り値は削除された行数（0 = 見つからない）
    @Delete
    suspend fun delete(note: Note): Int

    // 主キーが一致する行を上書きする。戻り値は更新された行数（0 = 見つからない）
    @Update
    suspend fun update(note: Note): Int
}
