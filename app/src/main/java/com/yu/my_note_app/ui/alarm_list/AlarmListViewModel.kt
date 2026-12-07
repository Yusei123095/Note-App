package com.yu.my_note_app.ui.alarm_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yu.my_note_app.NoteApplication
import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.data.alarm.AlarmRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * アラーム一覧画面に表示するデータ。
 */
data class AlarmListUiState(
    // これから鳴るアラーム（時刻の早い順）
    val upcoming: List<Alarm> = emptyList(),
    // オフにしたアラームと、鳴り終わったアラーム（新しい順）
    val ended: List<Alarm> = emptyList(),
)

/**
 * アラーム一覧画面の ViewModel。全アラームを「予定」と「オフ・終了」に分けて持つ。
 */
class AlarmListViewModel(private val alarmRepo: AlarmRepository) : ViewModel() {

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as NoteApplication
                AlarmListViewModel(alarmRepo = app.alarmRepository)
            }
        }
    }

    // 全アラームを監視し、enable で 2 つに分ける（DB が変わると自動で更新される）
    val uiState: StateFlow<AlarmListUiState> = alarmRepo.observeAll()
        .map { alarms ->
            val (upcoming, ended) = alarms.partition { it.enable }
            AlarmListUiState(
                upcoming = upcoming,                                   // observeAll が早い順に並べている
                ended = ended.sortedByDescending { it.triggerAt },     // 最近鳴ったものを上に
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AlarmListUiState()
        )

    // 表示中のリストから id で探す
    private fun findAlarm(id: String): Alarm? =
        uiState.value.let { it.upcoming + it.ended }.find { it.id == id }

    // 削除する。deleteAlarm は AlarmManager の予約もキャンセルする
    fun delete(id: String) {
        viewModelScope.launch { findAlarm(id)?.let { alarmRepo.deleteAlarm(it) } }
    }

    // オフにする。予約もキャンセルされ、一覧の「オフ・終了」に移る
    fun turnOff(id: String) {
        viewModelScope.launch { findAlarm(id)?.let { alarmRepo.turnOffAlarm(it) } }
    }

    // オンにする。鳴る時刻を決めて予約し直すのは Repository。一覧の「予定」に移る
    fun turnOn(id: String) {
        viewModelScope.launch { alarmRepo.turnOnAlarm(id) }
    }
}
