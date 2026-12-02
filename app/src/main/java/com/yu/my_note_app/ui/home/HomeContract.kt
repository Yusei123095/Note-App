package com.yu.my_note_app.ui.home

import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.data.note.Note
import com.yu.my_note_app.ui.editor.EditorType


data class HomeUiState(
    val alarms: List<Alarm> = listOf(),
    val notes: List<Note> = listOf(),
)

sealed interface HomeEvent{
    // メモまたはアラームを削除する（確認ダイアログで「削除」が押されたとき）
    data class Delete(val id: String, val type: EditorType): HomeEvent
}