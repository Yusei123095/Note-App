package com.yu.my_note_app.data.note

import androidx.sqlite.SQLiteException
import com.yu.my_note_app.data.SaveResult
import kotlinx.coroutines.flow.Flow

/**
 * メモのデータ操作をまとめるクラス。ViewModel はここを通して DB を操作する。
 * DB の例外を SaveResult に変換して、UI 側で扱いやすくするのが役割。
 */
class NoteRepository(private val dao: NoteDao){
    // 全メモを監視する
    fun observeAll(): Flow<List<Note>> = dao.observeAll()

    // ID で 1 件取得する（見つからないと例外）
    suspend fun getNoteById(id: String): Note = dao.getNoteById(id)

    // 新規保存
    suspend fun insertNote(note: Note): SaveResult = try{
        dao.insert(note)
        SaveResult.Success
    } catch (e: SQLiteException){
        SaveResult.Failure
    }

    // 更新：更新された行が 0 なら、そのメモは存在しない
    suspend fun updateNote(note: Note): SaveResult = try{
        if (dao.update(note) > 0 ) SaveResult.Success else SaveResult.NotFound
    } catch (e: SQLiteException){
        SaveResult.Failure
    }

    // 削除：削除された行が 0 なら、そのメモは存在しない
    suspend fun deleteNote(note: Note): SaveResult = try{
        if (dao.delete(note) > 0) {
        SaveResult.Success
        }
        else SaveResult.NotFound
    } catch (e: SQLiteException){
        SaveResult.Failure
    }
}
