package com.yu.my_note_app.ui.components

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * 起動時にアラームに必要な権限を確認・リクエストする。
 * 1. 通知権限 (POST_NOTIFICATIONS) をダイアログでリクエスト
 * 2. その後、正確なアラームが許可されていなければ設定画面を開く
 */
@Composable
fun RequestAlarmPermissions() {
    val context = LocalContext.current

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // 通知ダイアログを閉じた後に、正確なアラームの確認へ進む
        requestExactAlarmIfNeeded(context)
    }

    LaunchedEffect(Unit) {
        val hasNotificationPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasNotificationPermission) {
            requestExactAlarmIfNeeded(context)
        } else {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

private fun requestExactAlarmIfNeeded(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    if (alarmManager.canScheduleExactAlarms()) return

    val intent = Intent(
        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
        Uri.parse("package:${context.packageName}")
    )
    context.startActivity(intent)
}
