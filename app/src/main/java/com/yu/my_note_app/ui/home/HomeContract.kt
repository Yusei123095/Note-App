package com.yu.my_note_app.ui.home

import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.data.note.Note
import com.yu.my_note_app.ui.editor.EditorType


/**
 * ホーム画面に表示するデータ。HomeViewModel が作り、HomeScreen が表示する。
 */
data class HomeUiState(
    // 有効なアラーム（時刻の早い順、最大 3 件）。上部のページャーに表示する
    val alarms: List<Alarm> = listOf(),
    // アラームが 1 件でもあるか（鳴り終わったものも含む）。
    // 有効なアラームが 0 件でも、一覧画面へ行けるように「すべて見る」を出すために使う
    val hasAnyAlarm: Boolean = false,
    // 全メモ。下のリストに表示する
    val notes: List<Note> = listOf(),
)

/**
 * ホーム画面から ViewModel へ送る操作（イベント）。
 * HomeViewModel.homeEvent() で受け取る。sealed なので when で全パターンを処理しているかチェックされる。
 */
sealed interface HomeEvent{
    // メモまたはアラームを削除する（確認ダイアログで「削除」が押されたとき）
    data class DeleteNote(val id: String): HomeEvent
    data class TurnOffAlarm(val id: String): HomeEvent
}