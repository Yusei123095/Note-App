package com.yu.my_note_app

import android.app.Application
import androidx.room.Room
import com.yu.my_note_app.data.alarm.AlarmRepository
import com.yu.my_note_app.data.AppDatabase
import com.yu.my_note_app.data.alarm.AlarmScheduler
import com.yu.my_note_app.data.alarm.NotificationChannels
import com.yu.my_note_app.data.note.NoteRepository

/**
 * アプリ全体で 1 つだけ存在するクラス。Activity より先に作られる。
 * DB や Repository をここで 1 つだけ作り、画面や Receiver から共有する（簡易的な DI）。
 * AndroidManifest.xml の android:name=".NoteApplication" で指定している。
 */
class NoteApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        // 通知を出す前にチャンネルが必要なので、起動時に作っておく
        NotificationChannels.createAll(this)
    }

    // by lazy：最初に使われたときに 1 回だけ作られる
    val database by lazy {
        Room
            .databaseBuilder(this,
                AppDatabase::class.java,
                "app-db")
            // version を上げたとき、移行処理がなければ DB を作り直す（データは消える）
            .fallbackToDestructiveMigration()
            .build()
    }

    val alarmScheduler by lazy { AlarmScheduler(this) }

    val noteRepository by lazy { NoteRepository(database.noteDao()) }
    // アラームは DB 操作と予約をセットで行うので、Scheduler も渡す
    val alarmRepository by lazy { AlarmRepository(database.alarmDao(), alarmScheduler) }

}
