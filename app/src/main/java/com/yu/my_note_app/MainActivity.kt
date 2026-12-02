package com.yu.my_note_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yu.my_note_app.ui.components.RequestAlarmPermissions
import com.yu.my_note_app.ui.theme.MyNoteAppTheme

/**
 * アプリ唯一の Activity。画面の切り替えは Compose の AppNavHost が担当する。
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ステータスバー・ナビゲーションバーの裏まで画面を広げる
        enableEdgeToEdge()

        setContent {

            MyNoteAppTheme {
                // 起動時に通知・正確なアラームの権限を確認してリクエストする
                RequestAlarmPermissions()
                // 画面遷移（ホーム・エディタなど）
                AppNavHost()
            }
        }
    }
}
