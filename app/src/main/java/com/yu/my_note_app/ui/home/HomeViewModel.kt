package com.yu.my_note_app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import com.yu.my_note_app.NoteApplication
import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.data.alarm.AlarmRepository
import com.yu.my_note_app.data.note.Note
import com.yu.my_note_app.data.note.NoteRepository
import com.yu.my_note_app.ui.editor.EditorType
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn


/**
 * ホーム画面の状態とロジックを持つ ViewModel。
 * 画面の回転などで HomeScreen が作り直されても、ViewModel は残り続ける。
 */
class HomeViewModel(
    private val noteRepo: NoteRepository,
    private val alarmRepo: AlarmRepository
): ViewModel(){

    // ViewModel はコンストラクタに引数があると自動では作れないので、作り方（Factory）を定義する。
    // Repository は NoteApplication が持っているものを使う
    companion object{
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as NoteApplication
                HomeViewModel(
                    noteRepo = app.noteRepository,
                    alarmRepo = app.alarmRepository
                    )
            }
        }
    }

    // メモとアラームの 2 つの Flow を combine で 1 つの HomeUiState にまとめる。
    // DB が変わるたびに新しい状態が流れてくるので、画面は自動で更新される
    // stateIn：画面が見ていない状態が 5 秒続いたら監視を止める（回転中などの短い中断では止めない）
    val homeUiState: StateFlow<HomeUiState> = combine(
        noteRepo.observeAll(),
        // 全アラームを受け取る（鳴り終わったものも含む。時刻の早い順）
        alarmRepo.observeAll()
    ){notes, alarms ->
        HomeUiState(
            // ホームには有効なアラームを早い順に 3 件だけ表示する（全件はアラーム一覧画面で見る）
            alarms = alarms.filter { it.enable }.take(3),
            hasAnyAlarm = alarms.isNotEmpty(),
            notes = notes,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )


    // 画面からのイベントの入口。イベントの種類ごとに処理を振り分ける
    fun homeEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.Delete -> delete(event.id, event.type)
        }
    }

    // 表示中のリストから対象を探して削除する。
    // 削除後は Room の Flow が更新されるので、リストからも自動で消える
    private fun delete(id: String, type: EditorType) {
        viewModelScope.launch {
            val state = homeUiState.value
            when (type) {
                EditorType.NOTE ->
                    state.notes.find { it.id == id }?.let { noteRepo.deleteNote(it) }
                EditorType.ALARM ->
                    // deleteAlarm は AlarmManager の予約もキャンセルする
                    state.alarms.find { it.id == id }?.let { alarmRepo.turnOffAlarm(it) }
            }
        }
    }



}